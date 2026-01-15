package dev.example.producer;

import jakarta.annotation.PostConstruct;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;
import java.util.HashMap;

@Component
@RequiredArgsConstructor
public class DataMetrics {
    
    private final MeterRegistry meterRegistry;
    
    // Counters
    private Counter receivedCounter;
    private Counter enqueueSuccessCounter;
    private Counter enqueueFailureCounter;
    private Counter kafkaSuccessCounter;
    private Counter kafkaErrorCounter;
    private Counter kafkaUnhealthyCounter;
    private Counter successCounter; // ✅ TAMBAH COUNTER INI
    private Counter errorCounter;   // ✅ TAMBAH COUNTER INI
    
    // Gauges
    private AtomicLong inputQueueSize;
    private AtomicLong processingQueueSize;
    private AtomicLong totalQueueSize;
    
    // Timers
    private Timer sendLatencyTimer;
    private Timer redisEnqueueTimer;
    
    @PostConstruct
    public void init() {
        // Initialize counters
        receivedCounter = Counter.builder("ingest_received_total")
            .description("Total number of received messages")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        enqueueSuccessCounter = Counter.builder("ingest_enqueue_success_total")
            .description("Total number of successfully enqueued messages to Redis")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        enqueueFailureCounter = Counter.builder("ingest_enqueue_failure_total")
            .description("Total number of failed enqueue operations to Redis")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        kafkaSuccessCounter = Counter.builder("ingest_kafka_success_total")
            .description("Total number of successfully sent messages to Kafka")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        kafkaErrorCounter = Counter.builder("ingest_kafka_error_total")
            .description("Total number of failed send operations to Kafka")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        kafkaUnhealthyCounter = Counter.builder("ingest_kafka_unhealthy_total")
            .description("Total number of Kafka unhealthy events")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        // ✅ TAMBAH COUNTER-CONTER INI
        successCounter = Counter.builder("ingest_success_total")
            .description("Total number of successfully processed messages")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        errorCounter = Counter.builder("ingest_error_total")
            .description("Total number of failed message processing")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
        
        // Initialize gauges
        inputQueueSize = meterRegistry.gauge("ingest_queue_size", 
            new AtomicLong(0));
            
        processingQueueSize = meterRegistry.gauge("ingest_processing_queue_size", 
            new AtomicLong(0));
            
        totalQueueSize = meterRegistry.gauge("ingest_total_queue_size", 
            new AtomicLong(0));
        
        // Initialize timers
        sendLatencyTimer = Timer.builder("ingest_send_latency_ms")
            .description("Message send latency from Redis to Kafka in milliseconds")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
            
        redisEnqueueTimer = Timer.builder("ingest_redis_enqueue_latency_ms")
            .description("Redis enqueue operation latency in milliseconds")
            .tag("application", "rest-api-services")
            .register(meterRegistry);
    }
    
    // ✅ METODA UNTUK RECEIVED DATA
    public void incrementReceived() {
        receivedCounter.increment();
    }
    
    public void incrementEnqueueSuccess() {
        enqueueSuccessCounter.increment();
    }
    
    public void incrementEnqueueFailure() {
        enqueueFailureCounter.increment();
    }
    
    // ✅ METODA UNTUK KAFKA BRIDGE
    public void incrementKafkaSuccess(long count) {
        kafkaSuccessCounter.increment(count);
    }
    
    public void incrementKafkaError() {
        kafkaErrorCounter.increment();
    }
    
    public void recordKafkaUnhealthy() {
        kafkaUnhealthyCounter.increment();
    }
    
    // ✅ TAMBAH METODA INI UNTUK COMPATIBILITY
    public void incrementSuccess() {
        successCounter.increment();
    }
    
    public void incrementError() {
        errorCounter.increment();
    }
    
    // ✅ METODA UNTUK LATENCY
    public void recordSendLatency(long latencyMs) {
        sendLatencyTimer.record(latencyMs, TimeUnit.MILLISECONDS);
    }
    
    public void recordRedisEnqueueLatency(long latencyMs) {
        redisEnqueueTimer.record(latencyMs, TimeUnit.MILLISECONDS);
    }
    
    // ✅ METODA UNTUK QUEUE SIZES
    public void recordRedisQueueSizes(long inputSize, long processingSize) {
        if (inputQueueSize != null) inputQueueSize.set(inputSize);
        if (processingQueueSize != null) processingQueueSize.set(processingSize);
        if (totalQueueSize != null) totalQueueSize.set(inputSize + processingSize);
    }
    
    // ✅ METODA UNTUK BATCH PROCESSING METRICS
    public void recordBatchProcessed(int batchSize, long processingTimeMs) {
        recordSendLatency(processingTimeMs);
    }
    
    // ✅ METODA UNTUK GET CURRENT METRICS (optional - untuk debugging)
    public Map<String, Object> getCurrentMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("received_total", receivedCounter.count());
        metrics.put("enqueue_success_total", enqueueSuccessCounter.count());
        metrics.put("enqueue_failure_total", enqueueFailureCounter.count());
        metrics.put("kafka_success_total", kafkaSuccessCounter.count());
        metrics.put("kafka_error_total", kafkaErrorCounter.count());
        metrics.put("success_total", successCounter.count());
        metrics.put("error_total", errorCounter.count());
        metrics.put("input_queue_size", inputQueueSize != null ? inputQueueSize.get() : 0);
        metrics.put("processing_queue_size", processingQueueSize != null ? processingQueueSize.get() : 0);
        return metrics;
    }
}