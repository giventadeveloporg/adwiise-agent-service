package com.adwiiseagent.web.rest;

import com.adwiiseagent.cache.CompositeCacheManager;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for cache statistics, monitoring, and ops clear.
 * After out-of-band SQL updates, call {@code DELETE /api/cache/eventDetails}.
 */
@RestController
@RequestMapping("/api/cache")
public class CacheStatisticsResource {

    private static final Logger log = LoggerFactory.getLogger(CacheStatisticsResource.class);

    @Autowired
    private CompositeCacheManager compositeCacheManager;

    /**
     * Get cache statistics for all caches
     *
     * @return Map of cache names to their statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getCacheStatistics() {
        log.debug("REST request to get cache statistics");
        Map<String, Object> statistics = compositeCacheManager.getCacheStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * Get cache names
     *
     * @return List of cache names
     */
    @GetMapping("/names")
    public ResponseEntity<java.util.Collection<String>> getCacheNames() {
        log.debug("REST request to get cache names");
        return ResponseEntity.ok(compositeCacheManager.getCacheNames());
    }

    /**
     * Clear a named Caffeine cache (e.g. {@code eventDetails} after raw SQL updates).
     *
     * @param cacheName Spring cache name registered in {@link CompositeCacheManager}
     * @return 204 when cleared; 404 if the name is unknown and not creatable
     */
    @DeleteMapping("/{cacheName}")
    public ResponseEntity<Void> clearCache(@PathVariable String cacheName) {
        log.info("REST request to clear cache: {}", cacheName);
        Cache cache = compositeCacheManager.getCache(cacheName);
        if (cache == null) {
            return ResponseEntity.notFound().build();
        }
        cache.clear();
        log.info("Cleared cache: {}", cacheName);
        return ResponseEntity.noContent().build();
    }
}
