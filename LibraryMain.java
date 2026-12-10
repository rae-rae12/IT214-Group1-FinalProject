import java.sql.Connection;
import java.sql.SQLException;
public class LibraryMain {
 public static void main(String[] args) {
 try (Connection conn =
 DBConnection.getConnection()) {    
 System.out.println(
 "Database Connected Successfully!"
 );
 } catch (SQLException e) {
 System.out.println(
 "Connection Failed: " + e.getMessage()
 );
 }
 }
} 
