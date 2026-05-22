package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class db {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=QLDiem;encrypt=false;trustServerCertificate=true";
    public static Connection getConnection(String user, String pass) throws SQLException {
        return DriverManager.getConnection(URL, user, pass);
    }

    public static Connection getConnection() throws SQLException {
        String defaultUser = "user";
        String defaultPass = "Pass123!";
        return DriverManager.getConnection(URL, defaultUser, defaultPass);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection("user", "Pass123!")) {
            if (conn != null) {
                System.out.println("Kết nối SQL Server thành công!");
                System.out.println("Current DB: " + conn.getCatalog());
            }
        } catch (SQLException e) {
            System.out.println("Kết nối thất bại!");
            e.printStackTrace();
        }
    }
}

/**
Run from project root:
rm -rf out && mkdir out

javac -encoding UTF-8 -d out -cp .:lib/mssql-jdbc-13.4.0.jre11.jar \
ui/admin/*.java ui/gv/*.java ui/hs/*.java \
database/*.java dao/*.java model/*.java service/*.java ui/loginui.java
java -cp out:lib/mssql-jdbc-13.4.0.jre11.jar ui.loginui
 */
