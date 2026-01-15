package com.jalin.transform_atmc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSourceConfig {

    private final AppProperties app;

    @Bean
    public DataSource dataSource() {
        if (!StringUtils.hasText(app.getMysqlUrl())) {
            throw new IllegalStateException("Database URL (app.mysqlUrl) is not configured. Please check your environment variables or configuration files.");
        }

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(app.getMysqlUrl());
        cfg.setUsername(app.getMysqlUser());
        cfg.setPassword(app.getMysqlPassword());

        // Default jika tidak diset di env var
        cfg.setMaximumPoolSize(app.getHikariMaxPoolSize() != null ? app.getHikariMaxPoolSize() : 10);
        cfg.setConnectionTimeout(app.getHikariConnTimeoutMs() != null ? app.getHikariConnTimeoutMs() : 30000L);
        
        log.info("MySQL pool configured for URL: {}, Max Pool Size: {}", cfg.getJdbcUrl(), cfg.getMaximumPoolSize());

        return new HikariDataSource(cfg);
    }
}
