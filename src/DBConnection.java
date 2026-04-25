import java.sql.*;

public class DBConnection {

    static final String URL = "jdbc:mysql://localhost:3306/voting_system";
    static final String USER = "root";
    static final String PASSWORD = "Ankit.sql@2007";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}