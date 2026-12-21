package DBOperations;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class makeConnection {

    static String pass = "";
    static String username = "root";
    static String url = "jdbc:mysql://127.0.0.1:3306/BlogSpace";

    public static Connection createConnection() throws SQLException {
        Connection con = DriverManager.getConnection(url, username, pass);
//        System.out.println("Connected!"+ con.getCatalog());
        return con;
    }
}
