package de.bytestore.system.configuration;

import org.springframework.boot.autoconfigure.cache.CacheManagerCustomizer;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Configuration;

import static org.codehaus.groovy.runtime.InvokerHelper.asList;

@Configuration
public class SystemCacheConfiguration implements CacheManagerCustomizer<ConcurrentMapCacheManager> {

    /**
     * Customize the cache manager.
     *
     * @param cacheManager the {@code CacheManager} to customize
     */
    @Override
    public void customize(ConcurrentMapCacheManager cacheManager) {
        cacheManager.setCacheNames(asList("directory"));
    }
}

