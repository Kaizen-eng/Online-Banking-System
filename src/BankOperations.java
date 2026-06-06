import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;

public class BankOperations {

    // Method to handle the entire user registration and account creation flow
    public static void registerUser(Scanner scanner) {
        System.out.println("\n--- 📝 ACCOUNT OPENING PORTAL ---");
        System.out.print("Enter full username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter email address: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine();
        
        System.out.print("Create a secure password: ");
        String password = scanner.nextLine(); 

        System.out.print("Select Account Type (1 for Savings, 2 for Checking): ");
        int typeChoice = scanner.nextInt();
        scanner.nextLine(); // clear newline
        String accountType = (typeChoice == 2) ? "Checking" : "Savings";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("❌ Database offline. Registration aborted.");
                return;
            }

            conn.setAutoCommit(false);

            // STEP 1: Insert the new user into the 'users' table
            String userSQL = "INSERT INTO users (username, password_hash, email, phone_number) VALUES (?, ?, ?, ?)";
            PreparedStatement userStmt = conn.prepareStatement(userSQL, PreparedStatement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, username);
            
            // Feature 1: Scramble password with SHA-256 before storing
            String hashedPwd = DatabaseConnection.hashPassword(password);
            userStmt.setString(2, hashedPwd);
            userStmt.setString(3, email);
            userStmt.setString(4, phone);
            userStmt.executeUpdate();

            ResultSet generatedKeys = userStmt.getGeneratedKeys();
            int userId = -1;
            if (generatedKeys.next()) {
                userId = generatedKeys.getInt(1);
            }

            // STEP 2: Generate a unique 12-digit account number and insert into 'accounts' table
            String accountNumber = generateAccountNumber();
            String accountSQL = "INSERT INTO accounts (account_number, user_id, account_type, balance) VALUES (?, ?, ?, ?)";
            PreparedStatement accountStmt = conn.prepareStatement(accountSQL);
            accountStmt.setString(1, accountNumber);
            accountStmt.setInt(2, userId);
            accountStmt.setString(3, accountType);
            accountStmt.setDouble(4, 0.00); 
            accountStmt.executeUpdate();

            conn.commit();
            
            System.out.println("\n🎉 Account created successfully!");
            System.out.println("💳 Your Unique 12-Digit Account Number is: " + accountNumber);
            System.out.println("Keep it safe! Use your username and password to log in.");

        } catch (SQLException e) {
            System.out.println("❌ Registration failed due to a database error. Rolling back changes...");
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        }
    }

    // Method to handle user login and verification
    public static String loginUser(Scanner scanner) {
        System.out.println("\n--- 🔐 SECURE LOGIN PORTAL ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            System.out.println("❌ Database connection offline.");
            return null;
        }

        String loginSQL = "SELECT a.account_number FROM users u " +
                          "INNER JOIN accounts a ON u.user_id = a.user_id " +
                          "WHERE u.username = ? AND u.password_hash = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(loginSQL);
            stmt.setString(1, username);
            
            // Feature 1: Hash input password to match database scrambled hash value
            String hashedAttempt = DatabaseConnection.hashPassword(password);
            stmt.setString(2, hashedAttempt);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String loggedInAccount = rs.getString("account_number");
                System.out.println("\n🎉 Login Successful! Welcome back, " + username + ".");
                return loggedInAccount; 
            } else {
                System.out.println("❌ Invalid Username or Password! Access Denied.");
                return null;
            }
        } catch (SQLException e) {
            System.out.println("❌ Login error occurred.");
            e.printStackTrace();
            return null;
        }
    }    

    // Method to fetch and print the account balance and status details
    public static void checkBalanceAndProfile(String accountNumber) {
        System.out.println("\n--- 🔍 ACCOUNT METRICS & PROFILE ---");
        
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            System.out.println("❌ System offline. Unable to fetch balance details.");
            return;
        }

        String querySQL = "SELECT account_type, balance, account_status FROM accounts WHERE account_number = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(querySQL);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String type = rs.getString("account_type");
                double balance = rs.getDouble("balance");
                String status = rs.getString("account_status");

                System.out.println("💳 Account Number : " + accountNumber);
                System.out.println("💼 Account Type   : " + type);
                System.out.println("💰 Current Balance : ₹" + String.format("%.2f", balance));
                System.out.println("🛡️ Account Status  : " + status);
            } else {
                System.out.println("❌ System Error: Account records not found.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database processing error occurred.");
            e.printStackTrace();
        }
    }

    // Helper method to generate a completely random 12-digit account number string
    private static String generateAccountNumber() {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append(rand.nextInt(9) + 1);
        for (int i = 0; i < 11; i++) {
            sb.append(rand.nextInt(10));
        }
        return sb.toString();
    }

    // Method to handle cash deposits safely
    public static void depositFunds(String accountNumber, Scanner scanner) {
        System.out.println("\n--- 💵 CASH DEPOSIT PORTAL ---");
        System.out.print("Enter amount to deposit (₹): ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // clear newline character

        if (amount <= 0) {
            System.out.println("❌ Invalid amount! Deposit must be greater than zero.");
            return;
        }

        // Feature 2: Prompt user for a custom remark entry
        System.out.print("Enter a remark for this deposit (e.g., Salary, Cash savings): ");
        String remark = scanner.nextLine();

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return;

            conn.setAutoCommit(false);

            String balanceSQL = "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE"; 
            PreparedStatement balanceStmt = conn.prepareStatement(balanceSQL);
            balanceStmt.setString(1, accountNumber);
            ResultSet rs = balanceStmt.executeQuery();

            double currentBalance = 0;
            if (rs.next()) {
                currentBalance = rs.getDouble("balance");
            }

            double newBalance = currentBalance + amount;

            String updateSQL = "UPDATE accounts SET balance = ? WHERE account_number = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
            updateStmt.setDouble(1, newBalance);
            updateStmt.setString(2, accountNumber);
            updateStmt.executeUpdate();

            // Feature 3 Upgrade: Added PreparedStatement.RETURN_GENERATED_KEYS to capture the transaction record ID!
            String transactionSQL = "INSERT INTO transactions (source_account, transaction_type, amount, balance_after_transaction, description) VALUES (?, 'Deposit', ?, ?, ?)";
            PreparedStatement transStmt = conn.prepareStatement(transactionSQL, PreparedStatement.RETURN_GENERATED_KEYS);
            transStmt.setString(1, accountNumber);
            transStmt.setDouble(2, amount);
            transStmt.setDouble(3, newBalance);
            transStmt.setString(4, remark); 
            transStmt.executeUpdate();

            // Retrieve the unique transaction ID assigned by MySQL
            ResultSet transKeys = transStmt.getGeneratedKeys();
            int txnId = -1;
            if (transKeys.next()) {
                txnId = transKeys.getInt(1);
            }

            conn.commit();
            System.out.println("🎉 Success! ₹" + String.format("%.2f", amount) + " successfully deposited into your vault.");

            // Feature 3: Automatically print out a physical receipt file on disk
            generatePhysicalReceipt(txnId, accountNumber, "DEPOSIT", amount, newBalance, remark);

        } catch (SQLException e) {
            System.out.println("❌ Deposit system error. Transaction aborted.");
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        }
    }

    // Method to handle cash withdrawals with safety checks
    public static void withdrawFunds(String accountNumber, Scanner scanner) {
        System.out.println("\n--- 🏧 CASH WITHDRAWAL PORTAL ---");
        System.out.print("Enter amount to withdraw (₹): ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // clear newline

        if (amount <= 0) {
            System.out.println("❌ Invalid amount! Withdrawal must be greater than zero.");
            return;
        }

        // Feature 2: Prompt user for a custom remark entry
        System.out.print("Enter a remark for this withdrawal (e.g., Food, Shopping): ");
        String remark = scanner.nextLine();

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return;

            conn.setAutoCommit(false);

            String balanceSQL = "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE";
            PreparedStatement balanceStmt = conn.prepareStatement(balanceSQL);
            balanceStmt.setString(1, accountNumber);
            ResultSet rs = balanceStmt.executeQuery();

            double currentBalance = 0;
            if (rs.next()) {
                currentBalance = rs.getDouble("balance");
            }

            if (amount > currentBalance) {
                System.out.println("❌ Transaction Declined! Insufficient funds.");
                System.out.println("Current Available Balance: ₹" + String.format("%.2f", currentBalance));
                conn.rollback(); 
                return;
            }

            double newBalance = currentBalance - amount;

            String updateSQL = "UPDATE accounts SET balance = ? WHERE account_number = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
            updateStmt.setDouble(1, newBalance);
            updateStmt.setString(2, accountNumber);
            updateStmt.executeUpdate();

            // Feature 3 Upgrade: Request auto-generated keys to capture withdrawal row index
            String transactionSQL = "INSERT INTO transactions (source_account, transaction_type, amount, balance_after_transaction, description) VALUES (?, 'Withdrawal', ?, ?, ?)";
            PreparedStatement transStmt = conn.prepareStatement(transactionSQL, PreparedStatement.RETURN_GENERATED_KEYS);
            transStmt.setString(1, accountNumber);
            transStmt.setDouble(2, amount);
            transStmt.setDouble(3, newBalance);
            transStmt.setString(4, remark);
            transStmt.executeUpdate();

            ResultSet transKeys = transStmt.getGeneratedKeys();
            int txnId = -1;
            if (transKeys.next()) {
                txnId = transKeys.getInt(1);
            }

            conn.commit();
            System.out.println("🎉 Success! ₹" + String.format("%.2f", amount) + " dispensed. Please collect your cash.");

            // Feature 3: Automatically drop a file log on withdrawal success
            generatePhysicalReceipt(txnId, accountNumber, "WITHDRAWAL", amount, newBalance, remark);

        } catch (SQLException e) {
            System.out.println("❌ Withdrawal system error. Transaction aborted.");
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        }
    }

    // Method to handle peer-to-peer fund transfers securely
    public static void transferFunds(String sourceAccount, Scanner scanner) {
        System.out.println("\n--- 💸 SECURE WIRE TRANSFER PORTAL ---");
        System.out.print("Enter Target 12-Digit Account Number: ");
        String destinationAccount = scanner.nextLine();

        if (sourceAccount.equals(destinationAccount)) {
            System.out.println("❌ Operational Error: Cannot transfer funds to your own account.");
            return;
        }

        System.out.print("Enter amount to transfer (₹): ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // clear newline

        if (amount <= 0) {
            System.out.println("❌ Invalid amount! Transfer must be greater than zero.");
            return;
        }

        // Feature 2: Prompt user for a custom remark entry
        System.out.print("Enter a transfer remark (e.g., Treat, Room Rent): ");
        String remark = scanner.nextLine();

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return;

            conn.setAutoCommit(false);

            String destCheckSQL = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement destCheckStmt = conn.prepareStatement(destCheckSQL);
            destCheckStmt.setString(1, destinationAccount);
            ResultSet rsDest = destCheckStmt.executeQuery();

            if (!rsDest.next()) {
                System.out.println("❌ Transfer Declined: Target account number not found.");
                conn.rollback();
                return;
            }
            double destCurrentBalance = rsDest.getDouble("balance");

            String sourceCheckSQL = "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE";
            PreparedStatement sourceCheckStmt = conn.prepareStatement(sourceCheckSQL);
            sourceCheckStmt.setString(1, sourceAccount);
            ResultSet rsSource = sourceCheckStmt.executeQuery();

            double sourceCurrentBalance = 0;
            if (rsSource.next()) {
                sourceCurrentBalance = rsSource.getDouble("balance");
            }

            if (amount > sourceCurrentBalance) {
                System.out.println("❌ Transfer Declined: Insufficient available funds.");
                conn.rollback();
                return;
            }

            double sourceNewBalance = sourceCurrentBalance - amount;
            String debitSQL = "UPDATE accounts SET balance = ? WHERE account_number = ?";
            PreparedStatement debitStmt = conn.prepareStatement(debitSQL);
            debitStmt.setDouble(1, sourceNewBalance);
            debitStmt.setString(2, sourceAccount);
            debitStmt.executeUpdate();

            double destNewBalance = destCurrentBalance + amount;
            String creditSQL = "UPDATE accounts SET balance = ? WHERE account_number = ?";
            PreparedStatement creditStmt = conn.prepareStatement(creditSQL);
            creditStmt.setDouble(1, destNewBalance);
            creditStmt.setString(2, destinationAccount);
            creditStmt.executeUpdate();

            // Feature 3 Upgrade: Request auto-generated keys to capture wire log indices
            String transactionSQL = "INSERT INTO transactions (source_account, destination_account, transaction_type, amount, balance_after_transaction, description) VALUES (?, ?, 'Transfer', ?, ?, ?)";
            PreparedStatement transStmt = conn.prepareStatement(transactionSQL, PreparedStatement.RETURN_GENERATED_KEYS);
            transStmt.setString(1, sourceAccount);
            transStmt.setString(2, destinationAccount);
            transStmt.setDouble(3, amount);
            transStmt.setDouble(4, sourceNewBalance); 
            transStmt.setString(5, remark);
            transStmt.executeUpdate();

            ResultSet transKeys = transStmt.getGeneratedKeys();
            int txnId = -1;
            if (transKeys.next()) {
                txnId = transKeys.getInt(1);
            }

            conn.commit();
            System.out.println("🎉 Wire Transfer Successful! ₹" + String.format("%.2f", amount) + " sent to account: " + destinationAccount);

            // Feature 3: Output a permanent text confirmation receipt for the transfer
            generatePhysicalReceipt(txnId, sourceAccount, "TRANSFER TO " + destinationAccount, amount, sourceNewBalance, remark);

        } catch (SQLException e) {
            System.out.println("❌ Critical Transaction Error. Transfer rolled back safely.");
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        }
    }

    // Method to fetch and display the transaction history for an account
    public static void viewMiniStatement(String accountNumber) {
        System.out.println("\n--- 📜 PERSONAL MINI-STATEMENT ---");
        System.out.printf("%-6s | %-12s | %-12s | %-12s | %-10s | %-15s | %s\n", 
            "ID", "Source", "Destination", "Type", "Amount", "Post-Balance", "Remarks");
        System.out.println("------------------------------------------------------------------------------------------------------");

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        String statementSQL = "SELECT transaction_id, source_account, destination_account, " +
                             "transaction_type, amount, balance_after_transaction, description " +
                             "FROM transactions WHERE source_account = ? OR destination_account = ? " +
                             "ORDER BY timestamp DESC";

        try {
            PreparedStatement stmt = conn.prepareStatement(statementSQL);
            stmt.setString(1, accountNumber);
            stmt.setString(2, accountNumber);
            ResultSet rs = stmt.executeQuery();

            boolean hasTransactions = false;
            while (rs.next()) {
                hasTransactions = true;
                int id = rs.getInt("transaction_id");
                String source = rs.getString("source_account");
                String dest = rs.getString("destination_account");
                String type = rs.getString("transaction_type");
                double amt = rs.getDouble("amount");
                double postBal = rs.getDouble("balance_after_transaction");
                
                String description = rs.getString("description");

                if (source == null) source = "N/A";
                if (dest == null) dest = "N/A";
                if (description == null) description = "None"; 

                System.out.printf("%-6d | %-12s | %-12s | %-12s | ₹%-9.2f | ₹%-14.2f | %s\n", 
                    id, source, dest, type, amt, postBal, description);
            }

            if (!hasTransactions) {
                System.out.println("ℹ️ No transaction history found for this account.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error compiling statement history.");
            e.printStackTrace();
        }
    }

    // Feature 3 Core: Private file writing method running on hard disk IO loops
    private static void generatePhysicalReceipt(int transactionId, String account, String type, double amount, double postBalance, String remark) {
        String filename = "receipt_txn_" + transactionId + ".txt";

        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("====================================================\n");
            writer.write("          APEX ONLINE BANKING CORPORATION           \n");
            writer.write("               OFFICIAL TRANSACTION RECORD          \n");
            writer.write("====================================================\n\n");
            writer.write(" Transaction Reference ID : TXN-" + transactionId + "\n");
            writer.write(" Account Number Context   : " + account + "\n");
            writer.write(" Operational Action Type  : " + type + "\n");
            writer.write(" Transaction Value Amount : ₹" + String.format("%.2f", amount) + "\n");
            writer.write(" Resulting Ledger Balance : ₹" + String.format("%.2f", postBalance) + "\n");
            writer.write(" Associated Customer Memo : " + remark + "\n\n");
            writer.write("----------------------------------------------------\n");
            writer.write(" Stamp: SECURE AUTOMATED BACKEND TRANSACTION ENGINE\n");
            writer.write(" Thank you for banking with Apex. Keep this safe!   \n");
            writer.write("====================================================\n");
            
            System.out.println("📄 Physical document generated safely: " + filename);
        } catch (IOException e) {
            System.out.println("⚠️ Warning: System was unable to write physical receipt file.");
            e.printStackTrace();
        }
    }
}
