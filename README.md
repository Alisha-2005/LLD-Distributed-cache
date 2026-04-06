# Distributed Cache System - Low Level Design (LLD)

This directory contains the Java implementation of a Distributed Cache System strictly adhering to Object-Oriented principles and core Design Patterns.

## Architecture and Class Diagram

We employ the **Strategy Pattern** heavily to encapsulate Distribution and Eviction behaviors. This guarantees high cohesion, loose coupling, and straightforward extensibility.

```mermaid
classDiagram
    class DistributedCacheManager~K,V~ {
        -List~CacheNode~K,V~~ nodes
        -DistributionStrategy~K~ distributionStrategy
        -Database~K,V~ dbFallback
        +get(key: K) V
        +put(key: K, value: V) void
    }

    class CacheNode~K,V~ {
        -int nodeId
        -int capacity
        -Map~K,V~ storage
        -EvictionPolicy~K~ evictionPolicy
        +get(key: K) V
        +put(key: K, value: V) void
        +isFull() boolean
    }

    class DistributionStrategy~K~ {
        <<interface>>
        +getNode(key: K, nodes) CacheNode
    }

    class ModuloDistributionStrategy~K~ {
        +getNode(key: K, nodes) CacheNode
    }

    class EvictionPolicy~K~ {
        <<interface>>
        +keyAccessed(key: K) void
        +evict() K
    }

    class LRUEvictionPolicy~K~ {
        +keyAccessed(key: K) void
        +evict() K
    }

    class Database~K,V~ {
        <<interface>>
    }

    DistributedCacheManager o-- CacheNode
    DistributedCacheManager o-- DistributionStrategy
    DistributedCacheManager o-- Database
    CacheNode o-- EvictionPolicy
    DistributionStrategy <|.. ModuloDistributionStrategy
    EvictionPolicy <|.. LRUEvictionPolicy
```

## System Explanations

### 1. How data is distributed across nodes
Data distribution is entirely outsourced to the `DistributionStrategy` interface. When `put(key, value)` or `get(key)` is called on the `DistributedCacheManager`, the manager queries the strategy to identify the specific `CacheNode` responsible for the key. 

In the initial implementation, `ModuloDistributionStrategy` computes `Math.abs(key.hashCode()) % numberOfNodes` to route keys uniformly. Because it is an interface, scaling this setup to more complex strategies like **Consistent Hashing** can be done simply by injecting a different `DistributionStrategy` into the Manager, with zero code alterations required in the Manager itself.

### 2. How cache miss is handled
A cache miss is handled natively in the `DistributedCacheManager`.
- The Manager routes a `get(key)` request to the target `CacheNode`.
- If the `CacheNode` returns `null` (key not resident), the Manager acknowledges a **Cache Miss**.
- The Manager fetches the missing item seamlessly from the attached `Database` via `database.read(key)`.
- Upon successful retrieval, the Manager pushes this raw value back explicitly into the `CacheNode` using `put(key, value)`.
- Finally, the Manager returns the value to the caller. Ensuing requests for this key yield a **Cache Hit**.

### 3. How eviction works
Eviction handling works at the **Node level**. Each `CacheNode` contains its own dedicated instance of an `EvictionPolicy`.
- Every time a node accesses or overwrites an item, it signals the `EvictionPolicy` via `keyAccessed(key)`.
- Before adding a *new* item, the node checks if it `isFull()`. If capacity is breached, the node requests an eviction candidate: `K evictedKey = evictionPolicy.evict()`.
- The node subsequently wipes this `evictedKey` from its resident HashMap. 

Currently, `LRUEvictionPolicy` implements this behavior effectively in $O(1)$ time by maintaining a native `DoublyLinkedList` and a mapping bridging key-to-node. Whenever a key is accessed, its node detaches and moves dynamically to the tail (Most Recently Used). When memory reaches peak, the head's immediate neighbor (Least Recently Used) pops out for eviction.

### 4. How the design supports future extensibility
This LLD strongly couples to **Interfaces** instead of concrete classes:
- **Distribution Extensibility:** Want to transition from Modulo to Consistent Hashing? Just write `class ConsistentHashingStrategy implements DistributionStrategy` and configure the CacheManager to use it.
- **Eviction Extensibility:** Want to support LFU or MRU cache eviction formats? Just write `class LFUEvictionPolicy implements EvictionPolicy` and pass its supplier logic to the CacheManager constructor. The `CacheNode` will respect it seamlessly.
- **DataSource Extensibility:** The `Database` operates under an interface layer, enabling straightforward substitution from `SimpleMockDatabase` bindings to actual robust remote database networks.
