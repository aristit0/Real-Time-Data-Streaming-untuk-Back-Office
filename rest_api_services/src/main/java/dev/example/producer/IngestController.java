package dev.example.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/") 
@RequiredArgsConstructor
public class IngestController {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final DataMetrics dataMetrics;
    private final RedisMessageBuffer redisMessageBuffer;
    private final TopicVerifier topicVerifier;
    private final KafkaBridgeService kafkaBridgeService; // ✅ ADD KAFKA BRIDGE SERVICE
    
    // ✅ ENDPOINT INGEST DATA
    @PostMapping("")
    public ResponseEntity<Map<String, Object>> ingestData(
            @RequestBody String rawData,
            @RequestParam(value = "topic", required = false) String topicName) {
        
        log.info("📥 Received ingest request, data length: {}", rawData.length());
        dataMetrics.incrementReceived();
        
        try {
            if (rawData == null || rawData.trim().isEmpty()) {
                dataMetrics.incrementEnqueueFailure();
                return ResponseEntity.badRequest().body(
                    Map.of("status", "error", "message", "Empty data not allowed"));
            }
            
            String targetTopic = (topicName != null && !topicName.trim().isEmpty()) 
                ? topicName.trim() 
                : topicVerifier.getDefaultTopic();
            
            if (!topicVerifier.isValidTopic(targetTopic)) {
                dataMetrics.incrementEnqueueFailure();
                return ResponseEntity.badRequest().body(
                    Map.of("status", "error", "message", "Invalid topic name"));
            }
            
            String messageWithTopic = targetTopic + "|" + rawData;
            redisMessageBuffer.pushToInputQueue(messageWithTopic);
            dataMetrics.incrementEnqueueSuccess();
            
            log.info("✅ Data ingested successfully to topic: {}, data length: {}", targetTopic, rawData.length());
            
            return ResponseEntity.ok().body(
                Map.of("status", "success", 
                      "message", "Data accepted for processing",
                      "topic", targetTopic,
                      "data_length", rawData.length()));
                      
        } catch (Exception e) {
            log.error("❌ Error ingesting data", e);
            dataMetrics.incrementEnqueueFailure();
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("status", "error", 
                      "message", "Internal server error: " + e.getMessage()));
        }
    }
    
    // ✅ HEALTH CHECK ENDPOINT
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            long inputQueueSize = redisMessageBuffer.getInputQueueSize();
            long processingQueueSize = redisMessageBuffer.getProcessingQueueSize();
            
            // Update metrics dengan queue sizes
            dataMetrics.recordRedisQueueSizes(inputQueueSize, processingQueueSize);
            
            return ResponseEntity.ok().body(
                Map.of("status", "healthy",
                      "input_queue_size", inputQueueSize,
                      "processing_queue_size", processingQueueSize,
                      "timestamp", System.currentTimeMillis()));
        } catch (Exception e) {
            log.error("Health check failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("status", "unhealthy",
                      "error", e.getMessage()));
        }
    }
    
    // ✅ BRIDGE HEALTH ENDPOINT
    @GetMapping("/bridge-health")
    public ResponseEntity<Map<String, Object>> bridgeHealth() {
        try {
            boolean isHealthy = kafkaBridgeService.isHealthy();
            long inputQueueSize = redisMessageBuffer.getInputQueueSize();
            long processingQueueSize = redisMessageBuffer.getProcessingQueueSize();
            
            return ResponseEntity.ok().body(
                Map.of("status", isHealthy ? "healthy" : "unhealthy",
                      "service", "redis-kafka-bridge",
                      "input_queue_size", inputQueueSize,
                      "processing_queue_size", processingQueueSize,
                      "timestamp", System.currentTimeMillis()));
        } catch (Exception e) {
            log.error("Bridge health check failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("status", "unhealthy",
                      "error", e.getMessage()));
        }
    }
    
    // ✅ INFO ENDPOINT
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok().body(
            Map.of("service", "REST API Services",
                  "version", "1.0.0",
                  "description", "Data Ingestion Service with Redis-Kafka Bridge",
                  "status", "running",
                  "features", Map.of(
                      "ingest", "POST / (with JSON body)",
                      "health", "GET /health", 
                      "bridge_health", "GET /bridge-health",
                      "info", "GET /info"
                  )));
    }
    
    // ✅ ROOT ENDPOINT
    @GetMapping("")
    public ResponseEntity<Map<String, Object>> root() {
        return ResponseEntity.ok().body(
            Map.of("service", "REST API Services",
                  "version", "1.0.0", 
                  "description", "High-throughput data ingestion service",
                  "endpoints", Map.of(
                      "ingest", "POST / (with JSON body)",
                      "health", "GET /health",
                      "bridge_health", "GET /bridge-health", 
                      "info", "GET /info"
                  ),
                  "architecture", "HTTP → Redis Queue → Kafka Bridge → Kafka"));
    }
    
    // ✅ QUEUE STATUS ENDPOINT (optional - untuk monitoring)
    @GetMapping("/queue-status")
    public ResponseEntity<Map<String, Object>> queueStatus() {
        try {
            long inputQueueSize = redisMessageBuffer.getInputQueueSize();
            long processingQueueSize = redisMessageBuffer.getProcessingQueueSize();
            boolean bridgeHealthy = kafkaBridgeService.isHealthy();
            
            return ResponseEntity.ok().body(
                Map.of("input_queue_size", inputQueueSize,
                      "processing_queue_size", processingQueueSize,
                      "total_queue_size", inputQueueSize + processingQueueSize,
                      "bridge_healthy", bridgeHealthy,
                      "timestamp", System.currentTimeMillis()));
        } catch (Exception e) {
            log.error("Queue status check failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", e.getMessage()));
        }
    }
}