import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("    Welcome to the Apex Online Banking System    ");
        System.out.println("=================================================");

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Open a New Bank Account (Register)");
            System.out.println("2. Access Your Account (Login)");
            System.out.println("3. Exit Application");
            System.out.print("Please enter your choice (1-3): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume the leftover newline character

            switch (choice) {
                case 1:
                    System.out.println("\n🚀 Redirecting to Account Opening Portal...");
                    BankOperations.registerUser(scanner); // Registering doesn't need a session variable
                    break;
                    
                case 2:
                    System.out.println("\n🔐 Redirecting to Secure Login Portal...");
                    // 1. Try to log the user in and capture their account number
                    String activeAccount = BankOperations.loginUser(scanner);
                    
                    // 2. If login is successful, open the INNER Customer Dashboard!
                    if (activeAccount != null) {
                        boolean loggedIn = true;
                        while (loggedIn) {
                            System.out.println("\n=================================");
                            System.out.println("    🏦 APEX CUSTOMER DASHBOARD   ");
                            System.out.println("=================================");
                            System.out.println("Active Session Account: " + activeAccount);
                            System.out.println("1. Check Balance & Profile");
                            System.out.println("2. Deposit Funds");
                            System.out.println("3. Withdraw Cash");
                            System.out.println("4. Transfer Money");
                            System.out.println("5. View Mini-Statement"); // Brand new choice!
                            System.out.println("6. Secure Logout");
                            System.out.print("Select operational choice (1-6): ");
                            
                            int dashChoice = scanner.nextInt();
                            scanner.nextLine(); // clear newline
                            
                            switch (dashChoice) {
                                case 1:
                                    System.out.println("\n🔍 Fetching real-time balance metrics...");
                                    BankOperations.checkBalanceAndProfile(activeAccount); 
                                    break;
                                case 2:
                                    System.out.println("\n💵 Preparing secure cash vault for deposit...");
                                    BankOperations.depositFunds(activeAccount, scanner); 
                                    break;
                                case 3:
                                    System.out.println("\n🏧 Dispensing cash vault operations...");
                                    BankOperations.withdrawFunds(activeAccount, scanner); 
                                    break;
                                case 4:
                                    System.out.println("\n💸 Initializing wire transfer routing network...");
                                    BankOperations.transferFunds(activeAccount, scanner); 
                                    break;
                                case 5:
                                    System.out.println("\n📜 Compiling system transaction ledger...");
                                    BankOperations.viewMiniStatement(activeAccount); // Trigger history fetch!
                                    break;
                                case 6:
                                    System.out.println("\n🔒 Logging out safely. Session context destroyed.");
                                    loggedIn = false; 
                                    break;
                                default:
                                    System.out.println("❌ Invalid option. Try again.");
                            }
                        }
                    }
                    break;
                    
                case 3:
                    System.out.println("\nThank you for banking with Apex. Security session closed. Goodbye! 👋");
                    running = false;
                    break;
                    
                default:
                    System.out.println("❌ Invalid choice! Please select an option between 1 and 3.");
            }
        }
        scanner.close();
    }
}