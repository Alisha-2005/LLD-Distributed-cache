package cache;

import cache.db.Database;
import cache.node.CacheNode;
import cache.strategy.DistributionStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Main coordinator for the Distributed Cache System.
 */
public class DistributedCacheManager<K, V> {
    private final List<CacheNode<K, V>> nodes;
    private final DistributionStrategy<K> distributionStrategy;
    private final Database<K, V> database;

    /**
     * @param nodeCount           Configurable number of nodes
     * nodeCapacity        Configurable capacity for each node
     * evictionPolicySupplier Produces a new EvictionPolicy instance per node
     */
    public DistributedCacheManager(
            int nodeCount, 
            int nodeCapacity, 
            Supplier<cache.eviction.EvictionPolicy<K>> evictionPolicySupplier,
            DistributionStrategy<K> distributionStrategy, 
            Database<K, V> database) {
        
        this.nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(new CacheNode<>(i, nodeCapacity, evictionPolicySupplier.get()));
        }
        this.distributionStrategy = distributionStrategy;
        this.database = database;
    }

    /**
     * Retrieves the value from the cache. On miss, fetches from DB, caches it natively, then returns.
     */
    public V get(K key) {
        CacheNode<K, V> targetNode = distributionStrategy.getNode(key, nodes);
        System.out.println("[CacheManager] Routing GET for key '" + key + "' to Node " + targetNode.getId());

        V value = targetNode.get(key);
        if (value != null) {
            System.out.println("[CacheManager] Cache HIT returning value.");
            return value;
        }

        System.out.println("[CacheManager] Cache MISS. Fetching from Database...");
        value = database.read(key);

        if (value != null) {
            targetNode.put(key, value); // Populate cache for subsequent requests
        }

        return value;
    }

    /**
     * Stores value in cache node based on distribution. Also assumes DB updates synchronously.
     */
    public void put(K key, V value) {
        CacheNode<K, V> targetNode = distributionStrategy.getNode(key, nodes);
        System.out.println("[CacheManager] Routing PUT for key '" + key + "' to Node " + targetNode.getId());
        
        // Write-through to database
        database.write(key, value);
        
        // Store in cache
        targetNode.put(key, value);
    }
}
