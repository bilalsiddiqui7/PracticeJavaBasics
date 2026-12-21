package com.practice;


/*Strategy Design Pattern (Java)

Definition: The Strategy Design Pattern allows us to define multiple algorithms or behaviors, encapsulate each one separately, and switch between them at runtime.

Example: Different payment methods like UPI, Credit Card, and PayPal.

How it works:

Create an interface defining a common behavior.
Implement that interface with different strategies.
Pass the required strategy to the main class.

Advantages:

Easy to add new behaviors.
        Reduces if-else statements.
Follows the Open/Closed Principle.

Remember: One task, multiple interchangeable strategies.*/


// Strategy interface
interface PaymentStrategy {
    void pay(int amount);
}

// Strategy 1
class UpiPayment implements PaymentStrategy {
    public void pay(int amount) {
        System.out.println("Paid using UPI: " + amount);
    }
}

// Strategy 2
class CardPayment implements PaymentStrategy {
    public void pay(int amount) {
        System.out.println("Paid using Card: " + amount);
    }
}

// Context
class ShoppingCart {
    void checkout(PaymentStrategy strategy, int amount) {
        strategy.pay(amount);
    }
}

// Main class
public class StrategyDesignPattern {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();

        cart.checkout(new UpiPayment(), 500);
        cart.checkout(new CardPayment(), 1000);
    }
}