package com.practice.MemoryLeak;

import java.util.ArrayList;
import java.util.List;

/*A memory leak in Java occurs when objects are no longer needed but are still referenced, Ex-commonly through static collections.
The garbage collector cannot reclaim reachable objects, even if they are logically unused.

Java has GC, but GC cannot collect reachable objects.
Memory leaks are about references, not lack of GC.

✅ Why this is a memory leak

Objects are no longer needed after processRequest()
Still referenced by static list
GC cannot free them*/
public class MemoryLeak1 {

    // Static collection lives for the entire JVM lifecycle
    private static final List<byte[]> cache = new ArrayList<>();

    public static void main(String[] args) {

        // Simulate a batch/job processing scenario
        for (int i = 0; i < 1000; i++) {
            processRequest();
        }

        // At this point, cache still holds references
        // Even though data is no longer needed
        System.out.println("Finished processing");
        System.out.println("Cache size: " + cache.size());
    }

    private static void processRequest() {
        // Large object added per request
        byte[] data = new byte[1024 * 1024]; // 1MB

        // Object is unintentionally retained
        cache.add(data);
    }
}

