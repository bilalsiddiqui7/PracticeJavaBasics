package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/*
 * ============================================================================
 *  STEP 1 -- Runnable vs Callable  AND  execute() vs submit()
 * ============================================================================
 *
 *  TASK = a piece of work we give to the pool. Two ways to write a task:
 *
 *    Runnable -> run()  : returns NOTHING, cannot throw checked exceptions.
 *    Callable -> call() : RETURNS a value, CAN throw checked exceptions.
 *
 *  Two ways to hand a task to the pool:
 *    execute(Runnable) : "fire and forget". Returns void. No result/tracking.
 *    submit(task)      : returns a Future -> track completion + get result.
 * ============================================================================
 */
public class Step1_RunnableVsCallable {

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        // --- Runnable: just does work, gives nothing back ---
        Runnable printTask = () -> System.out.println("Runnable ran on " + Thread.currentThread().getName());

        // execute(): fire and forget (no Future, no result)
        pool.execute(printTask);

        // submit() with a Runnable: Future<?> result is always null (no value)
        Future<?> f1 = pool.submit(printTask);
        System.out.println("Runnable submit result = " + f1.get()); // null

        // --- Callable: does work AND returns a value ---
        Callable<Integer> sumTask = () -> 10 + 20;

        // submit() with a Callable: Future carries the returned value
        Future<Integer> f2 = pool.submit(sumTask);
        System.out.println("Callable submit result = " + f2.get()); // 30

        pool.shutdown();
    }
}
/*
 *  REVISION NOTES
 *  - Use Runnable when you don't need a result (logging, cleanup).
 *  - Use Callable when you need a result or may throw a checked exception.
 *  - execute() = no result. submit() = Future (result + error + cancel).
 */
