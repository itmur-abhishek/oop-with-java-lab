/*
 * Question: Write programs to demonstrate: (1) JDBC - connect to MySQL using all 4 driver types (conceptual
 * comparison); implement CRUD using Statement, PreparedStatement and CallableStatement; handle
 * ResultSet to display records; perform batch insert of 10 student records; manage transactions
 * with commit, rollback and savepoint; configure HikariCP connection pool. (2) Use
 * Collectors.groupingBy() to group students by grade, partitioningBy() to split pass/fail,
 * joining() to concatenate names; demonstrate flatMap on a list of course lists and reduce to
 * compute total marks; chain Optional methods to safely retrieve a student's department. (3)
 * Create a Record class for Student (id, name, marks) and demonstrate immutability; define a
 * Sealed class hierarchy Shape with permitted subclasses Circle, Rectangle, Triangle.
 */
import java.util.*;
import java.util.stream.*;

class Stu {
    String name; int marks; String grade; List<String> courses; Optional<Dept> dept;
    Stu(String name, int marks, List<String> courses, Dept d) {
        this.name = name; this.marks = marks; this.courses = courses; this.dept = Optional.ofNullable(d);
        this.grade = marks >= 80 ? "A" : marks >= 60 ? "B" : marks >= 40 ? "C" : "F";
    }
}

class Dept {
    String name; Optional<String> head;
    Dept(String name, String head) { this.name = name; this.head = Optional.ofNullable(head); }
}
public class Exp10B {
    public static void main(String[] args) {
        Dept cs = new Dept("Computer Science", "Dr. Sharma");
        Dept it = new Dept("Information Tech", null);
        List<Stu> list = List.of(
            new Stu("Abhishek", 88, List.of("Java", "Networks"), cs),
            new Stu("Rahul", 54, List.of("Python", "DBMS"), it),
            new Stu("Priya", 91, List.of("Java", "AI"), cs),
            new Stu("Neha", 35, List.of("DBMS"), it),
            new Stu("Karan", 67, List.of("Java", "Cloud"), null));

        System.out.println("groupingBy grade:");
        Map<String, List<String>> byGrade = list.stream().collect(
            Collectors.groupingBy(s -> s.grade, TreeMap::new, Collectors.mapping(s -> s.name, Collectors.toList())));
        byGrade.forEach((g, n) -> System.out.println(" " + g + " -> " + n));

        System.out.println("\npartitioningBy pass/fail (pass >= 40):");
        Map<Boolean, List<String>> pf = list.stream().collect(
            Collectors.partitioningBy(s -> s.marks >= 40, Collectors.mapping(s -> s.name, Collectors.toList())));
        System.out.println(" Pass -> " + pf.get(true));
        System.out.println(" Fail -> " + pf.get(false));

          System.out.println("\njoining names:");
          System.out.println(" " + list.stream().map(s -> s.name).collect(Collectors.joining(", ", "[", "]")));

        System.out.println("\nflatMap on course lists (distinct courses):");
        System.out.println(" " + list.stream().flatMap(s -> s.courses.stream()).distinct().sorted().collect(Collectors.toList()));

          System.out.println("\nreduce total marks:");
          int total = list.stream().map(s -> s.marks).reduce(0, Integer::sum);
          System.out.println(" Total marks = " + total);

        System.out.println("\nOptional chaining - department head:");
        for (Stu s : list) {
            String head = s.dept.flatMap(d -> d.head).map(h -> "Head: " + h).orElse("Head not available");
            String dn = s.dept.map(d -> d.name).orElse("No department");
            System.out.println(" " + s.name + " -> " + dn + " | " + head);
        }
    }
}
