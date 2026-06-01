package com.aicontext.app.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    public static final String CONTEXT_SNAPSHOTS = "contextSnapshots";
    public static final String SEMANTIC_MEMORIES = "semanticMemories";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(CONTEXT_SNAPSHOTS, SEMANTIC_MEMORIES);
        manager.setCaffeine(Caffeine.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES));
        return manager;
    }
}
