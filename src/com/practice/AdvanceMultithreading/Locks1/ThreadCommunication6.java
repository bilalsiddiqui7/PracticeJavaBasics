package com.practice.AdvanceMultithreading.Locks1;

/*
 * ============================================================================
 *  Thread Communication -- Producer / Consumer (wait & notify)
 * ============================================================================
 *
 *  Goal: two threads work together on ONE shared box (SharedResource).
 *    - Producer puts a number IN the box.
 *    - Consumer takes the number OUT of the box.
 *
 *  They must take turns. We use:
 *    wait()   -> "box not ready for me, pause and release the lock so the
 *                 other thread can work."
 *    notify() -> "I'm done, wake up the other waiting thread."
 *
 *  Why 'while' and not 'if' before wait()? TODO
 *    -> After waking up, we must RE-CHECK the condition (a thread can be
 *       woken up unexpectedly). 'while' makes sure the state is really ready.
 *
 *  hasData flag = is the box full?
 *    true  -> box has a value, Consumer can take it.
 *    false -> box is empty, Producer can put a value.
 * ============================================================================
 */
class SharedResource {
    private int data;            // the value stored in the box
    private boolean hasData;     // true = box full, false = box empty

    // Producer calls this to PUT a value in the box.
    public synchronized void produce(int value) {
        while (hasData) {        // box already full -> wait for Consumer
            try {
                wait();          // pause + release lock until notified
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        data = value;
        hasData = true;          // box is now full
        System.out.println("Produced: " + value);
        notify();                // wake up the Consumer
    }

    // Consumer calls this to TAKE a value from the box.
    public synchronized int consume() {
        while (!hasData) {       // box empty -> wait for Producer
            try {
                wait();          // pause + release lock until notified
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        hasData = false;         // box is now empty
        System.out.println("Consumed: " + data);
        notify();                // wake up the Producer
        return data;
    }
}

// Producer thread: puts numbers 0..9 into the shared box.
class Producer implements Runnable {
    private final SharedResource resource;

    public Producer(SharedResource resource) {
        this.resource = resource;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            resource.produce(i);
        }
    }
}

// Consumer thread: takes numbers 0..9 out of the shared box.
class Consumer implements Runnable {
    private final SharedResource resource;

    public Consumer(SharedResource resource) {
        this.resource = resource;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            resource.consume();
        }
    }
}

public class ThreadCommunication6 {
    public static void main(String[] args) {
        SharedResource resource = new SharedResource(); // one shared box for both

        Thread producerThread = new Thread(new Producer(resource), "Producer");
        Thread consumerThread = new Thread(new Consumer(resource), "Consumer");

        producerThread.start();
        consumerThread.start();
    }
}

/*Quick concept to remember
wait() and notify() only work inside a synchronized block, and they always act on the same object's lock. Producer and Consumer share one SharedResource, so they can signal each other correctly.*/

/*
 * ============================================================================
 *  Object-level vs Class-level Locking (quick revision notes)
 * ============================================================================
 *
 *  OBJECT-LEVEL LOCK  (used in THIS program)
 *    - A normal 'synchronized' method/block -> locks on the INSTANCE (this).
 *    - Lock belongs to ONE object. Different objects = different locks.
 *    - Use it to protect INSTANCE (non-static) data.
 *        public synchronized void produce() { ... }   // lock = this object
 *        // same as: synchronized (this) { ... }
 *
 *  CLASS-LEVEL LOCK
 *    - A 'static synchronized' method/block -> locks on the CLASS itself.
 *    - ONE lock shared by ALL objects of the class.
 *    - Use it to protect STATIC (shared) data.
 *        public static synchronized void doWork() { ... } // lock = the Class
 *        // same as: synchronized (SharedResource.class) { ... }
 *
 *  KEY POINT:
 *    Object lock and Class lock are INDEPENDENT. A static synchronized
 *    method does NOT block a non-static synchronized method (different locks).
 *
 *  | Feature     | Object-level            | Class-level              |
 *  |-------------|-------------------------|--------------------------|
 *  | Keyword     | synchronized            | static synchronized      |
 *  | Lock on     | instance (this)         | the Class (.class)       |
 *  | Scope       | per object              | shared by all objects    |
 *  | Protects    | instance data           | static (shared) data     |
 * ============================================================================
 */

