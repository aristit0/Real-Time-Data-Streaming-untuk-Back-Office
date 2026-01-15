package dev.example.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaBridgeService {

    private final RedisTemplate<String, String> redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final DataMetrics dataMetrics;
    private final AppProperties appProperties;

    // Retry counter key prefix
    private static final String RETRY_COUNTER_PREFIX = "ingest_retry:";

    // JSON helper
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // =========================
    // Distributed lock (Redis)
    // =========================
    private boolean acquireLock() {
        try {
            Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(
                    appProperties.getRedis().getLockKey(),
                    "locked",
                    appProperties.getRedis().getLockTimeoutMs(),
                    TimeUnit.MILLISECONDS
                );
            return Boolean.TRUE.equals(acquired);
        } catch (Exception e) {
            log.error("Error acquiring lock", e);
            return false;
        }
    }

    private void releaseLock() {
        try {
            redisTemplate.delete(appProperties.getRedis().getLockKey());
        } catch (Exception e) {
            log.error("Error releasing lock", e);
        }
    }

    // =========================
    // Retry counters
    // =========================
    private int getRetryCount(String messageId) {
        try {
            String count = redisTemplate.opsForValue().get(RETRY_COUNTER_PREFIX + messageId);
            return count != null ? Integer.parseInt(count) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private void incrementRetryCount(String messageId) {
        try {
            redisTemplate.opsForValue().increment(RETRY_COUNTER_PREFIX + messageId);
            redisTemplate.expire(RETRY_COUNTER_PREFIX + messageId, 1, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("Error incrementing retry count", e);
        }
    }

    private void clearRetryCount(String messageId) {
        try {
            redisTemplate.delete(RETRY_COUNTER_PREFIX + messageId);
        } catch (Exception e) {
            log.error("Error clearing retry count", e);
        }
    }

    // =========================
    // Utils
    // =========================
    private String generateMessageId(String message) {
        return String.valueOf(message.hashCode());
    }

    private String buildEnvelopeFormatError(String raw) {
        ObjectNode root = MAPPER.createObjectNode();
        ObjectNode summary = root.putObject("validation_summary");
        summary.put("is_valid", false);
        summary.put("total_issues", 1);
        summary.putArray("error_codes").add("ENVELOPE_FORMAT");
        summary.put("checked_at", java.time.OffsetDateTime.now().toString());
        summary.put("validator_version", "v1.0.0");
        root.put("raw_text", raw);
        return root.toString();
    }

    private String popFromQueue() {
        try {
            return redisTemplate.opsForList().leftPop(
                appProperties.getRedis().getInputQueue(),
                appProperties.getRedis().getPopTimeoutSec(),
                TimeUnit.SECONDS
            );
        } catch (Exception e) {
            log.error("Error popping from Redis queue", e);
            return null;
        }
    }

    // =========================
    // Main Loop
    // =========================
    @Scheduled(fixedDelay = 1000) // every 1 second
    public void processQueue() {
        if (!acquireLock()) {
            log.debug("⏳ Lock acquired by another instance, skipping...");
            return;
        }

        try {
            log.debug("🔒 Lock acquired, processing Redis queue...");

            List<String> messages = new ArrayList<>();
            String message;
            while (messages.size() < appProperties.getSender().getMaxBatch()
                && (message = popFromQueue()) != null) {
                messages.add(message);
            }

            if (!messages.isEmpty()) {
                log.info("📤 Sending {} messages to Kafka", messages.size());
                sendToKafka(messages);
            } else {
                log.debug("📭 Queue is empty, nothing to process");
            }

        } catch (Exception e) {
            log.error("❌ Error processing Redis queue", e);
            dataMetrics.incrementKafkaError();
        } finally {
            releaseLock();
            log.debug("🔓 Lock released");
        }
    }

    private void sendToKafka(List<String> messages) {
        int successCount = 0;
        int retryCount = 0;
        int failureCount = 0;
        long startTime = System.currentTimeMillis();

        for (String messageWithTopic : messages) {
            String messageId = generateMessageId(messageWithTopic);
            int currentRetry = getRetryCount(messageId);

            if (currentRetry >= appProperties.getSender().getMaxRetryAttempts()) {
                log.warn("🚫 Message exceeded max retry attempts ({}), moving to dead letter: {}",
                        appProperties.getSender().getMaxRetryAttempts(),
                        messageWithTopic.substring(0, Math.min(100, messageWithTopic.length())));
                moveToDeadLetterQueue(messageWithTopic);
                failureCount++;
                continue;
            }

            try {
                // Expecting "topic|payload"
                int separatorIndex = messageWithTopic.indexOf('|');
                if (separatorIndex <= 0) {
                    String wrapped = buildEnvelopeFormatError(messageWithTopic);
                    var future = kafkaTemplate.send(appProperties.getErrorTopic(), wrapped);
                    future.get(appProperties.getSender().getSendTimeoutMs(), TimeUnit.MILLISECONDS);
                    successCount++;
                    clearRetryCount(messageId);
                    continue;
                }

                String topic = messageWithTopic.substring(0, separatorIndex);
                String message = messageWithTopic.substring(separatorIndex + 1);

                // Validate & flag; reroute if invalid
                PayloadValidator.Result vr = PayloadValidator.validateByFlagsOnly(message);
                if (!vr.valid()) {
                    log.warn("🛑 Routing to error-topic. codes={}, sample='{}'",
                            String.join(",", vr.codes()),
                            message.substring(0, Math.min(120, message.length())));
                    topic   = appProperties.getErrorTopic();
                    message = vr.enrichedJson();
                } else {
                    log.debug("✅ Valid payload, keep topic='{}'", topic);
                }

                var future = kafkaTemplate.send(topic, message);
                future.get(appProperties.getSender().getSendTimeoutMs(), TimeUnit.MILLISECONDS);

                successCount++;
                clearRetryCount(messageId);
                log.debug("✅ Sent message to topic: {}, length: {}", topic, message.length());

            } catch (Exception e) {
                log.error("❌ Failed to send message to Kafka (attempt {}): {}",
                        currentRetry + 1, e.getMessage());

                incrementRetryCount(messageId);
                retryCount++;

                try {
                    redisTemplate.opsForList().rightPush(
                        appProperties.getRedis().getInputQueue(),
                        messageWithTopic
                    );
                    log.debug("🔄 Message queued for retry (attempt {})", currentRetry + 1);
                } catch (Exception redisError) {
                    log.error("Failed to push back to input queue for retry", redisError);
                }
            }
        }

        long processingTime = System.currentTimeMillis() - startTime;
        dataMetrics.recordBatchProcessed(messages.size(), processingTime);
        dataMetrics.incrementKafkaSuccess(successCount);

        if (retryCount > 0) {
            log.warn("🔄 Kafka send result: {}/{} successful, {} retries, {} failures in {}ms",
                    successCount, messages.size(), retryCount, failureCount, processingTime);
        } else {
            log.info("📊 Kafka send result: {}/{} successful in {}ms",
                    successCount, messages.size(), processingTime);
        }
    }

    // =========================
    // Recovery & Health
    // =========================
    private void moveToDeadLetterQueue(String message) {
        try {
            redisTemplate.opsForList().rightPush(
                appProperties.getRedis().getProcessingQueue() + "_dead",
                message
            );
            log.error("💀 Message moved to dead letter queue: {}",
                    message.substring(0, Math.min(100, message.length())));
        } catch (Exception e) {
            log.error("Failed to move message to dead letter queue", e);
        }
    }

    @Scheduled(fixedDelay = 300000) // every 5 minutes
    public void recoverStuckMessages() {
        if (!acquireLock()) return;

        try {
            log.info("🔄 Checking for stuck messages in processing queue...");

            Long processingSize = redisTemplate.opsForList().size(appProperties.getRedis().getProcessingQueue());
            if (processingSize != null && processingSize > 0) {
                log.warn("🔄 Found {} stuck messages in processing queue, recovering...", processingSize);

                int recoveredCount = 0;
                String message;
                while ((message = redisTemplate.opsForList().rightPop(appProperties.getRedis().getProcessingQueue())) != null) {
                    redisTemplate.opsForList().leftPush(appProperties.getRedis().getInputQueue(), message);
                    recoveredCount++;
                    if (recoveredCount >= 1000) break;
                }
                log.info("✅ Recovery completed: {} messages moved back to input queue", recoveredCount);
            }
        } catch (Exception e) {
            log.error("Failed to cleanup stuck messages", e);
        } finally {
            releaseLock();
        }
    }

    @Scheduled(fixedDelay = 60000) // every 1 minute
    public void recoverDeadLetterQueue() {
        if (!acquireLock()) return;

        try {
            log.info("🔄 Checking for messages in dead letter queue...");

            String deadLetterQueue = appProperties.getRedis().getProcessingQueue() + "_dead";
            Long deadLetterSize = redisTemplate.opsForList().size(deadLetterQueue);

            if (deadLetterSize != null && deadLetterSize > 0) {
                log.warn("🔄 Found {} messages in dead letter queue, attempting recovery...", deadLetterSize);

                int recoveredCount = 0;
                String message;

                while ((message = redisTemplate.opsForList().rightPop(deadLetterQueue)) != null) {
                    String messageId = generateMessageId(message);
                    clearRetryCount(messageId);

                    redisTemplate.opsForList().leftPush(appProperties.getRedis().getInputQueue(), message);
                    recoveredCount++;

                    log.info("🔄 Recovered message from dead letter queue (attempt {})", recoveredCount);
                    if (recoveredCount >= appProperties.getSender().getDeadLetterRecoveryLimit()) break;
                }

                log.info("✅ Dead letter recovery completed: {} messages moved back to input queue", recoveredCount);
            }
        } catch (Exception e) {
            log.error("Error recovering dead letter queue", e);
        } finally {
            releaseLock();
        }
    }

    public boolean isHealthy() {
        try {
            redisTemplate.getConnectionFactory().getConnection().ping();
            kafkaTemplate.execute(producer -> {
                producer.partitionsFor("health-check-topic");
                return true;
            });
            return true;
        } catch (Exception e) {
            log.error("Health check failed", e);
            return false;
        }
    }
}