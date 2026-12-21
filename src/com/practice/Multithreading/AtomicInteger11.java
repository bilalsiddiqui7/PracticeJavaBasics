package com.practice.Multithreading;

import java.util.concurrent.atomic.AtomicInteger;

//AtomicInteger provides atomic operations on an integer value, making it useful when multiple threads update the same variable concurrently.

//Volatile → "Can other threads SEE my latest change?"

//Atomicity → "Will my operation COMPLETE safely without interference?"
public class AtomicInteger11 {

    // Step 1: Create a thread-safe counter initialized to 0.
    private final AtomicInteger counter = new AtomicInteger(0);

    // Step 2: Atomically increment the counter by 1.
    public void increment() {
        counter.incrementAndGet();
    }

    // Step 3: Read the current counter value.
    public int getCounter() {
        return counter.get();
    }

    public static void main(String[] args) throws InterruptedException {

        // Step 4: Create one shared counter object.
        AtomicInteger11 vc = new AtomicInteger11();

        // Step 5: Create the first thread.
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                vc.increment();
            }
        });

        // Step 6: Create the second thread.
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                vc.increment();
            }
        });

        // Step 7: Start both threads.
        t1.start();
        t2.start();

        // Step 8: Wait until both threads finish.
        t1.join();
        t2.join();

        // Step 9: Print the final counter value.
        System.out.println("Final counter value: " + vc.getCounter());
    }
}