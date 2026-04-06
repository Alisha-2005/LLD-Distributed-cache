package cache.strategy;

import cache.node.CacheNode;
import java.util.List;

/**
 * Interface to determine which cache node should handle a given key.
 */
public interface DistributionStrategy<K> {
    /**
     * Given a key and list of nodes, determine the target node.
     */
    <V> CacheNode<K, V> getNode(K key, List<CacheNode<K, V>> nodes);
}
