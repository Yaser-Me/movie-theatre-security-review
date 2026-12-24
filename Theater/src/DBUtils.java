import java.sql.*;

public class DBUtils {
    private static String url = "jdbc:mysql://localhost:3306/theater";
    // the username and password come from environment variables, so they are not saved in the code
    private static String appUsername = System.getenv("DB_USER");
    private static String appPassword = System.getenv("DB_PASSWORD");

    public static Connection establishConnection() {
        Connection con = null;
        if (appUsername == null || appPassword == null) {
            System.out.println("DB_USER and DB_PASSWORD are not set, check the README");
            return null;
        }
        try {
            con = DriverManager.getConnection(url, appUsername, appPassword);
            System.out.println("Connection Successful");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return con;
    }

    public static void closeConnection(Connection con, Statement stmt) {
        try {
            if (stmt != null) {
                stmt.close();
            }
            if (con != null) {
                con.close();
            }
            System.out.println("Connection is closed");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}