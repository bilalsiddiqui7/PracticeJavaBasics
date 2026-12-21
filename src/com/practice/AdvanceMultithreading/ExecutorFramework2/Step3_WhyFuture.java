package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/*
 * ============================================================================
 *  STEP 3 -- WHY DO WE NEED Future?
 * ============================================================================
 *
 *  Problem: when we submit a task to the pool, it runs on ANOTHER thread.
 *           Our main thread does NOT automatically get the result back.
 *
 *  Future<T> = a "claim ticket" the pool hands us immediately. Later we use
 *  it to:
 *     1) GET the result        -> future.get()  (waits until ready)
 *     2) CHECK if done         -> future.isDone()
 *     3) CANCEL the task       -> future.cancel(true)
 *     4) HANDLE task errors    -> get() rethrows them as ExecutionException
 *     5) GET with a TIMEOUT    -> future.get(2, SECONDS)  (don't wait forever)
 *
 *  Without Future we could run tasks but never safely retrieve their output
 *  or know when/if they finished.
 * ============================================================================
 */
public class Step3_WhyFuture {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        // 1) GET A RESULT BACK -------------------------------------------------
        Future<Integer> future = pool.submit(() -> {
            Thread.sleep(1000);   // heavy work on another thread
            return 42;
        });
        System.out.println("Task submitted, main thread is free to do other work...");
        System.out.println("Result = " + future.get()); // blocks ~1s, then prints 42

        // 2) CHECK STATUS ------------------------------------------------------
        Future<String> f2 = pool.submit(() -> {
            Thread.sleep(500);
            return "done";
        });
        System.out.println("Is done immediately? " + f2.isDone()); // likely false
        f2.get();                                                   // wait for it
        System.out.println("Is done now? " + f2.isDone());          // true

        // 3) CANCEL A TASK -----------------------------------------------------
        Future<?> f3 = pool.submit(() -> {
            Thread.sleep(5000);   // long task we decide to cancel
            return null;
        });
        f3.cancel(true);          // interrupt and cancel
        System.out.println("Cancelled? " + f3.isCancelled());

        // 4) HANDLE TASK ERRORS ------------------------------------------------
        int zero = 0; // runtime value so the error happens while running
        Future<Integer> f4 = pool.submit(() -> 10 / zero); // throws inside the task
        try {
            f4.get();             // the error surfaces HERE, wrapped
        } catch (ExecutionException e) {
            System.out.println("Task failed with: " + e.getCause()); // ArithmeticException
        }

        // 5) GET WITH TIMEOUT (avoid waiting forever) --------------------------
        Future<String> f5 = pool.submit(() -> {
            Thread.sleep(3000);
            return "late result";
        });
        try {
            f5.get(1, TimeUnit.SECONDS);   // only wait 1s
        } catch (TimeoutException e) {
            System.out.println("Gave up waiting after 1s");
            f5.cancel(true);
        }

        pool.shutdown();
    }
}
/*
 *  REVISION NOTES
 *  - Future = handle to an async result produced on another thread.
 *  - get()  : BLOCKS until ready; rethrows task errors as ExecutionException.
 *  - get(timeout) : avoid blocking forever -> TimeoutException.
 *  - isDone()/isCancelled()/cancel(true) : track & control the task.
 *  - Limitation: get() blocks and you cannot chain tasks -> CompletableFuture.
 */
