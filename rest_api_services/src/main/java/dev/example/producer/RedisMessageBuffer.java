package dev.example.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageBuffer {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    // Queue names
    private static final String INPUT_QUEUE = "ingest_queue";
    private static final String PROCESSING_QUEUE = "ingest_processing";
    private static final String LOCK_KEY = "ingest_lock";
    
    private static final long LOCK_TIMEOUT_MS = 30000;
    private static final int POP_TIMEOUT_SEC = 1; // ✅ REDUCE TIMEOUT untuk empty queue
    
    /**
     * Push message ke input queue (dari REST API)
     */
    public void pushToInputQueue(String message) {
        try {
            redisTemplate.opsForList().leftPush(INPUT_QUEUE, message);
            log.debug("Message pushed to input queue, current size: {}", 
                     redisTemplate.opsForList().size(INPUT_QUEUE));
        } catch (Exception e) {
            log.error("Failed to push message to Redis input queue", e);
            throw new RuntimeException("Redis push failed", e);
        }
    }
    
    /**
     * BRPOPLPUSH atomic operation - memindahkan message dari input ke processing queue
     * Return null jika tidak ada message (bukan error)
     */
    public String popForProcessing() {
        try {
            String message = redisTemplate.opsForList().rightPopAndLeftPush(
                INPUT_QUEUE, 
                PROCESSING_QUEUE, 
                POP_TIMEOUT_SEC,  // ✅ Hanya timeout 1 detik untuk empty queue
                TimeUnit.SECONDS
            );
            
            if (message != null) {
                log.debug("Message moved to processing queue: {}", message.substring(0, Math.min(50, message.length())));
            }
            
            return message; // ✅ Return null jika tidak ada message (bukan error)
            
        } catch (Exception e) {
            log.error("Failed to pop message from Redis", e);
            return null; // ✅ Return null pada error juga
        }
    }
    
    /**
     * Remove message dari processing queue setelah sukses dikirim ke Kafka
     */
    public void acknowledgeProcessed(String message) {
        try {
            Long removed = redisTemplate.opsForList().remove(PROCESSING_QUEUE, 1, message);
            if (removed != null && removed > 0) {
                log.debug("Message acknowledged and removed from processing queue");
            } else {
                log.warn("Message not found in processing queue during acknowledge");
            }
        } catch (Exception e) {
            log.error("Failed to acknowledge message", e);
        }
    }
    
    /**
     * Memindahkan message kembali ke input queue (jika gagal processing)
     */
    public void returnToInputQueue(String message) {
        try {
            // Gunakan Lua script untuk atomic operation
            Long result = redisTemplate.execute(
                new DefaultRedisScript<>(
                    "local processing_key = KEYS[1]\n" +
                    "local input_key = KEYS[2]\n" +
                    "local message = ARGV[1]\n" +
                    "local removed = redis.call('LREM', processing_key, 1, message)\n" +
                    "if removed and removed > 0 then\n" +
                    "    redis.call('LPUSH', input_key, message)\n" +
                    "    return 1\n" +
                    "else\n" +
                    "    return 0\n" +
                    "end",
                    Long.class
                ),
                List.of(PROCESSING_QUEUE, INPUT_QUEUE),
                message
            );
            
            if (result != null && result > 0) {
                log.debug("Message returned to input queue due to processing failure");
            } else {
                log.warn("Failed to return message to input queue - message not found in processing queue");
            }
        } catch (Exception e) {
            log.error("Failed to return message to input queue", e);
        }
    }
    
    /**
     * Mendapatkan size dari input queue
     */
    public long getInputQueueSize() {
        try {
            Long size = redisTemplate.opsForList().size(INPUT_QUEUE);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.error("Failed to get input queue size", e);
            return 0;
        }
    }
    
    /**
     * Mendapatkan size dari processing queue
     */
    public long getProcessingQueueSize() {
        try {
            Long size = redisTemplate.opsForList().size(PROCESSING_QUEUE);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.error("Failed to get processing queue size", e);
            return 0;
        }
    }
    
    /**
     * Cleanup stuck messages di processing queue (untuk recovery)
     */
    public void cleanupStuckMessages() {
        try {
            Long processingSize = redisTemplate.opsForList().size(PROCESSING_QUEUE);
            if (processingSize != null && processingSize > 0) {
                log.warn("Found {} stuck messages in processing queue, moving back to input", processingSize);
                
                // Pindahkan semua messages dari processing kembali ke input
                String message;
                int movedCount = 0;
                while ((message = redisTemplate.opsForList().rightPop(PROCESSING_QUEUE)) != null) {
                    redisTemplate.opsForList().leftPush(INPUT_QUEUE, message);
                    movedCount++;
                    if (movedCount >= 1000) break; // Limit untuk prevent infinite loop
                }
                
                log.info("Recovery completed: {} messages moved back to input queue", movedCount);
            }
        } catch (Exception e) {
            log.error("Failed to cleanup stuck messages", e);
        }
    }
}