package com.jalin.transform_atmc.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper om = JsonMapper.builder()
                .findAndAddModules() // register modul tambahan (JavaTime, dll)
                .build();
        om.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        return om;
    }
}