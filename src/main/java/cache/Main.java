package cache;

import cache.db.Database;
import cache.db.SimpleMockDatabase;
import cache.eviction.LRUEvictionPolicy;
import cache.strategy.DistributionStrategy;
import cache.strategy.ModuloDistributionStrategy;

public class Main {
    public static void main(String[] args) {
        // Initialize our fallback mock DB
        Database<String, String> db = new SimpleMockDatabase<>();
        db.write("user1", "Alice");
        db.write("user2", "Bob");
        db.write("user3", "Charlie");
        db.write("user4", "Diana");

        System.out.println("\n--- Initiating Cache System ---");
        // Create 3 nodes, each holds up to 2 items locally
        DistributedCacheManager<String, String> cacheManager = new DistributedCacheManager<>(
                3,
                2,
                LRUEvictionPolicy::new,
                new ModuloDistributionStrategy<>(),
                db
        );

        System.out.println("\n--- Phase 1: Cache Miss & Auto Populate ---");
        // Causes Cache MISS, fetches from DB, puts it into appropriate nodes
        cacheManager.get("user1");
        cacheManager.get("user2");
        cacheManager.get("user3");

        System.out.println("\n--- Phase 2: Cache Hit ---");
        // Causes Cache HIT
        cacheManager.get("user3");
        cacheManager.get("user1");

        System.out.println("\n--- Phase 3: Pushing new items testing LRU Eviction ---");
        // These will push the items in their respective nodes (Mod hashing)
        // If they end up in the same node, they might hit the cap of 2 and evict
        for (int i = 5; i <= 10; i++) {
            cacheManager.put("user" + i, "Value_" + i);
        }
        
        System.out.println("\n--- Phase 4: Validating Eviction Effects ---");
        // If something got evicted, it will hit DB again causing Cache MISS
        cacheManager.get("user2");
    }
}
