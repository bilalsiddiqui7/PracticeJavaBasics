package com.practice.AdvanceMultithreading.CountdownLatchCyclicBarrierAndMuchMore3;

import java.util.concurrent.CyclicBarrier;

//Below example is to understand that a Cyclic Barrier is reusable (Run the code, analyse the output)

/*Simple example: In parallel data processing, all workers finish processing one batch, synchronize at a barrier,
and then start the next batch together. That's where CyclicBarrier being reusable becomes useful.*/
public class CyclicBarrier3 {

    public static void main(String[] args) {

        int numberOfWorkers = 3;

        // Create ONE barrier for three workers.
        CyclicBarrier barrier = new CyclicBarrier(
                numberOfWorkers,
                () -> System.out.println("All workers reached the barrier!\n")
        );

        // Start three workers.
        for (int i = 1; i <= numberOfWorkers; i++) {
            final int workerId = i;

            new Thread(() -> {
                try {
                    // Each worker participates in two rounds.
                    for (int round = 1; round <= 2; round++) {

                        System.out.println(
                                "Worker " + workerId
                                        + " processing round " + round
                        );

                        // Wait for all workers to finish this round.
                        barrier.await();

                        System.out.println(
                                "Worker " + workerId
                                        + " passed round " + round
                        );
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}