package com.practice.AdvanceMultithreading.Locks1;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/*
 * ============================================================================
 *  ReentrantLock -- Simple Explanation
 * ============================================================================
 *
 *  "Reentrant" = a thread can take the SAME lock again while it already
 *  holds it, without blocking itself (no self-deadlock).
 *
 *  How it works:
 *    - Every lock() call adds +1 to a hold count.
 *    - Every unlock() call removes -1.
 *    - The lock is released only when the count reaches 0.
 *
 *  Why use it (instead of the synchronized keyword)?
 *    - try-locking        -> attempt to get the lock without blocking.
 *    - timed locking      -> wait only a limited time for the lock.
 *    - multiple conditions-> advanced thread coordination.
 *
 *  Real-life idea: if you enter a room you already unlocked, you don't
 *  need to unlock the door again -- you just walk in.
 * ============================================================================
 */

public class ReentrantExample2 {

//    final means lock cannot point to a different Lock object later.
//    Example not allowed: lock = new ReentrantLock();
    private final Lock lock = new ReentrantLock();

    public void outerMethod() {
        lock.lock();               // hold count = 1
        try {
            System.out.println("Outer method");
            innerMethod();         // calls lock.lock() AGAIN -> allowed (reentrant)
        } finally {
            lock.unlock();         // hold count back to 1 -> then 0 (fully released)
        }
    }

    public void innerMethod() {
        lock.lock();               // hold count = 2 (same thread re-enters, no block)
        try {
            System.out.println("Inner method");
        } finally {
            lock.unlock();         // hold count = 1 (still held by outerMethod)
        }
    }

    public static void main(String[] args) {
        ReentrantExample2 example = new ReentrantExample2();
        example.outerMethod();
    }
}


