package cache.strategy;

import cache.node.CacheNode;
import java.util.List;

/**
 * Distributes keys across nodes using a simple modulo on the hash code.
 */
public class ModuloDistributionStrategy<K> implements DistributionStrategy<K> {
    @Override
    public <V> CacheNode<K, V> getNode(K key, List<CacheNode<K, V>> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalArgumentException("No cache nodes available.");
        }
        int hash = key.hashCode();
        // Handle negative hashcodes smoothly
        int index = Math.abs(hash) % nodes.size();
        return nodes.get(index);
    }
}
