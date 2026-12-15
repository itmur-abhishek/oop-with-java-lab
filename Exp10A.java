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
import com.zaxxer.hikari.*;
import java.sql.*;

public class Exp10A {
    static final String URL = System.getProperty("db.url", "jdbc:mysql://localhost:3306/college");
    static final String USER = System.getProperty("db.user", "root");
    static final String PASS = System.getProperty("db.pass", "root");
    static final boolean MYSQL = URL.startsWith("jdbc:mysql");

    // Helper used only when the embedded Derby database is used (Derby has no SQL procedure language)
    public static void getName(int id, String[] out) throws SQLException {
        try (Connection c = DriverManager.getConnection("jdbc:default:connection");
             PreparedStatement p = c.prepareStatement("SELECT name FROM student WHERE id = ?")) {
            p.setInt(1, id);
            ResultSet rs = p.executeQuery();
            if (rs.next()) out[0] = rs.getString(1);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("(1) JDBC driver types (conceptual comparison)");
        System.out.println(" Type 1 JDBC-ODBC bridge : needs ODBC driver on client; removed in Java 8; slowest");
        System.out.println(" Type 2 Native-API driver : uses DB client libraries on client; platform dependent");
        System.out.println(" Type 3 Network protocol : talks to a middleware server which talks to the DB");
        System.out.println(" Type 4 Thin (pure Java) : talks directly to the DB; used by MySQL Connector/J (recommended)");

        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            Statement st = con.createStatement();
            try { st.executeUpdate("DROP TABLE student"); } catch (SQLException e) { }
            st.executeUpdate("CREATE TABLE student (id INT PRIMARY KEY, name VARCHAR(50), marks INT, dept VARCHAR(20))");

            // CRUD using Statement
            System.out.println("\nCRUD using Statement");
            st.executeUpdate("INSERT INTO student VALUES (1, 'Abhishek', 88, 'CS')");
            st.executeUpdate("UPDATE student SET marks = 90 WHERE id = 1");
            System.out.println(" Inserted and updated student id 1");

            // CRUD using PreparedStatement
            System.out.println("\nCRUD using PreparedStatement");
            PreparedStatement ps = con.prepareStatement("INSERT INTO student VALUES (?, ?, ?, ?)");
            ps.setInt(1, 2); ps.setString(2, "Rahul"); ps.setInt(3, 54); ps.setString(4, "IT"); ps.executeUpdate();
            System.out.println(" Inserted student id 2");

            // CallableStatement
            System.out.println("\nCallableStatement (stored procedure get_student_name)");
            try { st.executeUpdate("DROP PROCEDURE get_student_name"); } catch (SQLException e) { }
            if (MYSQL)
                st.executeUpdate("CREATE PROCEDURE get_student_name(IN sid INT, OUT sname VARCHAR(50)) "
                               + "BEGIN SELECT name INTO sname FROM student WHERE id = sid; END");
            else
                st.executeUpdate("CREATE PROCEDURE get_student_name(IN sid INT, OUT sname VARCHAR(50)) "
                               + "PARAMETER STYLE JAVA LANGUAGE JAVA READS SQL DATA EXTERNAL NAME 'Exp10A.getName'");
            CallableStatement cs = con.prepareCall("{call get_student_name(?, ?)}");
            cs.setInt(1, 2);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.execute();
            System.out.println(" Name of student id 2 = " + cs.getString(2));

            // Batch insert of 10 records
            PreparedStatement batch = con.prepareStatement("INSERT INTO student VALUES (?, ?, ?, ?)");
            String[] names = {"Neha","Karan","Sneha","Amit","Pooja","Vikas","Anjali","Rohit","Meena","Sagar"};
            for (int i = 0; i < 10; i++) {
                batch.setInt(1, 10 + i); batch.setString(2, names[i]);
                batch.setInt(3, 40 + i * 5); batch.setString(4, i % 2 == 0 ? "CS" : "IT");
                batch.addBatch();
            }
            System.out.println("\nBatch insert, rows = " + batch.executeBatch().length);

            // ResultSet display
            System.out.println("\nResultSet display:");
            ResultSet rs = st.executeQuery("SELECT * FROM student ORDER BY id");
            while (rs.next())
                System.out.printf(" %-3d %-10s %-4d %s%n", rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4));

            // Transaction with commit, rollback and savepoint
            System.out.println("\nTransaction with savepoint");
            con.setAutoCommit(false);
            st.executeUpdate("UPDATE student SET marks = marks + 5 WHERE id = 1");
            Savepoint sp = con.setSavepoint("afterFirstUpdate");
            st.executeUpdate("UPDATE student SET marks = 0 WHERE id = 2");        // mistake
            con.rollback(sp);                                                     // undo only the mistake
            con.commit();
            con.setAutoCommit(true);
            rs = st.executeQuery("SELECT id, marks FROM student WHERE id IN (1, 2) ORDER BY id");
            while (rs.next()) System.out.println(" id " + rs.getInt(1) + " marks " + rs.getInt(2) + " (id 1 committed, id 2 rolled back to savepoint)");
        }

        // HikariCP connection pool
        System.out.println("\nHikariCP connection pool");
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(URL); cfg.setUsername(USER); cfg.setPassword(PASS);
        cfg.setMaximumPoolSize(5); cfg.setMinimumIdle(2); cfg.setPoolName("CollegePool");
        try (HikariDataSource ds = new HikariDataSource(cfg)) {
            for (int i = 1; i <= 3; i++) {
                try (Connection c = ds.getConnection();
                     ResultSet r = c.createStatement().executeQuery("SELECT COUNT(*) FROM student")) {
                    r.next();
                    System.out.println(" Pooled connection " + i + ": total students = " + r.getInt(1));
                }
            }
            System.out.println(" Pool name = " + ds.getPoolName() + ", max pool size = " + ds.getMaximumPoolSize());
        }
    }
}
