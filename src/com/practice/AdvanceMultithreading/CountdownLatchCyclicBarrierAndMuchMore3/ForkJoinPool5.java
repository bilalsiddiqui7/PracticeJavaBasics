package com.practice.AdvanceMultithreading.CountdownLatchCyclicBarrierAndMuchMore3;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

//TODO - Studied this topic on a very high level just to have familarity of the concept (will dry run it later)
/*

FORKJOINPOOL — QUICK REVISION NOTES
*

1. Executes tasks by dividing large problems into smaller tasks.
*

2. Fork -> Schedule a subtask for execution.
Join -> Wait for a subtask's result.
*

3. RecursiveTask<V> -> Recursive computation that returns a result.
RecursiveAction -> Recursive computation with no result.
*

4. compute() -> Defines the task's logic.
*

5. Base case / threshold -> Stops splitting and solves the
problem directly when the task is small enough.
*

6. fork() -> Schedules a subtask.
join() -> Retrieves its result, waiting if necessary.
invoke() -> Executes a root task and returns its result.
*

7. Work stealing -> Idle workers can steal tasks from busy workers.
*

8. Common pool -> Shared pool used by many parallel operations
and default async CompletableFuture methods.
*

9. Use cases: Large array processing, recursive algorithms,
divide-and-conquer, CPU-intensive parallel work.
*

10. Avoid tiny tasks and unmanaged blocking operations.
Parallel execution is not always faster.
*

REMEMBER:
Fork = Divide/schedule work.
Join = Collect results.
Pool = Manage worker threads.
*/
public class ForkJoinPool5 {

    public static void main(String[] args) {

        // Create an array containing numbers from 1 to 10.
        int[] numbers = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

        // Create a pool with 4 worker threads.
        ForkJoinPool pool = new ForkJoinPool(4);

        // Create a task to calculate the sum.
        SumTask task = new SumTask(numbers, 0, numbers.length);

        // Execute the task and retrieve the final result.
        int result = pool.invoke(task);

        System.out.println("Total sum: " + result);

        // Shut down the pool when it is no longer needed.
        pool.shutdown();
    }
}

class SumTask extends RecursiveTask<Integer> {

    private static final int THRESHOLD = 2;

    private final int[] numbers;
    private final int start;
    private final int end;

    public SumTask(int[] numbers, int start, int end) {
        this.numbers = numbers;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Integer compute() {

        // Base case: if the range is small, calculate directly.
        if (end - start <= THRESHOLD) {
            int sum = 0;

            for (int i = start; i < end; i++) {
                sum += numbers[i];
            }

            return sum;
        }

        // Split the current range into two smaller ranges.
        int middle = (start + end) / 2;

        SumTask leftTask = new SumTask(numbers, start, middle);
        SumTask rightTask = new SumTask(numbers, middle, end);

        // Fork one task so the pool can schedule it.
        leftTask.fork();

        // Compute the other task in the current worker.
        int rightResult = rightTask.compute();

        // Wait for the forked task and retrieve its result.
        int leftResult = leftTask.join();

        // Combine the partial results.
        return leftResult + rightResult;
    }
}