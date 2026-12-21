package com.practice.MemoryLeak;

import java.util.LinkedHashMap;
import java.util.Map;

//LRU(Least Recently Used) keeps only the most recently used items and automatically throws away old ones so memory
// doesn’t fill up.
public class MemoryLeakFixedUsingLRU2 {

    private static final int MAX_ENTRIES = 100;

   /* accessOrder : true means,“keep entries ordered by recent use”
    Every time an entry is used or added, it becomes the most recent
    The oldest unused entry stays at the back*/

    // LRU cache using LinkedHashMap
    private static final Map<Integer, byte[]> cache = new LinkedHashMap<Integer, byte[]>(16, 0.75f, true) {

        // If the cache grows bigger than 100, remove the oldest unused item.
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, byte[]> eldest) {
            // Automatically remove old entries
            return size() > MAX_ENTRIES;
        }
    };

    public static void main(String[] args) {
        for (int i = 0; i < 1000; i++) {
            processRequest(i);
        }

        System.out.println("Cache size: " + cache.size());

//        for (Map.Entry<Integer, byte[]> entry : cache.entrySet()) {
//            System.out.println(entry.getKey());
//        }

    }

    private static void processRequest(int id) {
        cache.put(id, new byte[1024 * 1024]);
    }
}
