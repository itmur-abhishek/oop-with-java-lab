/*
 * Question: Write programs to: (1) perform String operations - palindrome check, word count, character
 * frequency; (2) compare String, StringBuffer and StringBuilder performance; (3) write student
 * records to a text file using BufferedWriter and read them back using BufferedReader; (4)
 * serialize a Student object to a file and deserialize it back.
 */
import java.io.*;
import java.util.*;

class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    int id; String name; int marks;
    Student(int id, String name, int marks) { this.id = id; this.name = name; this.marks = marks; }
    public String toString() { return id + "," + name + "," + marks; }
}
public class Exp6 {
    static boolean isPalindrome(String s) {
        String t = s.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
        int i = 0, j = t.length() - 1;
        while (i < j) if (t.charAt(i++) != t.charAt(j--)) return false;
        return true;
    }
    public static void main(String[] args) throws Exception {
        // (1) String operations
        String[] words = {"madam", "A man, a plan, a canal: Panama", "hello"};
        for (String w : words)
            System.out.println("\"" + w + "\" palindrome? " + isPalindrome(w));

        String text = "java is easy and java is powerful";
        String[] parts = text.trim().split("\\s+");
        System.out.println("\nText       : " + text);
        System.out.println("Word count : " + parts.length);

        int[] freq = new int[26];
        for (char c : text.toCharArray())
            if (c >= 'a' && c <= 'z') freq[c - 'a']++;
        System.out.print("Character frequency: ");
        for (int i = 0; i < 26; i++)
            if (freq[i] > 0) System.out.print((char) ('a' + i) + "=" + freq[i] + " ");
        System.out.println();

        // (2) String vs StringBuffer vs StringBuilder
        int n = 50000;

        long t1 = System.nanoTime();
        String s = "";
        for (int i = 0; i < n; i++) s += "a";
        long t2 = System.nanoTime();
        StringBuffer sf = new StringBuffer();
        for (int i = 0; i < n; i++) sf.append("a");
        long t3 = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("a");
        long t4 = System.nanoTime();
        System.out.println("\nAppending 'a' " + n + " times");
        System.out.println("String         : " + (t2 - t1) / 1000000 + " ms");
        System.out.println("StringBuffer   : " + (t3 - t2) / 1000000.0 + " ms");
        System.out.println("StringBuilder : " + (t4 - t3) / 1000000.0 + " ms");

        // (3) BufferedWriter / BufferedReader
        List<Student> list = List.of(new Student(1, "Abhishek", 88), new Student(2, "Rahul", 74), new Student(3, "Priya", 91));
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.txt"))) {
            for (Student st : list) { bw.write(st.toString()); bw.newLine(); }
        }
        System.out.println("\nRecords read back from students.txt:");
        try (BufferedReader br = new BufferedReader(new FileReader("students.txt"))) {
            String line;
            while ((line = br.readLine()) != null) System.out.println(" " + line);
        }

        // (4) Serialization
        Student st = new Student(4, "Neha", 79);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("student.ser"))) {
            oos.writeObject(st);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("student.ser"))) {
            Student d = (Student) ois.readObject();
            System.out.println("\nDeserialized object: id=" + d.id + ", name=" + d.name + ", marks=" + d.marks);
        }
    }
}
