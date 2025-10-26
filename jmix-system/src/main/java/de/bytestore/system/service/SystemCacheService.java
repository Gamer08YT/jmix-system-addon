package de.bytestore.system.service;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
@Component("system_SystemCacheService")
public class SystemCacheService {

    /**
     * A map used to store key-value pairs for caching purposes.
     * The keys are unique identifiers represented as strings, and the values are objects
     * that can be retrieved or updated based on their associated keys.
     * This cache serves as a temporary storage to enhance performance or reduce
     * redundant processing by saving frequently accessed data in memory.
     */
    private HashMap<String, Object> cache = new HashMap<>();
    /**
     * A map that tracks the last access time (in milliseconds) for each key stored in the cache.
     * The keys are unique identifiers for cache entries, and the values represent
     * the timestamp of the last time the cache entry was accessed or updated.
     */
    private HashMap<String, Long> lastAccess = new HashMap<>();

    /**
     * Retrieves the cached value associated with the specified key.
     *
     * @param keyIO the unique identifier for the cache entry
     * @return the cached object if it exists, or null if no value is associated with the key
     */
    public Object getCached(String keyIO) {
        return cache.get(keyIO);
    }

    /**
     * Determines whether a given cache entry needs to be refreshed or added to the cache.
     * This is based on whether the key exists in the cache, its last access time,
     * and a provided expiration time in milliseconds.
     *
     * @param keyIO the unique identifier for the cache entry
     * @param millisIO the threshold time in milliseconds after which the cache entry is considered stale
     * @return true if the cache entry needs to be refreshed or added; false if it is still valid
     */
    public boolean needCache(String keyIO, long millisIO) {
        if (!this.cache.containsKey(keyIO)) {
            return true;
        }

        if (!this.lastAccess.containsKey(keyIO)) {
            return true;
        }

        if (System.currentTimeMillis() - this.lastAccess.get(keyIO) >= millisIO) {
            return true;
        }

        return false;
    }

    /**
     * Stores a key-value pair in the cache and updates the last access time for the given key.
     *
     * @param keyIO the unique identifier for the cache entry
     * @param valueIO the value to be stored in the cache
     */
    public void setCached(String keyIO, Object valueIO) {
        cache.put(keyIO, valueIO);
        lastAccess.put(keyIO, System.currentTimeMillis());
    }
}
