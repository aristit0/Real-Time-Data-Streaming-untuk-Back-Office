package dev.example.producer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Slf4j
@Component
public class TopicVerifier {

    @Value("${app.default-topic:transaction_raw}")
    private String defaultTopic;

    // Pattern untuk validasi nama topic Kafka
    private static final Pattern TOPIC_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");
    private static final int MAX_TOPIC_LENGTH = 255;

    /**
     * Mendapatkan default topic
     */
    public String getDefaultTopic() {
        return defaultTopic;
    }

    /**
     * Validasi nama topic Kafka
     * Rules: 
     * - Tidak boleh null atau empty
     * - Maksimal 255 karakter
     * - Hanya boleh mengandung huruf, angka, dot, underscore, dash
     * - Tidak boleh diawali atau diakhiri dengan dot
     */
    public boolean isValidTopic(String topicName) {
        if (topicName == null || topicName.trim().isEmpty()) {
            return false;
        }

        String trimmedTopic = topicName.trim();
        
        // Check length
        if (trimmedTopic.length() > MAX_TOPIC_LENGTH) {
            log.warn("Topic name too long: {}", trimmedTopic);
            return false;
        }

        // Check karakter yang diizinkan
        if (!TOPIC_PATTERN.matcher(trimmedTopic).matches()) {
            log.warn("Topic name contains invalid characters: {}", trimmedTopic);
            return false;
        }

        // Check tidak diawali/diakhiri dot
        if (trimmedTopic.startsWith(".") || trimmedTopic.endsWith(".")) {
            log.warn("Topic name cannot start or end with dot: {}", trimmedTopic);
            return false;
        }

        // Check tidak mengandung ".."
        if (trimmedTopic.contains("..")) {
            log.warn("Topic name cannot contain consecutive dots: {}", trimmedTopic);
            return false;
        }

        return true;
    }

    /**
     * Validasi topic dan return default jika tidak valid
     */
    public String getValidatedTopic(String topicName) {
        if (topicName != null && isValidTopic(topicName)) {
            return topicName.trim();
        }
        return defaultTopic;
    }

    /**
     * Log topic information untuk debugging
     */
    public void logTopicInfo() {
        log.info("Default topic configured: {}", defaultTopic);
    }
}