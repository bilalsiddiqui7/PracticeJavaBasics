package com.practice.AdvanceMultithreading.CountdownLatchCyclicBarrierAndMuchMore3;

import java.util.concurrent.Semaphore;

/*

SEMAPHORE — QUICK REVISION NOTES
*

1. Controls how many threads access a resource concurrently.
*

2. new Semaphore(3) -> Creates 3 available permits.
*

3. acquire() -> Takes a permit; waits if none are available.
*

4. release() -> Returns a permit; may unblock a waiting thread.
*

5. Use try-finally to release a successfully acquired permit.
*

6. Binary semaphore: 1 permit; restricts access to one thread.
Counting semaphore: Multiple permits; limits concurrent access.
*

7. Fair semaphore:
new Semaphore(3, true) -> Generally serves waiting acquirers FIFO.
*

8. Semaphore is reusable; permits can be acquired and released
repeatedly.
*

9. Common use cases: Database connection pools, API limits,
and limiting access to shared resources.
*

10. Unlike locks, Semaphore does not enforce permit ownership.
*

REMEMBER:
acquire() = Take a permit.
release() = Return a permit.
*

CountDownLatch -> Wait for events.
CyclicBarrier -> Threads meet at a checkpoint.
Semaphore -> Control concurrent access.
*/
public class Semaphore4 {

    public static void main(String[] args) {

        // Only 1 thread can access the resource at a time.
        Semaphore semaphore = new Semaphore(1);

        // Create 5 users (threads).
        for (int i = 1; i <= 5; i++) {
            final int userId = i;

            new Thread(() -> {
                try {
                    System.out.println("User " + userId + " is waiting.");

                    // Acquire a permit before accessing the resource.
                    semaphore.acquire();

                    try {
                        System.out.println(
                                "User " + userId + " is using the resource."
                        );

                        // Simulate resource usage.
                        Thread.sleep(2000);

                        System.out.println(
                                "User " + userId + " finished using the resource."
                        );

                    } finally {
                        // Always release the permit after acquiring it.
                        semaphore.release();
                    }

                } catch (InterruptedException e) {
                    // Restore the interrupt status if interrupted.
                    Thread.currentThread().interrupt();
                    System.out.println("User " + userId + " was interrupted.");
                }
            }).start();
        }
    }
}