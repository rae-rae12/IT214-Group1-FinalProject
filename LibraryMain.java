import java.sql.Connection;
import java.sql.SQLException;
public class LibraryMain {
<<<<<<< HEAD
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
=======
    public static void main(String[] args) {
        Library library = new Library();

        // Adding books to the library
        library.addBook(new Book("The Great Gatsby", "F. Scott Fitzgerald", "9780743273565"));
        library.addBook(new Book("To Kill a Mockingbird", "Harper Lee", "9780061120084"));
        library.addBook(new Book("1984", "George Orwell", "9780451524935"));

        // Displaying all books in the library
        System.out.println("Books in the library:");
        for (Book book : library.getAllBooks()) {
            System.out.println(book);
        }

        // Searching for a book by title
        String searchTitle = "1984";
        Book foundBook = library.findBookByTitle(searchTitle);
        if (foundBook != null) {
            System.out.println("\nFound book: " + foundBook);
        } else {
            System.out.println("\nBook with title '" + searchTitle + "' not found.");
            //lance gwapo
        }
    }
}
  
>>>>>>> 641857c17a306420ae2db4bbd8dd7f3ef85a1e06
