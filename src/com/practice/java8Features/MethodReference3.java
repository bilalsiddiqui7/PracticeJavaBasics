package com.practice.java8Features;

import java.util.Arrays;
import java.util.List;

import java.util.stream.Collectors;

/* Method References allow us to refer to a method without invoking it.
 * They make code cleaner and more readable and are often used
 * as a replacement for simple lambda expressions.
 */

/*Method Reference Types:
1.Static method → ClassName::method
2.Instance method (object) → object::method
3.Instance method (arbitrary object) → ClassName::method
4.Constructor reference → ClassName::new

When to use:
When a lambda expression only calls an existing method, method references make the code cleaner.*/
public class MethodReference3 {

    /* ---------------- STATIC METHOD ---------------- */

    // Static method to print a string
    public static void print(String s) {
        System.out.println(s);
    }

    /* ---------------- INSTANCE METHOD ---------------- */

    // Instance method to print a string
    public void printInstance(String s) {
        System.out.println(s);
    }

    /* ---------------- MAIN METHOD ---------------- */

    public static void main(String[] args) {

        // List of students
        List<String> students = Arrays.asList("Ashu", "Hitesh", "Harsh");

        /* ------------------------------------------------
         * 1. Lambda Expression (Traditional way)
         * ------------------------------------------------ */
        students.forEach(s -> System.out.println(s));

        System.out.println("----");

        /* ------------------------------------------------
         * 2. Method Reference to a STATIC method
         * Syntax: ClassName::methodName
         * ------------------------------------------------ */
        students.forEach(MethodReference3::print);

        System.out.println("----");

        /* ------------------------------------------------
         * 3. Method Reference to an INSTANCE method
         * Syntax: object::methodName
         * ------------------------------------------------ */
        MethodReference3 reference = new MethodReference3();
        students.forEach(reference::printInstance);

        System.out.println("----");

        /* ------------------------------------------------
         * 4. Method Reference to an instance method
         *    of an arbitrary object of a class
         * Syntax: ClassName::methodName
         * Common interview example: String::toUpperCase
         * (arbitrary object - Explanation give below after the code)
         * ------------------------------------------------ */
        List<String> upperCaseStudents =
                students.stream()
                        .map(String::toUpperCase)
                        .collect(Collectors.toList());

        upperCaseStudents.forEach(System.out::println);

       /*
       In String::toUpperCase we say each stream element becomes the object.
       But in System.out::println we are also passing each element.
       So why are they classified differently?

       Memorizing tip,
       If the stream element becomes before the dot (.) → arbitrary object
       If the stream element goes inside the parentheses → specific object

       Even though values are passed in both cases, in String::toUpperCase the stream element is the object invoking the method,
       while in System.out::println it is merely a parameter passed to a method of a fixed object.
       Arbitrary Object -> s.toUpperCase()
                            ^
                            stream element
       Specific Object ->System.out.println(s)
                                            ^
                                            stream element*/
    }
}

/*
There are two different method reference forms that look similar but mean different things.

1️⃣ Instance method of a specific object
        String str = "Ashu";
        Supplier<String> s = str::toUpperCase;   // ✅ VALID


✔ This uses one fixed object (str)
✔ Method will always be called on "Ashu"

        Equivalent lambda:

        () -> str.toUpperCase()

2️⃣ Instance method of an arbitrary object of a class
Function<String, String> f = String::toUpperCase; // ✅ VALID


✔ No object is created by you
✔ Java will supply the object later

        Equivalent lambda:

        s -> s.toUpperCase()

        So what does arbitrary object REALLY mean (correct definition)?

        The object is not known at the time of writing the method reference.
        It will be supplied later as a method argument.

        🔑It means the instance method is called on each element of the collection,
        and Java automatically supplies the object instead of us creating it.
*/
