package dev.example.producer;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    
    private String defaultTopic;
    private String errorTopic = "transaction_raw_error"; // ✅ NEW
    private Redis redis = new Redis();
    private Sender sender = new Sender();

    @Data
    public static class Redis {
        private String inputQueue = "ingest_queue";
        private String processingQueue = "ingest_processing";
        private String lockKey = "ingest_lock";
        private long lockTimeoutMs = 30000;
        private long popTimeoutSec = 1;
    }

    @Data
    public static class Sender {
        private int maxBatch = 50;
        private long sendTimeoutMs = 3000;
        private int maxConsecutiveFailures = 3;
        private int maxRetryAttempts = 5;
        private long healthCheckIntervalMs = 1000;
        private long healthCheckTimeoutMs = 1000;
        private int deadLetterRecoveryLimit = 50; 
    }
}