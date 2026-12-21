package com.practice.AdvanceMultithreading.Locks1;

/*
 * ============================================================================
 *  Deadlock -- Simple Explanation
 * ============================================================================
 *
 *  Deadlock = two threads stuck forever, each waiting for a lock the OTHER
 *  one is holding. Neither lets go -> program hangs.
 *
 *  In this example we have two shared objects: a Pen and a Paper.
 *  Each 'synchronized' method needs the lock on its own object. (Remember)
 *
 *    Thread-1 : locks PEN   -> then wants PAPER
 *    Thread-2 : locks PAPER -> then wants PEN
 *
 *  Mapping to the classic definition (Thread A / Thread B):
 *    PEN   = Lock 1          PAPER = Lock 2
 *    Thread-1 (A): holds Lock 1 (Pen),   waits for Lock 2 (Paper)
 *    Thread-2 (B): holds Lock 2 (Paper), waits for Lock 1 (Pen)
 *    -> circular waiting -> both stuck forever = DEADLOCK.
 *
 *  Real-life idea: two people shaking hands but each refuses to let go
 *  until the other lets go first -> stuck forever.
 *
 *  THE FIX (lock ordering):
 *    Make EVERY thread take the locks in the SAME order (e.g. always Pen
 *    first, then Paper). If no one requests locks in opposite order, the
 *    circular wait is broken and a deadlock cannot happen.
 *    -> See the commented "FIXED version" inside Task2 below.
 * ============================================================================
 */

class Pen {
    // Needs the lock on THIS pen object to run.
    public synchronized void writeWithPenAndPaper(Paper paper) {
        System.out.println(Thread.currentThread().getName() + " is using pen " + this + " and trying to use paper " + paper);
        paper.finishWriting(); // now also needs the Paper's lock
    }

    public synchronized void finishWriting() {
        System.out.println(Thread.currentThread().getName() + " finished using pen " + this);
    }
}

class Paper {
    // Needs the lock on THIS paper object to run.
    public synchronized void writeWithPaperAndPen(Pen pen) {
        System.out.println(Thread.currentThread().getName() + " is using paper " + this + " and trying to use pen " + pen);
        pen.finishWriting(); // now also needs the Pen's lock
    }

    public synchronized void finishWriting() {
        System.out.println(Thread.currentThread().getName() + " finished using paper " + this);
    }
}

// Thread-1: locks PEN first, then needs PAPER.
class Task1 implements Runnable {
    private final Pen pen;
    private final Paper paper;

    public Task1(Pen pen, Paper paper) {
        this.pen = pen;
        this.paper = paper;
    }

    @Override
    public void run() {
        pen.writeWithPenAndPaper(paper); // Thread-1 locks pen -> tries to lock paper
    }
}

// Thread-2 (Thread B): locks PAPER first, then needs PEN.
// Because it takes locks in the OPPOSITE order of Thread-1, the two
// threads can block each other -> this is what CREATES the deadlock.
class Task2 implements Runnable {
    private final Pen pen;
    private final Paper paper;

    public Task2(Pen pen, Paper paper) {
        this.pen = pen;
        this.paper = paper;
    }

    @Override
    public void run() {
        // DEADLOCK version: locks PAPER first, then tries to lock PEN
        // (opposite order of Thread-1 -> circular wait -> program hangs).
        paper.writeWithPaperAndPen(pen);

        // ---------------------------------------------------------------
        //  FIXED version (lock ordering): uncomment this and comment the
        //  line above. Here Thread-2 also takes PEN first, then PAPER,
        //  the SAME order as Thread-1, so the deadlock can never happen.
        // ---------------------------------------------------------------
        // synchronized (pen) {                 // lock PEN first (same as Thread-1)
        //     paper.writeWithPaperAndPen(pen); // then lock PAPER -> no deadlock
        // }
    }
}


public class DeadlockExample5 {
    public static void main(String[] args) {
        Pen pen = new Pen();
        Paper paper = new Paper();

        Thread thread1 = new Thread(new Task1(pen, paper), "Thread-1");
        Thread thread2 = new Thread(new Task2(pen, paper), "Thread-2");

        thread1.start();
        thread2.start();
    }
}