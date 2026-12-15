/*
 * Question: Implement a simple inventory management system using: (1) ArrayList to store and sort products
 * by price using Comparator; (2) HashMap to store product ID-name pairs with lookup, update,
 * delete; (3) HashSet to remove duplicate entries; (4) PriorityQueue to process orders by
 * priority. Demonstrate Iterator and enhanced for-loop across all collections.
 */
import java.util.*;

class Product {
    int id; String name; double price;
    Product(int id, String name, double price) { this.id = id; this.name = name; this.price = price; }
    public String toString() { return id + " " + name + " Rs." + price; }
    public boolean equals(Object o) { return o instanceof Product p && p.id == id; }
    public int hashCode() { return Integer.hashCode(id); }
}
class Order implements Comparable<Order> {
    int orderId; int priority;                      // 1 = highest priority
    Order(int orderId, int priority) { this.orderId = orderId; this.priority = priority; }
    public int compareTo(Order o) { return Integer.compare(priority, o.priority); }
    public String toString() { return "Order#" + orderId + "(priority " + priority + ")"; }
}
public class Exp7 {
    public static void main(String[] args) {
        // (1) ArrayList + Comparator
        ArrayList<Product> list = new ArrayList<>();
        list.add(new Product(103, "Keyboard", 1200));
        list.add(new Product(101, "Mouse", 450));
        list.add(new Product(104, "Monitor", 8500));
        list.add(new Product(102, "Pen Drive", 600));
        list.sort(Comparator.comparingDouble(p -> p.price));
        System.out.println("Products sorted by price (enhanced for):");
        for (Product p : list) System.out.println(" " + p);

        // (2) HashMap : lookup, update, delete
        HashMap<Integer, String> map = new HashMap<>();
        for (Product p : list) map.put(p.id, p.name);
        System.out.println("\nLookup 104      : " + map.get(104));
        map.put(102, "USB Flash Drive");
        System.out.println("After update 102: " + map.get(102));
        map.remove(101);
        System.out.println("After delete 101: " + new TreeMap<>(map));
        System.out.println("Contains 101?   : " + map.containsKey(101));

        // (3) HashSet removes duplicates
        List<Product> withDup = new ArrayList<>(list);

        withDup.add(new Product(101, "Mouse", 450));
        withDup.add(new Product(103, "Keyboard", 1200));
        HashSet<Product> set = new HashSet<>(withDup);
        System.out.println("\nList size with duplicates : " + withDup.size());
        System.out.println("HashSet size (unique)     : " + set.size());

        // (4) PriorityQueue + Iterator
        PriorityQueue<Order> pq = new PriorityQueue<>();
        pq.add(new Order(5001, 3)); pq.add(new Order(5002, 1));
        pq.add(new Order(5003, 2)); pq.add(new Order(5004, 1));
        System.out.println("\nProcessing orders by priority:");
        while (!pq.isEmpty()) System.out.println(" " + pq.poll());

        System.out.println("\nIterator over products (remove price > 5000):");
        Iterator<Product> it = list.iterator();
        while (it.hasNext()) {
            Product p = it.next();
            if (p.price > 5000) { System.out.println(" removing " + p); it.remove(); }
        }
        for (Product p : list) System.out.println(" remaining: " + p);
    }
}
