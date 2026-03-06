package com.servicewhale.agenthubmiddleware.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager mgr = new CaffeineCacheManager(
                "idmapByCw", "idmapBySw", "idmapRowBySw", "idmapRowByCw",
                "conversationByAccAndConvo");
        mgr.setCaffeine(Caffeine.newBuilder()
                .maximumSize(100_000));   // plenty of contractors / conversations
        return mgr;
    }
}
