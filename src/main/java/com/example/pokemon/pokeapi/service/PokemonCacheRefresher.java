package com.example.pokemon.pokeapi.service;

import com.example.pokemon.config.PokemonCacheProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PokemonCacheRefresher {

    private final PokemonServices pokemonServices;
    private final PokemonCacheProperties cacheProperties;
    private final CacheManager cacheManager;

    @Scheduled(fixedDelayString = "${pokemon.cache.refresh-interval-ms}")
    public void refreshCache() {
        log.info("Starting scheduled Pokemon cache refresh (limit={}, pages={})",
                cacheProperties.getPageLimit(), cacheProperties.getPageCount());
        if (cacheProperties.isEvictBeforeRefresh()) {
            clearCache("pokemonListing");
            clearCache("pokemonWeakness");
        }

        int limit = cacheProperties.getPageLimit();
        for (int page = 0; page < cacheProperties.getPageCount(); page++) {
            int offset = page * limit;
            try {
                pokemonServices.getPokemonListing(offset, limit);
            } catch (Exception e) {
                log.warn("Failed to warm cache for offset={} limit={}", offset, limit, e);
            }
        }
    }

    private void clearCache(String name) {
        if (cacheManager == null) {
            return;
        }
        Cache cache = cacheManager.getCache(name);
        if (cache != null) {
            cache.clear();
            log.debug("Evicted cache '{}'", name);
        }
    }
}
