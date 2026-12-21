package com.practice.methodOverridingHiding;

////Method Overriding (Non-static methods)
//class Parent {
//    void show() {
//        System.out.println("Parent");
//    }
//}
//
//class Child extends Parent {
//    void show() {
//        System.out.println("Child");
//    }
//}
//
//public class Main {
//    public static void main(String[] args) {
//        Parent obj = new Child();
//        obj.show();
//    }
//}
////Although the variable type is Parent, the actual object is Child.
////Java says:
////        "The object is a Child, so I'll call Child's show()."
////This is overriding (runtime polymorphism).

//Method Hiding (Static methods)
class Parent {
    static void show() {
        System.out.println("Parent");
    }
}

class Child extends Parent {
    static void show() {
        System.out.println("Child");
    }
}

public class Main {
    public static void main(String[] args) {
        Parent obj = new Child();
        obj.show();
    }
}
//Here Java ignores the object.
//It only looks at the reference type, which is Parent.
//So Java says:
//        "The variable is of type Parent, so I'll call Parent's static method."
//This is method hiding.