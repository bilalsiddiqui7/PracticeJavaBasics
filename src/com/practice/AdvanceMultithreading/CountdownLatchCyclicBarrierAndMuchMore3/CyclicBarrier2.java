package com.practice.AdvanceMultithreading.CountdownLatchCyclicBarrierAndMuchMore3;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/*

CYCLICBARRIER — QUICK REVISION
*

1. Synchronizes multiple threads at a common checkpoint.
*

2. new CyclicBarrier(4) -> Waits for 4 participating threads.
*

3. barrier.await() -> Thread waits until all parties arrive.
*

4. Optional barrier action runs when the last party arrives,
before waiting threads are released.
*

5. CyclicBarrier is reusable for multiple phases.
*

6. Use case: Start multiple subsystems or synchronize
parallel workers between processing phases.
*

7. Exceptions: InterruptedException, BrokenBarrierException.
*

8. If a party never arrives, other threads may wait forever.
*

9. CountDownLatch vs CyclicBarrier:
CountDownLatch -> Wait for events; one-time use.
CyclicBarrier -> Threads wait for each other; reusable.
*

REMEMBER:
await() = Wait for all parties to arrive.
Last arrival = Runs barrier action, then releases waiters.
*/

public class CyclicBarrier2 {

    public static void main(String[] args) {

        // Four threads must reach the barrier.
        int numberOfSubsystems = 4;

        // This action runs when the last thread reaches the barrier.
        CyclicBarrier barrier = new CyclicBarrier(numberOfSubsystems, () -> System.out.println("All subsystems are up" +
                " and running. System startup complete."));

        // Create four independent subsystem threads.
        Thread webServerThread = new Thread(new Subsystem("Web Server", 2000, barrier));

        Thread databaseThread = new Thread(new Subsystem("Database", 4000, barrier));

        Thread cacheThread = new Thread(new Subsystem("Cache", 3000, barrier));

        Thread messagingServiceThread = new Thread(new Subsystem("Messaging Service", 3500, barrier));

        // Start the threads. They execute concurrently.
        webServerThread.start();
        databaseThread.start();
        cacheThread.start();
        messagingServiceThread.start();
    }
}

class Subsystem implements Runnable {

    private final String name;
    private final int initializationTime;
    private final CyclicBarrier barrier;

    public Subsystem(String name, int initializationTime, CyclicBarrier barrier) {
        this.name = name;
        this.initializationTime = initializationTime;
        this.barrier = barrier;
    }

    @Override
    public void run() {
        try {
            System.out.println(name + " initialization started.");

            // Simulate the time needed to initialize the subsystem.
            Thread.sleep(initializationTime);

            System.out.println(name + " initialization complete.");

            // Wait until all four subsystems reach this point.
            barrier.await();

            System.out.println(name + " proceeding after barrier.");

        } catch (InterruptedException e) {
            // Restore the interrupted status and stop this task.
            Thread.currentThread().interrupt();
            System.out.println(name + " was interrupted.");

        } catch (BrokenBarrierException e) {
            System.out.println(name + " could not pass the broken barrier.");
        }
    }
}

