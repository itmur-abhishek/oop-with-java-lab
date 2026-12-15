/*
 * Question: Write programs to: (1) use Lambda expressions and Stream API to filter, sort and group student
 * objects using groupingBy and partitioningBy; (2) demonstrate Optional to handle null safely;
 * (3) simulate producer-consumer using Thread class and Runnable interface; (4) use synchronized
 * block to prevent race conditions on a shared bank account balance.
 */
class Account {
    int balance = 0;
    void depositUnsafe() { balance++; }                 // not synchronized -> race condition
    synchronized void depositSafe() { balance++; }      // synchronized method
    private int safeBlock = 0;
    private final Object lock = new Object();
    void depositBlock() {
        synchronized (lock) { safeBlock++; }            // synchronized block
    }
    int getSafeBlock() { return safeBlock; }
}
public class Exp8d {
    static final int THREADS = 4, TIMES = 100000;
    public static void main(String[] args) throws Exception {
        Account unsafe = new Account(), safe = new Account(), block = new Account();
        Thread[] t = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) { t[i] = new Thread(() -> { for (int k = 0; k < TIMES; k++) unsafe.depositUnsafe(); }); t[i].start(); }
        for (Thread x : t) x.join();
        for (int i = 0; i < THREADS; i++) { t[i] = new Thread(() -> { for (int k = 0; k < TIMES; k++) safe.depositSafe(); }); t[i].start(); }
        for (Thread x : t) x.join();
        for (int i = 0; i < THREADS; i++) { t[i] = new Thread(() -> { for (int k = 0; k < TIMES; k++) block.depositBlock(); }); t[i].start(); }
        for (Thread x : t) x.join();
        System.out.println("Expected balance            : " + (THREADS * TIMES));
        System.out.println("Without synchronization     : " + unsafe.balance);
        System.out.println("synchronized method         : " + safe.balance);
        System.out.println("synchronized block          : " + block.getSafeBlock());
    }
}
