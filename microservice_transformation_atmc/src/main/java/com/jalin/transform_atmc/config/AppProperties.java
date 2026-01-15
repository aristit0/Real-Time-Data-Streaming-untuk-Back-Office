package com.jalin.transform_atmc.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component // <-- ANOTASI PENTING DITAMBAHKAN
@ConfigurationProperties(prefix = "app")
@Getter // Menggunakan Getter/Setter Lombok agar lebih bersih
@Setter
public class AppProperties {

    // ===== Identity/metadata =====
    private String name;
    private String env;
    private String version;

    // ===== Kafka =====
    private String kafkaBootstrap;
    private String schemaRegistryUrl;
    private String consumerGroup;
    private String inputTopic;
    private String outputTopic;

    // ===== Feature flags =====
    private Boolean indexEnabled;
    private Boolean unmask;
    private Boolean allTransaction;
    private Boolean includeOldVersion;

    // ===== DB (MySQL) & Hikari =====
    private String mysqlUrl;
    private String mysqlUser;
    private String mysqlPassword;
    private Integer hikariMaxPoolSize;
    private Long hikariConnTimeoutMs;

    // ... sisa field lainnya ...
    private Integer hkHour;
    private Integer hkRangeDays;
    private Integer trxRangeLimitPullDays;
    private Integer maxQueueCapMultiplier;

    // Method summary tetap sama
    public String summarySafe() {
        return "AppProperties{" +
                "env='" + env + '\'' +
                ", inputTopic='" + inputTopic + '\'' +
                ", outputTopic='" + outputTopic + '\'' +
                ", kafkaBootstrap='" + kafkaBootstrap + '\'' +
                ", schemaRegistryUrl='" + schemaRegistryUrl + '\'' +
                '}';
    }
}
