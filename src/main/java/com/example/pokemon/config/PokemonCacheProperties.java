package com.example.pokemon.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "pokemon.cache")
public class PokemonCacheProperties {

    /**
     * Milliseconds between cache refresh attempts.
     */
    private long refreshIntervalMs = 300_000;

    /**
     * Page size used when warming the cached list.
     */
    private int pageLimit = 20;

    /**
     * Number of pages to warm each refresh cycle.
     */
    private int pageCount = 5;

    /**
     * Whether to evict entries before warming the cache.
     */
    private boolean evictBeforeRefresh = true;
}
