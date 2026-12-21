package com.practice.java8Features;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ============================================================
 *  PARALLEL STREAMS - Step by Step (Interview Preparation)
 * ============================================================
 *
 * WHAT IS A PARALLEL STREAM?
 * - A normal (sequential) stream processes elements ONE BY ONE on a single thread.
 * - A parallel stream SPLITS the data into chunks and processes them on
 *   MULTIPLE threads at the same time, then COMBINES the results.
 *
 * Think of it like this:
 *   Sequential  -> 1 worker painting 100 walls one by one.
 *   Parallel    -> 10 workers painting 10 walls each at the same time.
 *
 * Behind the scenes it uses the "ForkJoinPool.commonPool"
 * (default threads = number of CPU cores available).
 */
public class ParallelStreamPractice7 {

    public static void main(String[] args) {

        // ------------------------------------------------------------
        // STEP 1: How to create a parallel stream (2 ways)
        // ------------------------------------------------------------
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8);

        // Way 1: call .parallelStream() on a collection
        numbers.parallelStream()
                .forEach(n -> System.out.println("Way1 thread: "
                        + Thread.currentThread().getName() + " -> " + n));

        System.out.println();

        // Way 2: create a normal stream then call .parallel()
        numbers.stream()
                .parallel()
                .forEach(n -> System.out.println("Way2 thread: "
                        + Thread.currentThread().getName() + " -> " + n));
        /*
         * NOTE: Notice the thread names are DIFFERENT (main, ForkJoinPool...).
         * Also the ORDER is random/mixed because many threads run together.
         */

        System.out.println("\n----------------------------------------\n");

        // ------------------------------------------------------------
        // STEP 2: forEach vs forEachOrdered
        // ------------------------------------------------------------
        System.out.println("forEach (order NOT guaranteed in parallel):");
        numbers.parallelStream().forEach(n -> System.out.print(n + " "));

        System.out.println("\n\nforEachOrdered (keeps original order, but slower):");
        numbers.parallelStream().forEachOrdered(n -> System.out.print(n + " "));
        /*
         * KEY POINT:
         * - forEach          -> fast, but order is NOT guaranteed in parallel.
         * - forEachOrdered   -> keeps insertion order, costs extra performance.
         */

        System.out.println("\n\n----------------------------------------\n");

        // ------------------------------------------------------------
        // STEP 3: A real use case -> sum of 1 to 1,000,000
        // ------------------------------------------------------------
        long start = System.currentTimeMillis();
        long sequentialSum = IntStream.rangeClosed(1, 1_000_000)
                .sum(); // sequential
        long end = System.currentTimeMillis();
        System.out.println("Sequential sum = " + sequentialSum
                + " | time = " + (end - start) + " ms");

        start = System.currentTimeMillis();
        long parallelSum = IntStream.rangeClosed(1, 1_000_000)
                .parallel()
                .sum(); // parallel
        end = System.currentTimeMillis();
        System.out.println("Parallel sum   = " + parallelSum
                + " | time = " + (end - start) + " ms");
        /*
         * NOTE: Parallel is only FASTER for LARGE data + heavy work.
         * For small data it can be SLOWER (thread creation overhead).
         */

        System.out.println("\n----------------------------------------\n");

        // ------------------------------------------------------------
        // STEP 4: reduce() - correct way to combine results in parallel
        // ------------------------------------------------------------
        // reduce(identity, accumulator) is SAFE for parallel streams.
        int total = numbers.parallelStream()
                .reduce(0, (a, b) -> a + b); // 0 is the starting value
        System.out.println("Sum using reduce = " + total);
        /*
         * WHY reduce is safe:
         * Each thread computes a partial sum, then partial sums are merged.
         * This works because addition is associative: (a+b)+c == a+(b+c).
         */

        System.out.println("\n----------------------------------------\n");

        // ------------------------------------------------------------
        // STEP 5: COMMON MISTAKE - using a shared variable (NOT thread-safe)
        // ------------------------------------------------------------
        // WRONG approach (shown for learning only):
        // int[] sum = {0};
        // numbers.parallelStream().forEach(n -> sum[0] += n); // RACE CONDITION!
        // Different threads update sum[0] at the same time -> wrong result.

        // RIGHT approach -> use reduce / sum / collect instead.
        int safeSum = numbers.parallelStream().mapToInt(Integer::intValue).sum();
        System.out.println("Safe sum (correct way) = " + safeSum);

        System.out.println("\n----------------------------------------\n");

        // ------------------------------------------------------------
        // STEP 6: collect() works fine in parallel
        // ------------------------------------------------------------
        List<Integer> evenSquares = numbers.parallelStream()
                .filter(n -> n % 2 == 0)      // keep even numbers
                .map(n -> n * n)              // square them
                .collect(Collectors.toList());
        System.out.println("Even squares = " + evenSquares);
        /*
         * Collectors.toList() internally handles merging results safely,
         * so you don't need to worry about thread-safety here.
         */
    }
}

/*
 * ============================================================
 *              QUICK REVISION NOTES (Parallel Stream)
 * ============================================================
 *
 * 1) CREATE:
 *    - collection.parallelStream()
 *    - stream().parallel()
 *
 * 2) HOW IT WORKS:
 *    - Splits data -> processes on multiple threads -> combines result.
 *    - Uses ForkJoinPool.commonPool (default threads = CPU cores).
 *
 * 3) WHEN TO USE:
 *    - Large data set.
 *    - Heavy/independent operations per element.
 *    - Order does NOT matter.
 *
 * 4) WHEN NOT TO USE:
 *    - Small data (overhead makes it slower).
 *    - Operations that depend on order.
 *    - Shared mutable state (causes wrong results).
 *    - I/O heavy tasks (threads just wait).
 *
 * 5) COMMON MISTAKES:
 *    - Using a shared variable inside forEach  -> race condition.
 *    - Expecting forEach to keep order         -> use forEachOrdered.
 *    - Assuming parallel is ALWAYS faster      -> not true for small data.
 *
 * 6) SAFE OPERATIONS:
 *    - reduce(), sum(), collect() -> designed to merge partial results.
 *
 * 7) INTERVIEW ONE-LINERS:
 *    - "Parallel stream = multi-threaded stream using ForkJoinPool."
 *    - "Use it for big, independent, order-free tasks."
 *    - "Reduction must be ASSOCIATIVE and STATELESS."
 * ============================================================
 */
