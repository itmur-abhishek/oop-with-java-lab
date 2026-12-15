/*
 * Question: Create an interface Shape with abstract methods area() and perimeter(). Implement it in classes
 * Circle, Rectangle and Triangle. Create an abstract class Polygon with a concrete method
 * describe(). Demonstrate multiple interface implementation and compare behaviour with abstract
 * classes through a driver class.
 */
interface Shape {
    double area();
    double perimeter();
}
class Circle implements Shape {
    double r;
    Circle(double r) { this.r = r; }
    public double area() { return Math.PI * r * r; }
    public double perimeter() { return 2 * Math.PI * r; }
}
abstract class Polygon {
    abstract int sides();
    void describe() {                                  // concrete method in abstract class
        System.out.println("This polygon has " + sides() + " sides");
    }
}
class Rectangle extends Polygon implements Shape {
    double l, b;
    Rectangle(double l, double b) { this.l = l; this.b = b; }
    int sides() { return 4; }
    public double area() { return l * b; }
    public double perimeter() { return 2 * (l + b); }
}
class Triangle extends Polygon implements Shape {
    double a, b, c;
    Triangle(double a, double b, double c) { this.a = a; this.b = b; this.c = c; }
    int sides() { return 3; }
    public double area() {
        double s = (a + b + c) / 2;
        return Math.sqrt(s * (s - a) * (s - b) * (s - c));
    }
    public double perimeter() { return a + b + c; }
}
public class Exp4 {
    public static void main(String[] args) {
        Shape[] shapes = { new Circle(7), new Rectangle(10, 5), new Triangle(3, 4, 5) };
        for (Shape s : shapes) {
            System.out.println(s.getClass().getSimpleName());
            System.out.printf(" Area       = %.2f%n", s.area());

            System.out.printf(" Perimeter = %.2f%n", s.perimeter());
            if (s instanceof Polygon p) { System.out.print(" "); p.describe(); }
            else System.out.println(" Circle is not a Polygon (no describe() method)");
        }
    }
}
