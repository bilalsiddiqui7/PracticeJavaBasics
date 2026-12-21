package com.practice.AdvanceMultithreading.Locks1;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/*
 * ============================================================================
 *  Read-Write Lock -- Simple Explanation
 * ============================================================================
 *
 *  Idea: separate the lock into TWO parts -> a READ lock and a WRITE lock.
 *
 *    READ lock  (shared)    -> MANY threads can read AT THE SAME TIME.
 *                              (reading doesn't change data, so it's safe)
 *
 *    WRITE lock (exclusive) -> only ONE thread can write, and while it
 *                              writes, NO reader and NO other writer is
 *                              allowed (prevents data inconsistency).
 *
 *  Rules in one line:
 *    - Read + Read  = allowed together  (fast, parallel)
 *    - Read + Write = NOT allowed
 *    - Write + Write= NOT allowed
 *
 *  Best for: LOTS of reads, FEW writes -> much faster than a normal lock
 *  that would block every reader even when no one is writing.
 *
 *  Real-life idea: many people can READ the same notice board together,
 *  but when someone needs to UPDATE it, everyone else must wait.
 * ============================================================================
 */
public class ReadWriteCounter4 {
    private int count = 0;

    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Lock readLock = lock.readLock();   // shared lock for readers
    private final Lock writeLock = lock.writeLock(); // exclusive lock for writers

    // WRITE operation -> needs exclusive access (only one thread at a time).
    public void increment() {
        writeLock.lock(); // blocks all readers AND other writers
        try {
            count++;
            Thread.sleep(2000); // simulate slow write work
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            writeLock.unlock();
        }
    }

    // READ operation -> many readers can run this together at the same time.
    public int getCount() {
        readLock.lock(); // other readers are still allowed in parallel
        try {
            return count;
        } finally {
            readLock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ReadWriteCounter4 counter = new ReadWriteCounter4();

        // Reader task: just reads the value 10 times (runs in parallel with other readers).
        Runnable readTask = () -> {
            for (int i = 0; i < 10; i++) {
                System.out.println(Thread.currentThread().getName() + " read: " + counter.getCount());
            }
        };

        // Writer task: changes the value 10 times (needs exclusive access each time).
        Runnable writeTask = () -> {
            for (int i = 0; i < 10; i++) {
                counter.increment();
                System.out.println(Thread.currentThread().getName() + " incremented");
            }
        };

        Thread writerThread = new Thread(writeTask, "Writer");
        Thread readerThread1 = new Thread(readTask, "Reader 1");
        Thread readerThread2 = new Thread(readTask, "Reader 2");

        writerThread.start();
        readerThread1.start();
        readerThread2.start();

        // join() = wait for all threads to finish before printing the final result.
        writerThread.join();
        readerThread1.join();
        readerThread2.join();

        System.out.println("Final count: " + counter.getCount());
    }
}
