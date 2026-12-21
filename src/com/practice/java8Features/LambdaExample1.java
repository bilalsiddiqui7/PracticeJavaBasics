package com.practice.java8Features;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class LambdaExample1 {

    public static void main(String[] args) {

        // Sample collection
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6);

        /* -------------------------------------------------
         * Predicate<T>
         * Used for filtering data (returns boolean)
         * Functional method: boolean test(T t)
         * ------------------------------------------------- */

        Predicate<Integer> isEven = n -> n % 2 == 0;

        List<Integer> evenNumbers = numbers.stream()
                .filter(isEven) // lambda used here
                .collect(Collectors.toList());

        System.out.println("Even Numbers: " + evenNumbers);


        /* -------------------------------------------------
         * Function<T, R>
         * Used for transforming data
         * Functional method: R apply(T t)
         * ------------------------------------------------- */
//        Input → String
//        Output → String
        Function<Integer, Integer> square = n -> n * n;

        List<Integer> squaredNumbers = numbers.stream()
                .map(square) // lambda expression
                .collect(Collectors.toList());

        System.out.println("Squared Numbers: " + squaredNumbers);


        /* -------------------------------------------------
         * Consumer<T>
         * Used for performing an action (no return value)
         * Functional method: void accept(T t)
         * ------------------------------------------------- */

        Consumer<Integer> printNumber = n -> System.out.println("Number: " + n);

        numbers.forEach(printNumber);


        /* -------------------------------------------------
         * Supplier<T>
         * Supplies a value (no input, returns output)
         * Functional method: T get()
         * ------------------------------------------------- */

        Supplier<Double> randomValue = () -> Math.random();

        System.out.println("Random Value: " + randomValue.get());


        /* -------------------------------------------------
         * Comparator<T>
         * Used for sorting
         * Functional method: int compare(T o1, T o2)
         * ------------------------------------------------- */

        List<String> names = Arrays.asList("John", "Alice", "Bob");

        // Sort names using lambda
        names.sort((a, b) -> a.compareTo(b));

        System.out.println("Sorted Names: " + names);


        /* -------------------------------------------------
         * Custom Functional Interface
         * Must contain exactly one abstract method
         * ------------------------------------------------- */

        Calculator addition = (a, b) -> a + b;
        Calculator multiplication = (a, b) -> a * b;

        System.out.println("Addition: " + addition.calculate(10, 5));
        System.out.println("Multiplication: " + multiplication.calculate(10, 5));
    }
}

/* -------------------------------------------------
 * Custom Functional Interface
 * ------------------------------------------------- */
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}

