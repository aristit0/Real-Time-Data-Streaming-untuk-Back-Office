package dev.example.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class KafkaHealthChecker {
    private static final Logger log = LoggerFactory.getLogger(KafkaHealthChecker.class);
    
    private final KafkaTemplate<String, String> kafka;
    private volatile boolean isHealthy = true;
    private final AtomicLong lastCheck = new AtomicLong();
    private final long healthCheckInterval;
    private final long healthCheckTimeout;
    private final int maxConsecutiveFailures;
    
    private int consecutiveFailures = 0;
    private long lastHealthyTime = 0;

    public KafkaHealthChecker(
        KafkaTemplate<String, String> kafka,
        @Value("${app.sender.health-check-interval-ms:1000}") long healthCheckInterval, // 1 detik
        @Value("${app.sender.health-check-timeout-ms:1000}") long healthCheckTimeout,   // 1 detik
        @Value("${app.sender.max-consecutive-failures:1}") int maxConsecutiveFailures
    ) {
        this.kafka = kafka;
        this.healthCheckInterval = healthCheckInterval;
        this.healthCheckTimeout = healthCheckTimeout;
        this.maxConsecutiveFailures = maxConsecutiveFailures;
    }

    public boolean isKafkaHealthy() {
        long now = System.currentTimeMillis();
        
        // Jika baru saja healthy (< 2 detik lalu), skip check untuk performance
        if (isHealthy && (now - lastHealthyTime) < 2000) {
            return true;
        }
        
        if (now - lastCheck.get() > healthCheckInterval) {
            checkHealth();
        }
        return isHealthy;
    }

    private void checkHealth() {
        try {
            // Gunakan future dengan timeout sangat ketat
            var future = kafka.send("__health_check", "ping", "health-check-" + System.currentTimeMillis());
            future.get(healthCheckTimeout, TimeUnit.MILLISECONDS);
            
            isHealthy = true;
            consecutiveFailures = 0;
            lastHealthyTime = System.currentTimeMillis();
            lastCheck.set(System.currentTimeMillis());
            
        } catch (Exception e) {
            consecutiveFailures++;
            lastCheck.set(System.currentTimeMillis());
            
            if (consecutiveFailures >= maxConsecutiveFailures) {
                isHealthy = false;
                log.warn("Kafka marked as unhealthy after {} consecutive failures: {}", 
                        consecutiveFailures, e.getMessage());
            } else {
                log.debug("Kafka health check failed (attempt {}/{}): {}", 
                         consecutiveFailures, maxConsecutiveFailures, e.getMessage());
            }
        }
    }

    public void markHealthy() {
        isHealthy = true;
        consecutiveFailures = 0;
        lastHealthyTime = System.currentTimeMillis();
        lastCheck.set(System.currentTimeMillis());
        log.info("Kafka manually marked as healthy");
    }

    public void markUnhealthy() {
        isHealthy = false;
        consecutiveFailures = maxConsecutiveFailures;
        lastCheck.set(System.currentTimeMillis());
        log.warn("Kafka manually marked as unhealthy");
    }
    
    // Method untuk mendapatkan status detail (opsional untuk monitoring)
    public HealthStatus getHealthStatus() {
        return new HealthStatus(isHealthy, consecutiveFailures, lastCheck.get());
    }
    
    public record HealthStatus(boolean healthy, int consecutiveFailures, long lastCheckTime) {}
}