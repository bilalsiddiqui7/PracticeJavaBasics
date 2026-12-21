package com.practice.java8Features;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class Mobile {
    private String name;
    private int price;

    public Mobile(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Mobile [name=" + name + ", price=" + price + "]";
    }
}

class Employee {
    private final String name;
    private final int salary;

    public Employee(String name, int salary) {
        this.name = name;
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public int getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return "Employee [name=" + name + ", salary=" + salary + "]";
    }
}

/**
 * Practice examples of the Stream API: min/max, filter, map, reduce, flatMap and groupingBy.
 *
 * QUICK REVISION NOTES
 * --------------------
 * Stream flow : source -> intermediate ops (filter, map, flatMap) -> terminal op (collect, forEach, min, max, reduce)
 *               Nothing runs until a terminal op is called.
 *
 * filter(cond)   : keeps items where cond is true             [1,2,3,4] -> even -> [2,4]
 * map(fn)        : changes each item, same count              ["a","b"] -> upper -> ["A","B"]
 * flatMap(fn)    : flattens nested lists into one stream      [[1,2],[3]] -> [1,2,3]
 * min/max(comp)  : smallest/biggest by comparator, returns Optional (one item only on ties)
 * reduce(a, b)   : combines items two at a time into one      longest word, sum, etc.
 * collect(...)   : gathers the result (toList, groupingBy)
 * groupingBy(f)  : Map of key -> List of items with that key; use TreeMap::new for sorted keys
 * TreeMap        : keys sorted; firstEntry() = lowest key, lastEntry() = highest key
 * Optional       : box that may be empty; use ifPresent(...) / get() only when sure it has a value
 * Method ref     : Class::method is a short form of a lambda, e.g. String::toUpperCase
 */
public class StreamApiPractice5 {

    public static void main(String[] args) {
        demonstrateMinAndMax();
        demonstrateMobileQueries();
        demonstrateStringOperations();
        demonstrateLongestString();
        demonstrateMapVsFlatMap();
        demonstrateGroupingBy();
    }

    // ---------------------------------------------------------------- min / max

    private static void demonstrateMinAndMax() {
        List<Integer> numbers = Arrays.asList(23, 65, 42, 12, 32, 54, 67);

        // min/max walk through the list and use the comparator (Integer::compare) to decide
        // which of two numbers is smaller/bigger, keeping the winner each time.
        // Here: smallest = 12, biggest = 67.
        // The result is an Optional (the list could be empty), so get() unwraps it.
        int min = numbers.stream().min(Integer::compare).get();
        System.out.println("minNo " + min);
        System.out.println();

        int max = numbers.stream().max(Integer::compare).get();
        System.out.println("maxNo " + max);
        System.out.println();
    }

    // ------------------------------------------------------------------ Mobiles

    private static void demonstrateMobileQueries() {
        List<Mobile> mobiles = createMobiles();
        System.out.println(mobiles);

        // filter keeps only matching items.
        // Example: prices 20000, 50000, 50000, 15000, 12000, 14000 -> keeps 20000, 50000, 50000
        List<Mobile> expensiveMobiles = mobiles.stream()
                .filter(mobile -> mobile.getPrice() > 18000)
                .collect(Collectors.toList());
        System.out.println(expensiveMobiles);
        System.out.println();

        // `max` with a price comparator returns one mobile with the highest price (for example, Apple at 50000).
        // If multiple mobiles share that highest price, `max` returns only one of them.
        Optional<Mobile> costliestMobile = mobiles.stream()
                .max((Mobile a, Mobile b) -> Integer.compare(a.getPrice(),b.getPrice()));
        costliestMobile.ifPresent(m -> System.out.println("The costliest mobile is " + m.getName()));
        System.out.println();

        // To get ALL phones with the top price (Apple and Apple2),
        // filter by the price of the costliest one.
        System.out.println("Max Price Mobile -> " + costliestMobile);
        costliestMobile.ifPresent(top -> mobiles.stream()
                .filter(mobile -> mobile.getPrice() == top.getPrice())
                .forEach(System.out::println));
        System.out.println();
    }

    private static List<Mobile> createMobiles() {
        List<Mobile> mobiles = new ArrayList<>();
        mobiles.add(new Mobile("Samsung", 20000));
        mobiles.add(new Mobile("Apple", 50000));
        mobiles.add(new Mobile("Apple2", 50000));
        mobiles.add(new Mobile("Realme", 15000));
        mobiles.add(new Mobile("Motorola", 12000));
        mobiles.add(new Mobile("Oppo", 14000));
        return mobiles;
    }

    // ------------------------------------------------------------------ Strings

    private static void demonstrateStringOperations() {
        String[] names = {"abhi", "harsh", "aakash", "kiran"};

        // map transforms every item: "abhi" -> "ABHI", "harsh" -> "HARSH", ...
        System.out.println("Uppercase:");
        Stream.of(names).map(String::toUpperCase).forEach(System.out::println);
        System.out.println();

        // filter keeps names starting with "a": abhi, aakash
        System.out.println("Starting with 'a':");
        Stream.of(names).filter(name -> name.startsWith("a")).forEach(System.out::println);

        // Steps run in order: filter -> abhi, aakash, then map -> ABHI, AAKASH
        System.out.println("Starting with 'a', uppercased:");
        Stream.of(names)
                .filter(name -> name.startsWith("a"))
                .map(String::toUpperCase)
                .forEach(System.out::println);
        System.out.println();
    }

    // ------------------------------------------------------------------- reduce

    private static void demonstrateLongestString() {
        List<String> words = Arrays.asList("apple", "banana", "nut", "date");

        // reduce combines items two at a time into a single result:
        //   apple  vs banana -> banana
        //   banana vs nut    -> banana
        //   banana vs date   -> banana
        Optional<String> longest = words.stream()
                .reduce((w1, w2) -> w1.length() > w2.length() ? w1 : w2);
        longest.ifPresent(System.out::println); // banana

        // Same logic stored in a BinaryOperator (two inputs of the same type, one output)
        BinaryOperator<String> pickLonger = (w1, w2) -> w1.length() > w2.length() ? w1 : w2;
        words.stream().reduce(pickLonger).ifPresent(System.out::println); // banana
    }

    // ---------------------------------------------------------- map vs flatMap

    private static void demonstrateMapVsFlatMap() {
        System.out.println("----****----");
        List<List<String>> names = List.of(
                List.of("Alice", "Bob"),
                List.of("Charlie", "David"));

        // map keeps the nesting: each inner list becomes its own stream
        // -> [Alice, Bob] and [Charlie, David] stay separate
        names.stream()
                .map(List::stream)
                .forEach(stream -> System.out.println(stream.toList()));

        // flatMap removes the nesting: all inner items go into one stream
        // -> Alice, Bob, Charlie, David
        List<String> flattened = names.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
        flattened.forEach(System.out::println);
    }

    // --------------------------------------------------------------- groupingBy

    private static void demonstrateGroupingBy() {
        List<Employee> employees = createEmployees();

        // Grouped by salary: 45000=[Eve], 50000=[Alice], 60000=[Charlie], 70000=[Bob, David]
        // The TreeMap sorts salaries, so lastEntry() is the highest group -> Bob and David.
        System.out.println("----**** Grouping By ****----");
        List<Employee> highestPaid = groupBySalarySorted(employees).lastEntry().getValue();
        highestPaid.forEach(System.out::println);

        System.out.println("----**** Practicing/Understanding Grouping By ****----");

        // Plain groupingBy returns a HashMap: same groups, but the order is not guaranteed
        Map<Integer, List<Employee>> bySalary = employees.stream()
                .collect(Collectors.groupingBy(Employee::getSalary));
        printGroups(bySalary);
        System.out.println();

        // With a TreeMap the groups come out sorted by salary (low to high)
        TreeMap<Integer, List<Employee>> bySalarySorted = groupBySalarySorted(employees);
        printGroups(bySalarySorted);
        System.out.println();

        // Names of the highest paid group: Bob, David
        bySalarySorted.lastEntry().getValue()
                .forEach(employee -> System.out.println(employee.getName()));
    }

    // groupingBy(key, mapType, downstream): group by salary, store in a TreeMap, each group as a List
    private static TreeMap<Integer, List<Employee>> groupBySalarySorted(List<Employee> employees) {
        return employees.stream().collect(Collectors.groupingBy(
                Employee::getSalary,
                TreeMap::new,
                Collectors.toList()));
    }

    private static void printGroups(Map<Integer, List<Employee>> groups) {
        groups.forEach((salary, group) -> System.out.println(salary + " " + group));
    }

    private static List<Employee> createEmployees() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("Alice", 50000));
        employees.add(new Employee("Bob", 70000));
        employees.add(new Employee("Charlie", 60000));
        employees.add(new Employee("David", 70000));
        employees.add(new Employee("Eve", 45000));
        return employees;
    }
}
