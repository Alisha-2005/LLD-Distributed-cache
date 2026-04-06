package cache.eviction;

import java.util.HashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) completely implemented natively using DoublyLinkedList.
 */
public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {

    class DoublyLinkedListNode {
        K key;
        DoublyLinkedListNode prev;
        DoublyLinkedListNode next;

        public DoublyLinkedListNode(K key) {
            this.key = key;
        }
    }

    private DoublyLinkedListNode head;
    private DoublyLinkedListNode tail;
    private final Map<K, DoublyLinkedListNode> nodeMap;

    public LRUEvictionPolicy() {
        this.nodeMap = new HashMap<>();
        this.head = new DoublyLinkedListNode(null); // Dummy Head
        this.tail = new DoublyLinkedListNode(null); // Dummy Tail
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }

    @Override
    public void keyAccessed(K key) {
        if (nodeMap.containsKey(key)) {
            DoublyLinkedListNode node = nodeMap.get(key);
            detachNode(node);
            attachNodeToTail(node);
        } else {
            DoublyLinkedListNode newNode = new DoublyLinkedListNode(key);
            nodeMap.put(key, newNode);
            attachNodeToTail(newNode);
        }
    }

    @Override
    public K evict() {
        if (head.next == tail) {
            return null; // Empty
        }
        DoublyLinkedListNode firstNode = head.next;
        detachNode(firstNode);
        nodeMap.remove(firstNode.key);
        return firstNode.key;
    }

    private void detachNode(DoublyLinkedListNode node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void attachNodeToTail(DoublyLinkedListNode node) {
        node.prev = tail.prev;
        node.next = tail;
        tail.prev.next = node;
        tail.prev = node;
    }
}
