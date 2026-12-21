//In traditional collection if one thread iterates and other tries to modify structural change then we get ConcurrentModificationException
//is thrown.

package com.practice.ConcurrentCollections;

import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

//public class ConcurrentHashMapExample2
//{
//	public static void main(String[] args)
//	{
//		HashMap<Integer, Integer> map = new HashMap<>();
//		map.put(1, 1);
//		map.put(2, 2);
//		map.put(3, 3);
//		map.put(4, 4);
//		map.put(5, 5);
//
//		Iterator<Integer> it = map.keySet().iterator();
//		while (it.hasNext())
//		{
//			int key = it.next();
//			System.out.println(map.get(key));
//			if (key == 2)
//			{
//				map.put(6, 6);
//			}
//		}
//	}
//}

// Q) Why is ConcurrentHashMap performance better than Hashtable and synchronizedMap?

// A) Hashtable and Collections.synchronizedMap acquire a lock on the *entire map*.
// → Only ONE thread can read/write at a time
//
// ConcurrentHashMap uses *fine-grained locking*.
// → Multiple threads can read/write concurrently on different parts of the map.
// → This drastically improves throughput in multi-threaded environments.

// Q) What is concurrency level in ConcurrentHashMap?
//
// A) (Pre-Java 8 explanation)
// Concurrency level defines the number of segments.
// Each segment is a mini hash table with its own lock.
// Higher concurrency level → more segments → more parallel writes.
//
// Formula:
// number of segments = concurrencyLevel
// Each segment manages multiple buckets.
//
// NOTE:
// Since Java 8, the concept of "segments" is removed internally.
// Locking is done at *bucket (bin) level* using CAS and synchronized blocks.
//✅ Interview Tip:
//Say: “Concurrency level was relevant till Java 7; in Java 8 it’s internally handled and ignored.”

// Multiple threads can READ simultaneously from ConcurrentHashMap
// because read operations are non-blocking and do not require locks.
//
// Reads NEVER block.
// Writes lock ONLY the specific bucket/bin being modified.
// So read and write CAN happen together as long as they are on different bins.

// ConcurrentHashMap is non-blocking for READ operations.
// Blocking happens ONLY during WRITE/UPDATE and ONLY on the affected bucket.
//
// Multiple threads can write simultaneously
// → as long as they are working on different buckets.

// Why NULL key/value is NOT allowed in ConcurrentHashMap?
//
// Because null return value creates ambiguity:
// map.get(key)
// → returns null
// Does it mean:
// 1) key is absent?
// 2) key is present but value is null?
//
// In concurrent environment, another thread might remove the key
// while current thread is reading.
//
// HashMap allows null because it is NOT thread-safe
// and concurrent ambiguity does not exist there.

// Internal working of ConcurrentHashMap (Java 8+):
//
// PUT operation:
// 1) Compute hash(key)
// 2) Find bucket index using (n - 1) & hash
// 3) If bucket is empty → insert using CAS (no lock)
// 4) If bucket is non-empty → lock only that bucket (synchronized)
// 5) If collisions increase → convert bucket to Tree (Red-Black Tree)
//
// GET operation:
// 1) Compute hash(key)
// 2) Locate bucket
// 3) Traverse list/tree
// 4) NO LOCK is used

public class ConcurrentHashMapExample2
{
	public static void main(String[] args)
	{
		ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>();
		map.put(1, 1);
		map.put(2, 2);
		map.put(3, 3);
		map.put(4, 4);
		map.put(5, 5);

		Iterator<Integer> it = map.keySet().iterator();
		while (it.hasNext())
		{
			int key = it.next();
			System.out.println(map.get(key));
			if (key == 2)
			{
				map.put(6, 6);
			}
		}
	}
}
