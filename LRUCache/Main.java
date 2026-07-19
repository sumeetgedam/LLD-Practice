import java.util.Map;
import java.util.HashMap;

import java.util.concurrent.locks.ReentrantLock;

class Node {

	int key;
	int value;

	Node prev;
	Node next;

	Node(int key, int value) {
		this.key = key;
		this.value = value;


	}
}

class LRUCache {

	private final int capacity;

	private final Map<Integer, Node> cache;

	private final Node head;
	private final Node tail;

	private final ReentrantLock lock = new ReentrantLock();

	public LRUCache(int capacity) {
		this.capacity = capacity;
		this.cache = new HashMap<>();

		head = new Node(-1, -1);
		tail = new Node(-1, -1);

		head.next = tail;
		tail.prev = head;
	}

	public int get(int key) {

		lock.lock();
		try {
			Node node = cache.get(key);
			if(node == null) {
				return -1;
			}
			moveToHead(node);
			return node.value;
		}finally {
			lock.unlock();
		}
		
	}
	
	public void put(int key, int value) {
		lock.lock();

		try {
			Node node = cache.get(key);
			if(node != null) {

				node.value = value;
				moveToHead(node);
				return;
			}
			Node newNode = new Node(key, value);

			cache.put(key, newNode);
			addToHead(newNode);

			if(cache.size() > capacity) {
				Node lruNode = removeTail();
				cache.remove(lruNode.key);
			}
		}finally {
			lock.unlock();
		}

	}

	private void addToHead(Node node) {
		node.next = head.next;
		node.prev = head;

		head.next.prev = node;
		head.next = node;
	}

	private void removeNode(Node node) {
		node.prev.next = node.next;
		node.next.prev = node.prev;
	}

	private void moveToHead(Node node) {
		removeNode(node);
		addToHead(node);
	}
	
	private Node removeTail() {
		Node tailPrev = tail.prev;
		removeNode(tailPrev);

		return tailPrev;
	}
}


public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		LRUCache cache = new LRUCache(2);
		
		cache.put(1, 10);
		System.out.println(cache.get(1));
		cache.put(2, 20);
		System.out.println(cache.get(1));
		System.out.println(cache.get(1));
		cache.put(3, 30);
		System.out.println(cache.get(2));

	}
}