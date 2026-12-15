/*
 * Question: Write programs to: (1) use Lambda expressions and Stream API to filter, sort and group student
 * objects using groupingBy and partitioningBy; (2) demonstrate Optional to handle null safely;
 * (3) simulate producer-consumer using Thread class and Runnable interface; (4) use synchronized
 * block to prevent race conditions on a shared bank account balance.
 */
// Producer-Consumer using Thread class and Runnable interface
class Buffer {
    private int item;
    private boolean full = false;
    synchronized void put(int n) throws InterruptedException {
        while (full) wait();
        item = n; full = true;
        System.out.println("Produced : " + n);
        notify();

    }
    synchronized int get() throws InterruptedException {
        while (!full) wait();
        full = false;
        System.out.println("Consumed : " + item);
        notify();
        return item;
    }
}
class Producer extends Thread {                        // using Thread class
    Buffer b;
    Producer(Buffer b) { this.b = b; }
    public void run() {
        try { for (int i = 1; i <= 5; i++) { b.put(i); Thread.sleep(50); } }
        catch (InterruptedException e) { }
    }
}
class Consumer implements Runnable {                   // using Runnable interface
    Buffer b;
    Consumer(Buffer b) { this.b = b; }
    public void run() {
        try { for (int i = 1; i <= 5; i++) { b.get(); Thread.sleep(80); } }
        catch (InterruptedException e) { }
    }
}
public class Exp8c {
    public static void main(String[] args) throws Exception {
        Buffer b = new Buffer();
        Thread p = new Producer(b);
        Thread c = new Thread(new Consumer(b));
        p.start(); c.start();
        p.join(); c.join();
        System.out.println("Producer-Consumer finished");
    }
}
