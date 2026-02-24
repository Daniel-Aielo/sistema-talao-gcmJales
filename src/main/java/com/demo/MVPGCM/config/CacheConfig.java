package com.demo.MVPGCM.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();

        // Configuracao padrao: 1 hora de expiracao, max 1000 entradas
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .maximumSize(1000)
            .recordStats());

        // Nomes dos caches disponiveis
        cacheManager.setCacheNames(java.util.List.of(
            "naturezas_ativas",
            "grupos_natureza_ativos",
            "viaturas_ativas",
            "gcms_ativos",
            "lotacoes_distintas",
            "kpis_dashboard"
        ));

        return cacheManager;
    }
}
