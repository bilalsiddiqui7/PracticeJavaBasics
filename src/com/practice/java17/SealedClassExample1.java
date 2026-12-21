package com.practice.java17;

/*Sealed Classes – Quick Revision
Introduced in Java 15 as a preview and made permanent in Java 17.

Restricts inheritance.

Uses the permits keyword.

Three inheritance modifiers: final, sealed, non-sealed.

Supports both classes and interfaces.

Permitted subclasses must follow the same module/package restrictions.

Records can implement sealed interfaces.

Useful for pattern matching and controlled class hierarchies.

One-line interview answer:

"Sealed classes in Java 17 provide controlled inheritance by specifying exactly which classes are allowed to extend or implement a particular class or interface."*/

public class SealedClassExample1 {

    public static void main(String[] args) {

        // Creating objects
        Vehicle car = new Car();
        Vehicle bike = new Bike();

        car.start();
        bike.start();

        // SportsBike is also allowed because Bike is non-sealed
        Vehicle sportsBike = new SportsBike();
        sportsBike.start();
    }
}

// Sealed parent class
// Only Car and Bike can directly extend Vehicle
sealed class Vehicle permits Car, Bike {

    void start() {
        System.out.println("Vehicle is starting");
    }
}

// final: No class can extend Car
final class Car extends Vehicle {
}

// non-sealed: Other classes can extend Bike
non-sealed class Bike extends Vehicle {
}

// Allowed because Bike is non-sealed
class SportsBike extends Bike {
}

/*Important lines explained
1. sealed class Vehicle permits Car, Bike

Vehicle is the parent class.

Only Car and Bike can directly inherit from it.

        A class such as Bus extends Vehicle will cause a compilation error.

        2. final class Car extends Vehicle

Car is allowed to extend Vehicle.

But no class can extend Car.

        3. non-sealed class Bike extends Vehicle

Bike is allowed to extend Vehicle.

Other classes can freely extend Bike.*/

