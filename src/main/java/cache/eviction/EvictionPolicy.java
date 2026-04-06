package cache.eviction;

/**
 * Interface for pluggable eviction policies
 */
public interface EvictionPolicy<K> {
    
    /**
     * Records that a key was recently accessed.
     */
    void keyAccessed(K key);
    
    /**
     * Determines which key should be evicted based on the policy.
     * @return The key to evict, or null if empty.
     */
    K evict();
}
