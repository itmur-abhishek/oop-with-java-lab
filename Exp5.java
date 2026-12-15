/*
 * Question: Write a program simulating a student grade system. Create a custom exception
 * InvalidMarksException thrown when marks are out of range (0-100). Demonstrate try-catch-
 * finally, multi-catch blocks, throw and throws. Handle both checked (IOException) and unchecked
 * (ArithmeticException, ArrayIndexOutOfBoundsException) exceptions in separate scenarios.
 */
import java.io.*;

class InvalidMarksException extends Exception {          // custom checked exception
    InvalidMarksException(String msg) { super(msg); }
}
public class Exp5 {
    static void validate(int marks) throws InvalidMarksException {
        if (marks < 0 || marks > 100)
            throw new InvalidMarksException("Marks " + marks + " are out of range (0-100)");
    }
    static char grade(int m) {
        return m >= 75 ? 'A' : m >= 60 ? 'B' : m >= 40 ? 'C' : 'F';
    }
    static void readFile(String name) throws IOException {   // checked IOException
        BufferedReader br = new BufferedReader(new FileReader(name));
        System.out.println(br.readLine());
        br.close();
    }
    public static void main(String[] args) {
        System.out.println("Scenario 1: custom exception with try-catch-finally");
        int[] marks = {85, 62, 105, -4};
        for (int m : marks) {
            try {
                validate(m);
                System.out.println("Marks " + m + " -> Grade " + grade(m));
            } catch (InvalidMarksException e) {
                System.out.println("Caught: " + e.getMessage());
            } finally {
                System.out.println(" (finally) validation finished for " + m);
            }
        }

        System.out.println("\nScenario 2: multi-catch with unchecked exceptions");
        int[] data = {10, 20, 30};
        int[][] tests = {{100, 0, 1}, {50, 5, 7}, {40, 4, 2}};
        for (int[] t : tests) {
            try {
                System.out.println("Result = " + (t[0] / t[1]) + ", element = " + data[t[2]]);

            } catch (ArithmeticException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Caught " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("\nScenario 3: checked IOException (throws)");
        try {
            readFile("nofile.txt");
        } catch (IOException e) {
            System.out.println("Caught IOException: " + e.getMessage());
        }

        System.out.println("\nScenario 4: throw keyword");
        try {
            throw new ArithmeticException("Manually thrown arithmetic exception");
        } catch (ArithmeticException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
