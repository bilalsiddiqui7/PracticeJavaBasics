package com.practice.java8Features;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple POJO class representing a Student
 */
class Student {

    private String name;

    public Student(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

public class ConstructorReference4 {

    public static void main(String[] args) {

        // Creating a list of student names
        List<String> studentNames = Arrays.asList("Ashu", "Hitesh", "Harsh");

        /*
         * 1. Using Lambda Expression
         * Converts each String into a Student object
         */
        List<Student> studentsUsingLambda = studentNames.stream()
                .map(name -> new Student(name))
                .collect(Collectors.toList());

        // Printing student names
        studentsUsingLambda.forEach(student ->
                System.out.println(student.getName()));

        System.out.println("-----");

        /*
         * 2. Using Constructor Reference
         * Cleaner and more readable alternative to lambda
         */
        List<Student> studentsUsingConstructorReference = studentNames.stream()
                .map(Student::new)   // Constructor reference
                .collect(Collectors.toList());

        // Method reference
        studentsUsingConstructorReference.forEach(System.out::println);
    }
}

//Constructor reference is just a special case of method reference where the referenced method is a constructor (new).
//It works whenever the functional interface's parameters match a constructor's parameters.

