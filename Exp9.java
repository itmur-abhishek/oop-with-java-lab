/*
 * Question: Connect a Java application to MySQL. Create a student table and implement full CRUD using: (1)
 * Statement for simple queries; (2) PreparedStatement for parameterized insert and update; (3)
 * batch processing to insert 10 records at once; (4) transaction management - transfer marks
 * between records with commit and rollback on failure. Display results using ResultSet.
 */
import java.sql.*;

public class Exp9 {
    // For MySQL use: jdbc:mysql://localhost:3306/college (user root) and add mysql-connector-j.jar
    static final String URL = System.getProperty("db.url", "jdbc:mysql://localhost:3306/college");
    static final String USER = System.getProperty("db.user", "root");
    static final String PASS = System.getProperty("db.pass", "root");

    static void show(Connection con, String title) throws SQLException {
        System.out.println(title);
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, marks FROM student ORDER BY id")) {
            while (rs.next())
                System.out.printf(" %-3d %-10s %d%n", rs.getInt("id"), rs.getString("name"), rs.getInt("marks"));
        }
    }
    public static void main(String[] args) throws Exception {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.println("Connected to database");
            Statement st = con.createStatement();
            try { st.executeUpdate("DROP TABLE student"); } catch (SQLException e) { }
            st.executeUpdate("CREATE TABLE student (id INT PRIMARY KEY, name VARCHAR(50), marks INT)");
            System.out.println("Table 'student' created");

            // (1) Statement - simple queries
            st.executeUpdate("INSERT INTO student VALUES (1, 'Abhishek', 88)");
            st.executeUpdate("INSERT INTO student VALUES (2, 'Rahul', 54)");
            show(con, "\n(1) After Statement inserts:");

            // (2) PreparedStatement - parameterized insert and update

              PreparedStatement ins = con.prepareStatement("INSERT INTO student VALUES (?, ?, ?)");
              ins.setInt(1, 3); ins.setString(2, "Priya"); ins.setInt(3, 91); ins.executeUpdate();
              PreparedStatement upd = con.prepareStatement("UPDATE student SET marks = ? WHERE id = ?");
              upd.setInt(1, 60); upd.setInt(2, 2); upd.executeUpdate();
              show(con, "\n(2) After PreparedStatement insert and update (Rahul 54 -> 60):");

            // (3) Batch processing - insert 10 records at once
            PreparedStatement batch = con.prepareStatement("INSERT INTO student VALUES (?, ?, ?)");
            String[] names = {"Neha","Karan","Sneha","Amit","Pooja","Vikas","Anjali","Rohit","Meena","Sagar"};
            for (int i = 0; i < 10; i++) {
                batch.setInt(1, 10 + i); batch.setString(2, names[i]); batch.setInt(3, 50 + i * 4);
                batch.addBatch();
            }
            int[] res = batch.executeBatch();
            System.out.println("\n(3) Batch executed, rows inserted = " + res.length);

              // (4) Transaction - transfer marks with commit / rollback
              con.setAutoCommit(false);
              transfer(con, 3, 1, 5);                      // valid transfer
              transfer(con, 2, 1, 500);                    // fails -> rollback
              con.setAutoCommit(true);
              show(con, "\nFinal records (ResultSet):");

              // Delete
              st.executeUpdate("DELETE FROM student WHERE id >= 10");
              show(con, "\nAfter DELETE of ids >= 10:");
        }
    }
    static void transfer(Connection con, int from, int to, int m) throws SQLException {
        try {
            PreparedStatement p1 = con.prepareStatement("UPDATE student SET marks = marks - ? WHERE id = ?");
            p1.setInt(1, m); p1.setInt(2, from); p1.executeUpdate();
            PreparedStatement p2 = con.prepareStatement("UPDATE student SET marks = marks + ? WHERE id = ?");
            p2.setInt(1, m); p2.setInt(2, to); p2.executeUpdate();
            PreparedStatement chk = con.prepareStatement("SELECT marks FROM student WHERE id = ?");
            chk.setInt(1, from);
            ResultSet rs = chk.executeQuery(); rs.next();
            if (rs.getInt(1) < 0) throw new SQLException("Marks cannot be negative");
            con.commit();
            System.out.println("\n(4) Transfer of " + m + " marks from id " + from + " to id " + to + ": COMMITTED");
        } catch (SQLException e) {
            con.rollback();
            System.out.println("\n(4) Transfer of " + m + " marks from id " + from + " to id " + to + " FAILED (" + e.getMessage() + "): ROLLED BACK");
        }
    }
}
