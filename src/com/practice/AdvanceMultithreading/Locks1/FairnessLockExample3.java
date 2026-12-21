package com.practice.AdvanceMultithreading.Locks1;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/*
 * ============================================================================
 *  Fairness in Locks -- Simple Explanation
 * ============================================================================
 *
 *  "Fairness" = the ORDER in which waiting threads get the lock.
 *
 *  FAIR lock  -> new ReentrantLock(true)
 *    - First-come, first-served (like a queue at a ticket counter).
 *    - The longest-waiting thread gets the lock next.
 *    - No thread starves (everyone eventually gets a turn).
 *    - Slightly SLOWER (extra work to maintain the order).
 *
 *  NON-FAIR lock -> new ReentrantLock()  or  new ReentrantLock(false)  [default]
 *    - Threads can "cut in line" (whoever grabs it first wins).
 *    - FASTER (higher throughput).
 *    - Risk: an unlucky thread may wait a very long time (starvation).
 *
 *  Real-life idea:
 *    Fair     = a proper queue -> slower but everyone is served in order.
 *    Non-fair = a crowd rushing a door -> faster but someone may be left out.
 * ============================================================================
 */
public class FairnessLockExample3 {

    // true = FAIR lock -> threads acquire the lock in request order.
    // Try changing to new ReentrantLock(false) to see order become random.
    private final Lock lock = new ReentrantLock(true);

    public static void main(String[] args) {
        FairnessLockExample3 example = new FairnessLockExample3();

        // Same task run by 3 threads, all competing for the same lock.
        Runnable task = () -> example.accessResource();

        Thread thread1 = new Thread(task, "Thread 1");
        Thread thread2 = new Thread(task, "Thread 2");
        Thread thread3 = new Thread(task, "Thread 3");

        // With a FAIR lock, output order is predictable: Thread 1, 2, 3.
        thread1.start();
        thread2.start();
        thread3.start();
    }

    public void accessResource() {
        lock.lock(); // wait in line for the lock (fair = ordered wait)
        try {
            System.out.println(Thread.currentThread().getName() + " acquired the lock.");
            Thread.sleep(1000); // simulate some work while holding the lock
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.println(Thread.currentThread().getName() + " released the lock.");
            lock.unlock(); // always release so the next waiting thread can enter
        }
    }
}