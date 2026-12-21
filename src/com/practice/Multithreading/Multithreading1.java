package com.practice.Multithreading;

class Thread1 extends Thread {
    public void run() {
        System.out.println("Thread 1 running");
    }
}

class Thread2 implements Runnable {
    public void run() {
        System.out.println("Thread 2 running");
    }
}
//Runnable = task
//Thread = worker that executes the task

public class Multithreading1 {
    public static void main(String[] args) {
        Thread1 t1 = new Thread1();
        Runnable t2Run = new Thread2(); //polymorphism — treating a Thread2 object as a Runnable.
        Thread t2 = new Thread(t2Run);
        t1.start(); //Creates/starts a new thread, which eventually calls run().
        t2.start();
    }
}
