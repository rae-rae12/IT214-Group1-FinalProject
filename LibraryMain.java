<<<<<<< HEAD

public class LibraryMain {
    public static void main(String[] args) {
           
}
}
  
=======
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
>>>>>>> a4a37ab9019f57f5b4f41f822e4c547c598e9376
