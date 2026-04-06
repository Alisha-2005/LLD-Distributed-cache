package cache.db;

import java.util.HashMap;
import java.util.Map;

/**
 * A mock simulated database for fulfilling cache misses.
 */
public class SimpleMockDatabase<K, V> implements Database<K, V> {
    private final Map<K, V> simulatedStorage = new HashMap<>();

    @Override
    public V read(K key) {
        System.out.println("  [DB] Reading key from Database: " + key);
        return simulatedStorage.get(key);
    }

    @Override
    public void write(K key, V value) {
        System.out.println("  [DB] Writing to Database: " + key + "=" + value);
        simulatedStorage.put(key, value);
    }
}
