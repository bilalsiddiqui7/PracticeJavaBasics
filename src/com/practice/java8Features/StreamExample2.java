package com.practice.java8Features;

import java.util.*;
import java.util.stream.*;

public class StreamExample2 {

    public static void main(String[] args) {

        // Source collection (Streams do NOT store data)
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        /* -------------------------------------------------
         * filter() - Intermediate operation
         * Used to filter data based on a condition
         * ------------------------------------------------- */

        List<Integer> evenNumbers = numbers.stream()   // Create a stream
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList()); // Terminal operation

        System.out.println("Even Numbers: " + evenNumbers);


        /* -------------------------------------------------
         * map() - Intermediate operation
         * Used to transform data
         * ------------------------------------------------- */

        List<Integer> squaredNumbers = numbers.stream()
                .map(n -> n * n)
                .collect(Collectors.toList());

        System.out.println("Squared Numbers: " + squaredNumbers);


        /* -------------------------------------------------
         * sorted() - Intermediate operation
         * Used to sort elements
         * ------------------------------------------------- */

        List<Integer> sortedDesc = numbers.stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        System.out.println("Sorted Descending: " + sortedDesc);


        /* -------------------------------------------------
         * limit() and skip() - Intermediate operations
         * limit() -> restricts number of elements
         * skip()  -> skips given number of elements
         * ------------------------------------------------- */

        List<Integer> limitedNumbers = numbers.stream()
                .skip(2)
                .limit(5)
                .collect(Collectors.toList());

        System.out.println("Skip 2, Limit 5: " + limitedNumbers);


        /* -------------------------------------------------
         * forEach() - Terminal operation
         * Used to iterate over elements
         * ------------------------------------------------- */

        System.out.println("Printing numbers using forEach:");
        numbers.stream().forEach(n -> System.out.print(n + " "));
        System.out.println();


        /* -------------------------------------------------
         * reduce() - Terminal operation TODO
         * Used to combine elements into a single result
         * ------------------------------------------------- */

//      BinaryOperator = operation on two same-type values → returns one of the same type.
        Optional<Integer> sum = numbers.stream()
//                .reduce(Integer::sum); //reduce repeatedly applies the operator, combining two elements at a time into one accumulated result.
                .reduce((a, b) -> a + b); //without method reference

        System.out.println("Sum of numbers: " + sum.get());


        /* -------------------------------------------------
         * count() - Terminal operation
         * Returns number of elements in the stream
         * ------------------------------------------------- */

        long count = numbers.stream()
                .filter(n -> n > 5)
                .count();

        System.out.println("Count of numbers > 5: " + count);


        /* -------------------------------------------------
         * findFirst() and findAny() - Terminal operations
         * ------------------------------------------------- */

        Optional<Integer> firstEven = numbers.stream()
                .filter(n -> n % 2 == 0)
                .findFirst();

        firstEven.ifPresent(n -> System.out.println("First even number: " + n));


        /* -------------------------------------------------
         * anyMatch(), allMatch(), noneMatch()
         * Used for conditional checks
         * ------------------------------------------------- */

        boolean anyEven = numbers.stream().anyMatch(n -> n % 2 == 0);
        boolean allPositive = numbers.stream().allMatch(n -> n > 0);
        boolean noneNegative = numbers.stream().noneMatch(n -> n < 0);

        System.out.println("Any even? " + anyEven);
        System.out.println("All positive? " + allPositive);
        System.out.println("None negative? " + noneNegative);


        /* -------------------------------------------------
         * Streams are NOT reusable
         * ------------------------------------------------- */

        Stream<Integer> stream = numbers.stream();
        stream.forEach(System.out::println);

//         stream.forEach(System.out::println); // ❌ IllegalStateException
    }
}
