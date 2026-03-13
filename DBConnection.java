import java.sql.*;

public class DBConnection {

    public static Connection getConnection() throws Exception {

        Class.forName("com.mysql.cj.jdbc.Driver");
        
        String url = "jdbc:mysql://localhost:3306/swingproject";
        String user = "root";
        String pass = "Tapasya123@";   // change to your password

        return DriverManager.getConnection(url,user,pass);
    }
}