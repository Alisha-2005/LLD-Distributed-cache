package cache.db;

/**
 * Interface representing standard database operations.
 */
public interface Database<K, V> {
    V read(K key);
    void write(K key, V value);
}
