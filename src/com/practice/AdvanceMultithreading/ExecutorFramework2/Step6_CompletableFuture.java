package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * ============================================================================
 *  STEP 6 -- CompletableFuture (Future on steroids)
 * ============================================================================
 *
 *  Problem with Future (Step 3):
 *     - get() BLOCKS the caller.
 *     - Cannot CHAIN "when done, do this next".
 *     - Cannot COMBINE two futures or handle errors nicely.
 *
 *  CompletableFuture<T> = a Future you can build a PIPELINE on.
 *  Think: "start work -> when it finishes, transform -> combine -> handle error"
 *  all WITHOUT blocking, then get the final result once at the end.
 *
 *  1) START a task
 *       runAsync(Runnable)      -> no result   (CompletableFuture<Void>)
 *       supplyAsync(Supplier)   -> has result  (CompletableFuture<T>)
 *       (no executor passed -> uses ForkJoinPool.commonPool())
 *
 *  2) REACT to the result  (callbacks)
 *       thenApply(fn)    -> TRANSFORM  T -> R        (like map)
 *       thenAccept(c)    -> CONSUME    T -> nothing  (e.g. print/save)
 *       thenRun(r)       -> just RUN   (ignores result)
 *
 *  3) CHAIN / COMBINE
 *       thenCompose(fn)  -> next task DEPENDS on previous result (like flatMap)
 *       thenCombine(f,fn)-> two INDEPENDENT tasks, merge both results
 *       allOf(...)       -> wait for ALL      (returns Void)
 *       anyOf(...)       -> first to finish   (returns Object)
 *
 *  4) HANDLE ERRORS
 *       exceptionally(fn)    -> only on failure, give a fallback value
 *       handle((res, ex))    -> always runs, can CHANGE the result
 *       whenComplete((r,ex)) -> always runs, only OBSERVES (logging)
 *
 *  5) GET THE RESULT
 *       get()  -> checked   ExecutionException, InterruptedException
 *       join() -> unchecked CompletionException (nicer in lambdas/streams)
 *
 *  REMEMBER:  Apply = Transform | Accept = Consume | Run = Just run
 *             Compose = dependent chain | Combine = merge independent
 * ============================================================================
 */
public class Step6_CompletableFuture {

    public static void main(String[] args) throws Exception {
        // Pass your own pool in real apps (control threads, avoid
        // starving the shared commonPool with blocking I/O).
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            startTasksDemo(pool);
            callbacksDemo(pool);
            composeVsCombineDemo(pool);
            allOfAnyOfDemo(pool);
            errorHandlingDemo(pool);
            getVsJoinDemo(pool);
        } finally {
            pool.shutdown();
        }
    }

    // 1) START: runAsync (no result) vs supplyAsync (result) -----------------
    private static void startTasksDemo(ExecutorService pool) {
        System.out.println("\n--- 1) runAsync vs supplyAsync ---");

        CompletableFuture<Void> run = CompletableFuture.runAsync(
                () -> System.out.println("runAsync on " + Thread.currentThread().getName()), pool);

        CompletableFuture<Integer> supply = CompletableFuture.supplyAsync(() -> 10 + 20, pool);

        run.join();                                                  // wait, no value
        System.out.println("supplyAsync result = " + supply.join()); // 30
    }

    // 2) CALLBACKS: thenApply / thenAccept / thenRun -------------------------
    private static void callbacksDemo(ExecutorService pool) {
        System.out.println("\n--- 2) thenApply / thenAccept / thenRun ---");

        CompletableFuture.supplyAsync(() -> "java", pool)
                .thenApply(String::toUpperCase)                       // TRANSFORM: "JAVA"
                .thenApply(s -> s + " rocks")                         // TRANSFORM: "JAVA rocks"
                .thenAccept(s -> System.out.println("Got: " + s))     // CONSUME
                .thenRun(() -> System.out.println("Pipeline done"))   // RUN
                .join();
    }

    // 3) thenCompose (dependent) vs thenCombine (independent) ---------------
    private static void composeVsCombineDemo(ExecutorService pool) {
        System.out.println("\n--- 3) thenCompose vs thenCombine ---");

        // COMPOSE: need userId FIRST, then fetch orders FOR that user.
        CompletableFuture<String> orders =
                getUserId(pool).thenCompose(id -> getOrders(id, pool));
        System.out.println(orders.join());
        // thenApply here would give CompletableFuture<CompletableFuture<String>> (nested!)

        // COMBINE: price and discount don't depend on each other -> run in parallel. (Explanation given at the end)
        CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> {
            sleep(500);
            return 1000;
        }, pool);
        CompletableFuture<Integer> discount = CompletableFuture.supplyAsync(() -> {
            sleep(500);
            return 200;
        }, pool);
        int finalPrice = price.thenCombine(discount, (p, d) -> p - d).join();
        System.out.println("Final price = " + finalPrice); // 800 in ~500ms, not 1000ms
    }

    private static CompletableFuture<Integer> getUserId(ExecutorService pool) {
        return CompletableFuture.supplyAsync(() -> 7, pool);
    }

    private static CompletableFuture<String> getOrders(int userId, ExecutorService pool) {
        return CompletableFuture.supplyAsync(() -> "Orders of user " + userId, pool);
    }

    // 4) allOf (wait for ALL) vs anyOf (FIRST one) ---------------------------
    private static void allOfAnyOfDemo(ExecutorService pool) {
        System.out.println("\n--- 4) allOf vs anyOf ---");

        CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> {
            sleep(300);
            return "A";
        }, pool);
        CompletableFuture<String> b = CompletableFuture.supplyAsync(() -> {
            sleep(600);
            return "B";
        }, pool);
        CompletableFuture<String> c = CompletableFuture.supplyAsync(() -> {
            sleep(900);
            return "C";
        }, pool);

        // allOf returns Void -> read each future yourself after it completes.
        CompletableFuture.allOf(a, b, c).join();
        System.out.println("allOf -> " + a.join() + b.join() + c.join()); // ABC

        CompletableFuture<String> fast = CompletableFuture.supplyAsync(() -> {
            sleep(100);
            return "fast";
        }, pool);
        CompletableFuture<String> slow = CompletableFuture.supplyAsync(() -> {
            sleep(800);
            return "slow";
        }, pool);

        // anyOf returns Object -> cast if needed. Others are NOT cancelled.
        Object first = CompletableFuture.anyOf(fast, slow).join();
        System.out.println("anyOf -> " + first); // fast
    }

    // 5) ERRORS: exceptionally / handle / whenComplete -----------------------
    private static void errorHandlingDemo(ExecutorService pool) {
        System.out.println("\n--- 5) exceptionally / handle / whenComplete ---");

        // exceptionally: runs ONLY on failure, returns a fallback.
        int r1 = CompletableFuture.supplyAsync(() -> 10 / zero(), pool)
                .exceptionally(ex -> {
                    System.out.println("exceptionally caught: " + ex.getCause());
                    return -1;
                })
                .join();
        System.out.println("exceptionally result = " + r1); // -1

        // handle: ALWAYS runs, gets (result, ex) -> can change the result.
        int r2 = CompletableFuture.supplyAsync(() -> 10 / zero(), pool)
                .handle((res, ex) -> ex != null ? 0 : res)
                .join();
        System.out.println("handle result = " + r2); // 0

        // whenComplete: ALWAYS runs, only OBSERVES (result/exception unchanged).
        int r3 = CompletableFuture.supplyAsync(() -> 5, pool)
                .whenComplete((res, ex) -> System.out.println("whenComplete saw: " + res + ", ex=" + ex))
                .join();
        System.out.println("whenComplete result = " + r3); // 5
    }

    // 6) get() vs join() -----------------------------------------------------
    private static void getVsJoinDemo(ExecutorService pool) throws InterruptedException {
        System.out.println("\n--- 6) get vs join ---");

        CompletableFuture<Integer> bad = CompletableFuture.supplyAsync(() -> 10 / zero(), pool);

        try {
            bad.get();                        // CHECKED -> must catch/declare
        } catch (ExecutionException e) {
            System.out.println("get()  threw ExecutionException, cause = " + e.getCause());
        }

        try {
            bad.join();                       // UNCHECKED -> no forced try/catch
        } catch (RuntimeException e) {        // CompletionException
            System.out.println("join() threw " + e.getClass().getSimpleName() + ", cause = " + e.getCause());
        }
    }

    // ---- helpers -----------------------------------------------------------
    private static int zero() {
        return 0;
    } // runtime value -> ArithmeticException

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
/*
 *  REVISION NOTES (interview quick-fire)
 *  - Future vs CompletableFuture: Future = blocking get(), no chaining.
 *    CompletableFuture = non-blocking callbacks, chaining, combining, errors,
 *    and can be completed manually via complete(value).
 *  - supplyAsync = result, runAsync = no result.
 *  - Default pool = ForkJoinPool.commonPool(). Pass your own Executor for
 *    blocking I/O (DB/HTTP) so you don't starve the common pool.
 *  - thenApply vs thenCompose = map vs flatMap.
 *      thenApply returning a future -> nested CompletableFuture<CompletableFuture<T>>.
 *  - thenCombine = 2 independent tasks run in PARALLEL, merge results.
 *  - allOf -> Void (read each future after). anyOf -> Object (cast needed).
 *  - exceptionally = fallback only on error. handle = always, can change result.
 *    whenComplete = always, observe only (logging).
 *  - An exception SKIPS the following thenApply/thenAccept stages until it
 *    reaches exceptionally/handle (like try/catch in a pipeline).
 *  - get() -> ExecutionException (checked). join() -> CompletionException (unchecked).
 *  - Real use: call several microservices in parallel, then combine results.
 */

/*price and discount are independent because neither one needs the other’s result to start.


        price task: computes 1000 after a delay.
                discount task: computes 200 after a delay.
                Both start separately with supplyAsync(...) on the same executor.
        No data is passed from one to the other.
                Only at the end, thenCombine(...) waits for both and does p - d.

                So it is like:
        two people solving two separate parts at the same time,
        then one person combines both answers.*/
