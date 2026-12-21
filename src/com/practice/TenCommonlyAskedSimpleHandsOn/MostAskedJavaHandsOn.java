package com.practice.TenCommonlyAskedSimpleHandsOn;

import java.util.*;

public class MostAskedJavaHandsOn {
    public static void main(String[] args) {

        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(10);
        stack.push(20);

        System.out.println(stack);

/*//        1. Reverse a String Without Using Built-in Functions
//        Concepts tested: Loops, immutability, String vs StringBuilder
        StringBuilder str = new StringBuilder("Hello");
        int i = 0;
        int j = str.length()-1;
        while (i < j) {
            char temp = str.charAt(i);
            str.setCharAt(i,str.charAt(j));
            str.setCharAt(j,temp);
            i++;
            j--;
        }
        System.out.println(str);*/

/*//        2. Find Duplicate Elements in an Array
//        Concepts tested: Hashing, collections, time complexity
        int[] arr = {1, 4, 3, 5, 4};
        Set<Integer> s = new HashSet();
        for (int a : arr) {
            if (!(s.add(a))) {
                System.out.println(a);
            }
        }*/

/*//        3. Check if a String Is a Palindrome
//        Concepts tested: Two-pointer approach

        String str = "bob";
        int i = 0;
        int j = str.length() - 1;
        boolean isPalindrome = true;
        while (i < j) {
            if (str.charAt(i++) != str.charAt(j--)) {
                isPalindrome = false;
                break;
            }
        }
        System.out.println(isPalindrome);*/

/*//        4. Find First Non-Repeated Character in a String
//        Concepts tested: LinkedHashMap, order preservation

        String str = "Bilal";
        char[] strArray = str.toCharArray();
        Map<Character, Integer> map = new LinkedHashMap<>();

        for (char c : strArray) {
            if (!map.containsKey(c)) {
                map.put(c, 1);
            } else {
                int val = map.get(c);
                val++;
                map.put(c, val);
            }
        }
        System.out.println(map);

        for (Map.Entry<Character, Integer> entry : map.entrySet()) {
            if (entry.getValue() == 1) {
                System.out.println(entry.getKey());
                break;
            }
        }*/

/*//        5. Count Occurrences of Each Character
//        Concepts tested: Map, string processing

        String str = "banana";
        Map<Character, Integer> map = new HashMap<>();

        for (char c : str.toCharArray()) {
            map.put(c, map.getOrDefault(c, 0) + 1);
        }

        System.out.println(map);*/

/*//        Find Missing Number in an Array (1 to N)
//        Concepts tested: Math logic, optimization
        int[] numbers = {1, 2, 3, 5, 6, 7, 8};
        int c = 1;
        for (int i : numbers) {
            if (i != c) {
                System.out.println(c);
                break;
            }
            c++;
        }*/

/*//        TODO(Revisit)Sort a HashMap by Values
//        Concepts tested: Streams, Comparator (very common for 4+ yrs)

        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("four", 4);
        map.put("two", 2);
        map.put("three", 3);

        map.entrySet().stream().sorted((e1, e2) -> e1.getValue().compareTo(e2.getValue())).forEach(System.out::println);

//        map.entrySet().stream().sorted(Comparator.comparing(entry -> entry.getValue())).forEach(System.out::println);


//        map.entrySet().stream().sorted(Comparator.comparing(Map.Entry::getValue)).forEach(System.out::println);

//        System.out.println("Sorting in reverse order");
//        map.entrySet().stream().sorted(Comparator.comparing(Map.Entry::getValue,Comparator.reverseOrder())).forEach(System.out::println);*/

/*//        Remove Duplicates from Array Using Java 8
//        Concepts tested: Streams, functional programming
        int[] arr = {1, 2, 2, 3, 4, 4};
        int[] dintinctArr = Arrays.stream(arr).distinct().toArray();
        System.out.println(Arrays.toString(dintinctArr));*/

/*//        TODO(Revisit)Find Second Largest Number in an Array
//        Concepts tested: Edge cases, loop logic
        int[] arr = {10, 20, 30, 40};
//        int[] arr = {5, 5, 4};
        int first = Integer.MIN_VALUE;
        int second = Integer.MIN_VALUE;
        for (int a : arr) {
            if (a > first) {
                second = first;
                first = a;
            } else if (a > second && a != first) { //The num != largest check prevents duplicate maximum values from incorrectly becoming the second largest (think of {5, 5, 4} array)
                second = a;
            }
        }
        System.out.println(second);*/

/*//        10. Print Fibonacci Series
//        Concepts tested: Loops, recursion follow-up
//        0,1,1,2,3,5,8,13
        int first = 0;
        int second = 1;
        System.out.println(first);
        System.out.println(second);
        for (int i = 0; i < 8; i++) {
            int sum = first + second;
            System.out.println(sum);
            first = second;
            second = sum;
        }*/
//        TODO - Using recurssion
//        int terms = 10;
//
//        for (int i = 0; i < terms; i++) {
//            System.out.print(fibonacci(i) + " ");
//        }

    }

    static int fibonacci(int n) {
        // Base cases (stop condition)
        if (n == 0)
            return 0;
        if (n == 1)
            return 1;

        // Recursive call
        return fibonacci(n - 1) + fibonacci(n - 2);
    }

}

































