package com.practice.AdvanceMultithreading.CountdownLatchCyclicBarrierAndMuchMore3;

import java.util.concurrent.*;

/*

COUNTDOWNLATCH — QUICK REVISION NOTES
*

1. CountDownLatch is used to make one thread wait until
multiple tasks complete a specific countdown.
*

2. CountDownLatch(n) -> Initializes the counter to n.
*

3. countDown() -> Decreases the counter by 1.
*

4. await() -> Blocks the current thread until the counter
becomes 0.
*

5. Example:
CountDownLatch latch = new CountDownLatch(3);
Three tasks call countDown() -> 3 -> 2 -> 1 -> 0.
Main thread resumes after latch.await().
*

6. Use case: Wait for multiple services/tasks to finish
before continuing execution.
*

7. Use finally { latch.countDown(); } to ensure countdown
happens even if a task throws an exception.
*

8. CountDownLatch is one-time use; it cannot be reset.
*

9. await() can throw InterruptedException.
*

10. Interview difference:
CountDownLatch -> Wait for events/tasks to complete.
CyclicBarrier -> Threads wait for each other.
*

REMEMBER:
countDown() = Decrease counter
await() = Wait for counter to reach zero
*/

public class CountDownLatch1 {

    public static void main(String[] args) throws InterruptedException {

        // Number of dependent services to execute.
        int n = 3;

        // Create a thread pool with 3 worker threads.
        ExecutorService executorService =
                Executors.newFixedThreadPool(n);

        // The latch starts with a counter of 3.
        CountDownLatch latch = new CountDownLatch(n);

        try {
            // Submit all three services to the thread pool.
            Future<String> service1 =
                    executorService.submit(new DependentService(latch, 1));

            Future<String> service2 =
                    executorService.submit(new DependentService(latch, 2));

            Future<String> service3 =
                    executorService.submit(new DependentService(latch, 3));

            // Main thread waits until the latch counter becomes zero.
            System.out.println("Main thread is waiting...");
            latch.await();

            // Reached only after all three services count down.
            System.out.println("All services completed.");
            System.out.println("Main");

            // Optional: retrieve the results returned by the services.
            System.out.println(service1.get());
            System.out.println(service2.get());
            System.out.println(service3.get());

        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } finally {
            // Stop accepting new tasks and finish submitted tasks.
            executorService.shutdown();
        }
    }
}

class DependentService implements Callable<String> {

    private final CountDownLatch latch;
    private final int serviceId;

    public DependentService(CountDownLatch latch, int serviceId) {
        this.latch = latch;
        this.serviceId = serviceId;
    }

    @Override
    public String call() throws Exception {
        try {
            System.out.println(
                    Thread.currentThread().getName()
                            + " - Service " + serviceId + " started."
            );

            // Simulate work taking 2 seconds.
            Thread.sleep(2000);

            System.out.println("Service " + serviceId + " finished.");

            return "Service " + serviceId + " result: OK";

        } finally {
            // Decrement the latch even if the task throws an exception.
            latch.countDown();
        }
    }
}