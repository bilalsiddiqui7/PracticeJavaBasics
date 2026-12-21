package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/*
 * ============================================================================
 *  STEP 4 -- invokeAll vs invokeAny (submit MANY tasks at once)
 * ============================================================================
 *
 *  Instead of submitting tasks one by one, give the pool a WHOLE LIST:
 *
 *    invokeAll(tasks) -> runs ALL tasks, BLOCKS until every one finishes,
 *                        returns a List<Future> (results in the same order).
 *                        Use when: you need ALL the results.
 *
 *    invokeAny(tasks) -> runs the tasks, returns the result of the FIRST one
 *                        that succeeds, then cancels the rest.
 *                        Use when: any single answer is enough (e.g. query
 *                        several mirrors, take whichever replies first).
 * ============================================================================
 */
public class Step4_InvokeAllVsInvokeAny {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            int n = i;
            tasks.add(() -> {
                Thread.sleep(n * 300L); // task n takes n*300ms
                return n * 10;
            });
        }

        // --- invokeAll: wait for ALL, collect every result ---
        System.out.println("--- invokeAll ---");
        List<Future<Integer>> results = pool.invokeAll(tasks);
        for (Future<Integer> f : results) {
            System.out.println("Result = " + f.get()); // 10, 20, 30 (in order)
        }

        // --- invokeAny: get only the FASTEST successful result ---
        System.out.println("--- invokeAny ---");
        Integer fastest = pool.invokeAny(tasks);
        System.out.println("First finished result = " + fastest); // 10 (task 1 is fastest)

        pool.shutdown();
    }
}
/*
 *  REVISION NOTES
 *  - invokeAll -> ALL results, ordered, blocks till all done.
 *  - invokeAny -> ONE result (first success), cancels the others.
 *  - Both are blocking convenience methods over submit().
 */
