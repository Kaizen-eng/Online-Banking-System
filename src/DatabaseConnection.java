import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DatabaseConnection {
    // The URL path to our local MySQL server and specific database
    private static final String URL = "jdbc:mysql://localhost:3306/online_banking_system";
    private static final String USERNAME = "root"; // Default XAMPP username
    private static final String PASSWORD = "";     // Default XAMPP password is empty

    // Add this method inside your existing DatabaseConnection class
    public static String hashPassword(String password) {
        try {
            // Initialize the SHA-256 cryptographic hashing engine
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
        
            // Compute the byte array hash of our input password string
            byte[] encodedHash = digest.digest(password.getBytes());
        
            // Convert the byte array into a readable 64-character hexadecimal string
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString(); // Return the secure scrambled string
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("❌ Critical Error: Hashing algorithm not found!", e);
        }
    }
    
    // Method to establish and return a connection object
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Attempt to establish the database handshake
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("🎉 Database Connection Successful! The bridge is secure.");
        } catch (SQLException e) {
            System.out.println("❌ Connection Failed! Double check if XAMPP MySQL is turned on.");
            e.printStackTrace();
        }
        return connection;
    }

    // A quick main method inside this file just to test it right now
    public static void main(String[] args) {
        getConnection();
    }
}