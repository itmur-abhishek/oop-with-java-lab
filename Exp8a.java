/*
 * Question: Write programs to: (1) use Lambda expressions and Stream API to filter, sort and group student
 * objects using groupingBy and partitioningBy; (2) demonstrate Optional to handle null safely;
 * (3) simulate producer-consumer using Thread class and Runnable interface; (4) use synchronized
 * block to prevent race conditions on a shared bank account balance.
 */
import java.util.*;
import java.util.stream.*;

class Stud {
    String name; int marks; String grade; String dept;
    Stud(String name, int marks, String dept) {
        this.name = name; this.marks = marks; this.dept = dept;
        this.grade = marks >= 80 ? "A" : marks >= 60 ? "B" : marks >= 40 ? "C" : "F";
    }
    String getName() { return name; }
    int getMarks() { return marks; }
    String getGrade() { return grade; }
    public String toString() { return name + "(" + marks + ")"; }
}
public class Exp8a {
    public static void main(String[] args) {
        List<Stud> list = Arrays.asList(
            new Stud("Abhishek", 88, "CS"), new Stud("Rahul", 54, "IT"),
            new Stud("Priya", 91, "CS"), new Stud("Neha", 35, "IT"),
            new Stud("Karan", 67, "CS"), new Stud("Sneha", 72, "IT"));

        System.out.println("Marks >= 60 (filter):");
        list.stream().filter(s -> s.marks >= 60).forEach(s -> System.out.println("   " + s));

        System.out.println("\nSorted by marks descending (sorted):");
        list.stream().sorted((a, b) -> b.marks - a.marks).forEach(s -> System.out.println("     " + s));

        System.out.println("\nGrouped by grade (groupingBy):");
        Map<String, List<Stud>> byGrade = list.stream().collect(Collectors.groupingBy(Stud::getGrade, TreeMap::new, Collectors.toList()));
        byGrade.forEach((g, l) -> System.out.println(" Grade " + g + " -> " + l));

        System.out.println("\nPass / Fail (partitioningBy, pass >= 40):");
        Map<Boolean, List<Stud>> pf = list.stream().collect(Collectors.partitioningBy(s -> s.marks >= 40));

        System.out.println("   Pass -> " + pf.get(true));
        System.out.println("   Fail -> " + pf.get(false));

        System.out.println("\nAverage marks = " + list.stream().mapToInt(Stud::getMarks).average().getAsDouble());
    }
}
