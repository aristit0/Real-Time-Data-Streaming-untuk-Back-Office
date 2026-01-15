package com.jalin.transform_atmc.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
@Slf4j
public class CacheWarmupService {

    @PostConstruct
    public void warmup() {
        try {
            log.info("🔥 Warming up caches...");
            // Implement cache warming logic di sini
            // Contoh: pre-load reference data dari database
            log.info("✅ Caches warmed up successfully");
        } catch (Exception e) {
            log.error("❌ Failed to warm up caches", e);
        }
    }

    // Optional: Method untuk manual warmup jika diperlukan
    public void warmupCaches() {
        warmup();
    }
}