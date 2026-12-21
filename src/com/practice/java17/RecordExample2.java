package com.practice.java17;

/*Java Records – Remember These
Introduced as preview in Java 14.

Permanently introduced in Java 16.

Available in Java 17.

Used to store data with less code.

Automatically generates constructor and accessor methods.

Automatically generates toString(), equals() and hashCode().

Record components are final.

Records are implicitly final.

Records can implement interfaces.

Records can have constructors and methods.

Records cannot extend another class.

Records are immutable (shallowly)

One-line interview answer:

"Records in Java are special classes designed to hold data with less boilerplate code. They automatically provide constructors, accessors, equals(), hashCode(), and toString()."*/

public class RecordExample2 {

    public static void main(String[] args) {

        // Creating Record objects
        Employee emp1 = new Employee(101, "Rahul");
        Employee emp2 = new Employee(102, "Amit");

        // Accessing record values
        System.out.println(emp1.id());
        System.out.println(emp1.name());

        // Printing complete object
        System.out.println(emp1);

        // Comparing objects
        System.out.println(emp1.equals(emp2));
    }
}

// Record declaration
record Employee(int id, String name) {
}
