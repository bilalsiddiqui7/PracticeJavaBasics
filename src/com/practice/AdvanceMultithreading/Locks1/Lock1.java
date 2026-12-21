package com.practice.AdvanceMultithreading.Locks1;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/*
 * ============================================================================
 *  synchronized  vs  Lock (explicit lock)  -- Simple Comparison
 * ============================================================================
 *
 *  synchronized keyword:
 *    - Locks the WHOLE method/block (coarse-grained, less flexible).
 *    - NO try-lock -> a thread waits FOREVER for the lock (deadlock risk).
 *    - Only ONE monitor per object with basic wait()/notify().
 *    - Lock is released automatically (you cannot control it manually).
 *
 *  Lock interface (ReentrantLock):
 *    - Finer-grained control: lock()/unlock() exactly where you need.
 *    - try-lock: attempt to get the lock, optionally with a TIMEOUT,
 *      so a thread never blocks forever  -> avoids deadlocks.
 *    - Supports MULTIPLE Condition variables (better thread coordination). [TODO(later) - Condition variables]
 *    - YOU must release it (always in a finally block!).
 * ============================================================================
 */

class BankAccount {

    private int balance = 100;

    // NOTE: ReentrantLock = an explicit lock we control manually.
    private final Lock lock = new ReentrantLock();

    /*
     * ------------------------------------------------------------------
     *  1) BASIC synchronized version (for comparison)
     * ------------------------------------------------------------------
     *  Problem: the ENTIRE method is locked. No timeout, no try-lock,
     *  so a waiting thread has no way to "give up" -> deadlock risk.
     */
    public synchronized void withdrawWithSynchronized(int amount) {
        System.out.println(Thread.currentThread().getName() + " (synchronized) trying to withdraw " + amount);
        if (balance >= amount) {
            balance -= amount;
            System.out.println(Thread.currentThread().getName() + " withdrew " + amount + ". Balance: " + balance);
        } else {
            System.out.println(Thread.currentThread().getName() + " insufficient balance");
        }
    }

    /*
     * ------------------------------------------------------------------
     *  2) Lock version WITH try-lock + timeout (the recommended way)
     * ------------------------------------------------------------------
     *  Advantage: tryLock(timeout) means a thread waits only for a
     *  limited time. If it can't get the lock, it gives up gracefully
     *  instead of blocking forever -> no deadlock.
     */
    public void withdraw(int amount) {
        System.out.println(Thread.currentThread().getName() + " attempting to withdraw " + amount);
        try {
            // try-lock: wait max 1 second, then give up (avoids blocking forever)
            if (lock.tryLock(1000, TimeUnit.MILLISECONDS)) {
                try {
                    if (balance >= amount) {
                        System.out.println(Thread.currentThread().getName() + " proceeding with withdrawal");
                        Thread.sleep(3000); // Simulate processing time
                        balance -= amount;
                        System.out.println(Thread.currentThread().getName() + " completed withdrawal. Remaining balance: " + balance);
                    } else {
                        System.out.println(Thread.currentThread().getName() + " insufficient balance");
                    }
                } finally {
                    // IMPORTANT: always unlock in finally so the lock is never "stuck".
                    lock.unlock();
                }
            } else {
                // Reached here because tryLock timed out -> no forever-blocking.
                System.out.println(Thread.currentThread().getName() + " could not acquire the lock, will try later");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Lock1 {
    public static void main(String[] args) {
        BankAccount sbi = new BankAccount();

        // Both threads try to withdraw at the same time.
        // Thread 1 grabs the lock; Thread 2 uses try-lock and gives up after 1s
        // (demonstrating the try-lock / no-forever-blocking advantage).
        Runnable task = () -> sbi.withdraw(50);

        Thread t1 = new Thread(task, "Thread 1");
        Thread t2 = new Thread(task, "Thread 2");
        t1.start();
        t2.start();
    }
}

/*
 * ============================================================================
 *  ReentrantLock -- Common Methods (Quick Notes)
 * ============================================================================
 *
 *  1) lock()
 *     - Waits (blocks) until the lock is free, then takes it.
 *     - Downside: can wait FOREVER if the lock is never released.
 *
 *  2) tryLock()
 *     - Tries once, does NOT wait.
 *     - Returns true  -> got the lock.
 *       Returns false -> lock busy, thread continues without blocking.
 *
 *  3) tryLock(long timeout, TimeUnit unit)
 *     - Waits only up to the given time, then gives up.
 *     - Returns true  -> got the lock within the time.
 *       Returns false -> timed out (do other work instead).
 *     - Best choice to AVOID deadlocks / forever-blocking.
 *
 *  4) unlock()
 *     - Releases the lock.
 *     - ALWAYS call it inside a finally block (release even on error).
 *
 *  5) lockInterruptibly()
 *     - Like lock(), but the waiting thread can be interrupted.
 *     - Useful when you want to cancel a thread that is stuck waiting.
 * ============================================================================
 */

/*
 * ============================================================================
 *  lockInterruptibly() -- Short Example
 * ============================================================================
 *  Idea: Thread 1 grabs the lock and holds it for a long time.
 *        Thread 2 waits for the lock using lockInterruptibly().
 *        We then interrupt Thread 2 -> it STOPS waiting immediately
 *        (with plain lock() it would have kept waiting).
 */
class InterruptibleExample {

    private final Lock lock = new ReentrantLock();

    public void accessResource() {
        System.out.println(Thread.currentThread().getName() + " trying to acquire the lock...");
        try {
            // Waits for the lock BUT can be woken up by an interrupt.
            lock.lockInterruptibly();
            try {
                System.out.println(Thread.currentThread().getName() + " got the lock, working...");
                Thread.sleep(5000); // pretend to do long work
            } finally {
                lock.unlock();
                System.out.println(Thread.currentThread().getName() + " released the lock");
            }
        } catch (InterruptedException e) {
            // We land here if the thread was interrupted WHILE waiting for the lock.
            System.out.println(Thread.currentThread().getName() + " was interrupted while waiting, giving up!");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        InterruptibleExample resource = new InterruptibleExample();

        Thread t1 = new Thread(resource::accessResource, "Thread 1");
        Thread t2 = new Thread(resource::accessResource, "Thread 2");

        t1.start();
        Thread.sleep(100);   // let Thread 1 grab the lock first
        t2.start();          // Thread 2 now waits for the lock

        Thread.sleep(1000);  // let Thread 2 wait a bit
        t2.interrupt();      // interrupt Thread 2 -> it stops waiting instantly
    }
}

