package cache.node;

import cache.eviction.EvictionPolicy;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a single cache node with a fixed capacity and independent eviction policy.
 */
public class CacheNode<K, V> {
    private final int id;
    private final int capacity;
    private final Map<K, V> storage;
    private final EvictionPolicy<K> evictionPolicy;

    public CacheNode(int id, int capacity, EvictionPolicy<K> evictionPolicy) {
        this.id = id;
        this.capacity = capacity;
        this.storage = new HashMap<>();
        this.evictionPolicy = evictionPolicy;
    }

    public int getId() {
        return id;
    }

    /**
     * Retrieves the value and notifies eviction policy. Returns null if missing.
     */
    public V get(K key) {
        if (storage.containsKey(key)) {
            evictionPolicy.keyAccessed(key);
            return storage.get(key);
        }
        return null; // Cache Miss locally
    }

    /**
     * Stores a key-value mapping. Performs eviction if capacity is reached.
     */
    public void put(K key, V value) {
        if (!storage.containsKey(key) && isFull()) {
            K evictedKey = evictionPolicy.evict();
            if (evictedKey != null) {
                storage.remove(evictedKey);
                System.out.println("  [Node " + id + "] Evicted key: " + evictedKey);
            }
        }
        storage.put(key, value);
        evictionPolicy.keyAccessed(key);
        System.out.println("  [Node " + id + "] Added/Updated key: " + key);
    }
    
    public void remove(K key) {
        storage.remove(key);
    }

    public boolean isFull() {
        return storage.size() >= capacity;
    }
}
