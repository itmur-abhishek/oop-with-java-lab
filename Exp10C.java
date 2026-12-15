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
record Student(int id, String name, int marks) {
    Student {                                          // compact constructor validation
        if (marks < 0 || marks > 100) throw new IllegalArgumentException("Invalid marks");
    }
    Student withMarks(int m) { return new Student(id, name, m); }   // "wither" creates a new object
}
sealed interface Shape permits Circle, Rectangle, Triangle { }
record Circle(double r) implements Shape { }
record Rectangle(double l, double b) implements Shape { }
record Triangle(double b, double h) implements Shape { }

public class Exp10C {
    static double area(Shape s) {                      // exhaustive switch (no default needed)
        return switch (s) {
            case Circle c -> Math.PI * c.r() * c.r();
            case Rectangle r -> r.l() * r.b();
            case Triangle t -> 0.5 * t.b() * t.h();
        };
    }
    public static void main(String[] args) {
        Student s1 = new Student(1, "Abhishek", 88);
        System.out.println("Record      : " + s1);
        System.out.println("Accessors   : " + s1.id() + ", " + s1.name() + ", " + s1.marks());
        Student s2 = s1.withMarks(95);
        System.out.println("Original    : " + s1 + "   (unchanged - immutable)");
        System.out.println("Modified    : " + s2 + "   (new object)");
        System.out.println("equals()    : " + s1.equals(new Student(1, "Abhishek", 88)));
        try { new Student(2, "Bad", 150); }
        catch (IllegalArgumentException e) { System.out.println("Validation : " + e.getMessage()); }

         System.out.println("\nSealed class hierarchy Shape (permits Circle, Rectangle, Triangle)");
         Shape[] shapes = { new Circle(7), new Rectangle(10, 5), new Triangle(6, 4) };
         for (Shape s : shapes)
             System.out.printf(" %-28s area = %.2f%n", s, area(s));
    }
}
