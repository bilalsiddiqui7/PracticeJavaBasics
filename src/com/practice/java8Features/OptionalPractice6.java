package com.practice.java8Features;

import java.util.NoSuchElementException;
import java.util.Optional;

/*Avoid get() unless preceded by isPresent()
Prefer:
ifPresent()
map()
orElse() / orElseGet()

Optional is not meant for fields, mostly for:
Return types
Stream operations

Optional helps avoid NullPointerException, not replace all nulls*/

public class OptionalPractice6 {

    /**
     * Simulates a method that may or may not return a value.
     */
    public static Optional<String> getString() {
        String str = "Random Text";
//         String str = null;

        /*
         * Use Optional.of() ONLY when you are 100% sure value is not null
         * Use Optional.ofNullable() when value may be null
         */
        return Optional.ofNullable(str);

        // return Optional.empty(); // another way to represent no value
    }

    public static void main(String[] args) {

        Optional<String> optionalString = getString();

        /*
         * ❌ BAD PRACTICE:
         * Calling get() directly can throw NoSuchElementException
         */
        // String value = optionalString.get();

        /*
         * ✅ 1. isPresent() + get() (older style, not preferred)
         */
        if (optionalString.isPresent()) {
            String value = optionalString.get();
            System.out.println("Value using isPresent(): " + value);
        }

        /*
         * ✅ 2. ifPresent() – accepts a Consumer
         */
        optionalString.ifPresent(value2 ->
                System.out.println("Value using ifPresent(): " + value2)
        );

        /*
         * ✅ 3. Method reference (cleaner)
         */
        optionalString.ifPresent(System.out::println);

        /*
         * ✅ 4. orElse() – returns default value if Optional is empty
         * Note: orElse() ALWAYS evaluates the argument
         */
        String result1 = optionalString.orElse("NA");
        System.out.println("Using orElse(): " + result1);

        /*
         * ✅ 5. orElseGet() – accepts Supplier
         * Use when default value creation is expensive (means if our logic is too big)
         */
        String result2 = optionalString.orElseGet(() -> "Default Value");
        System.out.println("Using orElseGet(): " + result2);

        /*
         * ✅ 6. orElseThrow() – throw custom exception if value not present
         */
        String result3 = optionalString.orElseThrow(
                () -> new NoSuchElementException("Value not present")
        );
        System.out.println("Using orElseThrow(): " + result3);

        /*
         * ✅ 7. map() – transform value if present
         */
        Optional<String> upperCaseValue =
                optionalString.map(String::toUpperCase);

        upperCaseValue.ifPresent(val ->
                System.out.println("Using map(): " + val)
        );

        /*
         * ✅ 8. filter() – conditionally keep value
         */
        optionalString
                .filter(val -> val.startsWith("Random"))
                .ifPresent(val ->
                        System.out.println("Using filter(): " + val)
                );

        /*
         * ✅ 9. map() + orElse() – VERY COMMON interview example
         */
        String length =
                optionalString
                        .map(String::length)
                        .map(String::valueOf)
                        .orElse("0");

        System.out.println("Length of string: " + length);
    }
}
//of and ofNullable, Difference
/*of() = a strict guard → It acts as a fail-fast check. If a null sneaks in where it shouldn't, it crashes right away so you catch the bug early.
ofNullable() = a safe wrapper → It's the bridge between old null-returning code and the Optional world. Example:
        return Optional.ofNullable(map.get(key)); // map.get() may return null → handled safely
Together they let you decide your intent at creation time:
        "This must never be null" → of()
"This may legitimately be null" → ofNullable()*/



/*The Problem WITHOUT Optional 💥
String str = getString();     // returns null (but you don't know it!)
str.length();                 // 💥 NullPointerException — hidden surprise crash
You forget to null-check because the return type String gives no hint that it could be null.

How Optional Fixes This ✅
        1. It makes "maybe empty" VISIBLE in the type
Optional<String> str = getString();   // The type SCREAMS: "I might be empty!"
You literally cannot call .length() directly — the compiler forces you to unwrap it first. No more forgotten checks.
        2. It gives SAFE ways to unwrap (no NPE possible) In your file, these are exactly the safe tools:
        optionalString.ifPresent(v -> ...);      // runs only if value exists  → no NPE
        optionalString.orElse("NA");             // default if empty           → no NPE
        optionalString.orElseGet(() -> "...");   // lazy default if empty      → no NPE
        optionalString.map(String::length)...    // skips work if empty        → no NPE*/

