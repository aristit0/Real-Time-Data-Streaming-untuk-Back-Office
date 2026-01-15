package com.jalin.transform_atmc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;

@Configuration
public class TransformConfig {

    @Bean
    public ZoneId appZoneId(@Value("${spring.jackson.time-zone:Asia/Jakarta}") String tz) {
        return ZoneId.of(tz);
    }
}
