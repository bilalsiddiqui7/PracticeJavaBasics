package com.practice.AdvanceMultithreading.ExecutorFramework2;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
 * ============================================================================
 *  STEP 5 -- Shutting Down the Pool Properly (interview favourite)
 * ============================================================================
 *
 *  A pool's threads are NON-DAEMON by default. If you never shut it down,
 *  the JVM may keep running forever. Always shut down!
 *
 *    shutdown()       -> polite: stop taking NEW tasks, finish current ones.
 *    shutdownNow()    -> forceful: interrupt running tasks, return the
 *                        tasks that were still waiting (never started).
 *    awaitTermination -> block up to a timeout for tasks to finish.
 *
 *  Production pattern: shutdown() -> awaitTermination() -> shutdownNow().
 * ============================================================================
 */
public class Step5_Shutdown {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        for (int i = 1; i <= 4; i++) {
            int task = i;
            pool.submit(() -> {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Finished task " + task);
            });
        }

        // GRACEFUL SHUTDOWN PATTERN (copy this in real projects)
        pool.shutdown(); // stop accepting new tasks
        try {
            // wait up to 5s for existing tasks to finish
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow(); // still running? force interrupt them
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt(); // restore the flag
        }

        System.out.println("Pool fully shut down: " + pool.isTerminated());
    }
}
/*
 *  REVISION NOTES
 *  - shutdown()    = graceful (finish queued + running tasks).
 *  - shutdownNow() = interrupt now, return the un-started tasks.
 *  - isShutdown()  = shutdown was called. isTerminated() = all tasks done.
 *  - Modern Java (19+): ExecutorService is AutoCloseable ->
 *        try (var pool = Executors.newFixedThreadPool(2)) { ... }
 *    auto-calls shutdown()+awaitTermination() when the block ends.
 */
