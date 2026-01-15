package dev.example.producer;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    /**
     * Customize meter registry dengan common tags saja
     * Spring Boot otomatis handle histogram configuration via application.yml
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config()
            .commonTags(
                "application", "rest-api-services",
                "namespace", "apps", 
                "environment", "production"
            );
    }
}