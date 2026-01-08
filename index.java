package library_project;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class LibraryManagement {
    private static final String URL = "jdbc:mysql://localhost:3306/librarydb";
    private static final String USER = "root";
    private static final String PASSWORD = "Divyasri@999"; // change as per your MySQL

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            while (true) {
                System.out.println("\n===== Library Management Menu =====");
                System.out.println("1. View all books");
                System.out.println("2. Add a book");
                System.out.println("3. Update book stock");
                System.out.println("4. Delete a book");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        viewBooks(con);
                        break;
                    case 2:
                        System.out.print("Enter title: ");
                        String title = sc.nextLine();
                        System.out.print("Enter author: ");
                        String author = sc.nextLine();
                        System.out.print("Enter available count: ");
                        int count = sc.nextInt();
                        addBook(con, title, author, count);
                        break;
                    case 3:
                        System.out.print("Enter book ID to update: ");
                        int idToUpdate = sc.nextInt();
                        System.out.print("Enter new available count: ");
                        int newCount = sc.nextInt();
                        updateBookStock(con, idToUpdate, newCount);
                        break;
                    case 4:
                        System.out.print("Enter book ID to delete: ");
                        int idToDelete = sc.nextInt();
                        deleteBook(con, idToDelete);
                        break;
                    case 5:
                        System.out.println("Exiting... Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        sc.close();
    }

    private static void viewBooks(Connection con) throws SQLException {
        String sql = "SELECT * FROM book";
        try (Statement st = con.createStatement(); 
        		ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID\tTitle\t\t\tAuthor\t\t\tAvailable Count");
            System.out.println("---------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%d\t%-20s%-20s%d\n",
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("available_count"));
            }
        }
    }

    private static void addBook(Connection con, String title, String author, int count) throws SQLException {
        String sql = "INSERT INTO book (title, author, available_count) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, count);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book added successfully!" : "Failed to add book.");
        }
    }

    private static void updateBookStock(Connection con, int id, int newCount) throws SQLException {
        String sql = "UPDATE book SET available_count = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newCount);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book stock updated successfully!" : "Book not found.");
        }
    }

    private static void deleteBook(Connection con, int id) throws SQLException {
        String sql = "DELETE FROM book WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book deleted successfully!" : "Book not found.");
        }
    }
}
