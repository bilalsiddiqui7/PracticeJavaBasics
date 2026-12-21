package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/*
 * ============================================================================
 *  STEP 2 -- The Executors.* Factory Methods (with code)
 * ============================================================================
 *
 *  Executors is a helper class with ready-made pools. Pick based on need:
 *
 *    newFixedThreadPool(n)        -> exactly n threads. Extra tasks QUEUE up.
 *                                    Use for: steady, known load.
 *    newSingleThreadExecutor()    -> 1 thread. Tasks run ONE BY ONE in order.
 *                                    Use for: sequential/ordered processing.
 *    newCachedThreadPool()        -> creates threads on demand, reuses idle
 *                                    ones (killed after 60s idle).
 *                                    Use for: many SHORT bursty tasks.
 *    newScheduledThreadPool(n)    -> run tasks LATER or REPEATEDLY.
 *                                    Use for: timers, periodic jobs.
 * ============================================================================
 */
public class Step2_FactoryMethods {

    public static void main(String[] args) throws InterruptedException {
        fixedPoolDemo();
        Thread.sleep(1000);
        singleThreadDemo();
        Thread.sleep(1000);
        cachedPoolDemo();
        Thread.sleep(1000);
        scheduledPoolDemo();
    }

    // 1) FIXED: only 2 threads handle 4 tasks -> last 2 wait in the queue.
    private static void fixedPoolDemo() {
        System.out.println("\n--- newFixedThreadPool(2) ---");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 1; i <= 4; i++) {
            int task = i;
            pool.submit(() -> System.out.println("Task " + task + " on " + Thread.currentThread().getName()));
        }
        pool.shutdown();
    }

    // 2) SINGLE: one worker -> tasks always run in submission order.
    private static void singleThreadDemo() {
        System.out.println("\n--- newSingleThreadExecutor ---");
        ExecutorService pool = Executors.newSingleThreadExecutor();
        for (int i = 1; i <= 3; i++) {
            int task = i;
            pool.submit(() -> System.out.println("Ordered task " + task + " on " + Thread.currentThread().getName()));
        }
        pool.shutdown();
    }

    // 3) CACHED: makes as many threads as needed for bursty work.
    private static void cachedPoolDemo() {
        System.out.println("\n--- newCachedThreadPool ---");
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 5; i++) {
            int task = i;
            pool.submit(() -> System.out.println("Burst task " + task + " on " + Thread.currentThread().getName()));
        }
        pool.shutdown();
    }

    // 4) SCHEDULED: run once after a delay, and repeat at a fixed rate.
    private static void scheduledPoolDemo() throws InterruptedException {
        System.out.println("\n--- newScheduledThreadPool(1) ---");
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        // run ONCE after a 1-second delay
        scheduler.schedule(() -> System.out.println("Ran after 1s delay"), 1, TimeUnit.SECONDS);

        // run REPEATEDLY every 1 second (start-to-start gap)
        scheduler.scheduleAtFixedRate(() -> System.out.println("Repeating every 1s"), 0, 1, TimeUnit.SECONDS);

        Thread.sleep(3500);      // let it tick a few times
        scheduler.shutdown();    // stop the scheduler
    }
}
/*
 *  REVISION NOTES
 *  - Fixed   = bounded threads, unbounded queue (steady load).
 *  - Single  = strict order, one at a time.
 *  - Cached  = elastic threads (short bursty tasks).
 *  - Scheduled = delayed / periodic tasks.
 *  - scheduleAtFixedRate  = fixed gap between STARTS (can overlap if slow).
 *  - scheduleWithFixedDelay = gap between END and next START (no overlap).
 */
