/*
 * Question: Write programs to: (1) use Lambda expressions and Stream API to filter, sort and group student
 * objects using groupingBy and partitioningBy; (2) demonstrate Optional to handle null safely;
 * (3) simulate producer-consumer using Thread class and Runnable interface; (4) use synchronized
 * block to prevent race conditions on a shared bank account balance.
 */
import java.util.*;

public class Exp8b {

    static String findEmail(Map<String, String> m, String name) {
        Optional<String> o = Optional.ofNullable(m.get(name));
        return o.orElse("Not available");
    }
    public static void main(String[] args) {
        Map<String, String> emails = new HashMap<>();
        emails.put("Abhishek", "abhishek@itm.edu");
        emails.put("Rahul", null);

        String name = null;                                 // null value handled safely
        Optional<String> opt = Optional.ofNullable(name);
        System.out.println("isPresent        : " + opt.isPresent());
        System.out.println("orElse           : " + opt.orElse("Guest"));
        opt.ifPresentOrElse(n -> System.out.println("Hello " + n),
                            () -> System.out.println("No name supplied"));

        System.out.println("\nAbhishek email   : " + findEmail(emails, "Abhishek"));
        System.out.println("Rahul email      : " + findEmail(emails, "Rahul"));
        System.out.println("Unknown email    : " + findEmail(emails, "Zoya"));

        Optional<String> upper = Optional.of("java").map(String::toUpperCase);
        System.out.println("map()            : " + upper.get());
        System.out.println("filter(len>10)   : " + Optional.of("java").filter(s -> s.length() > 10).isPresent());
    }
}
