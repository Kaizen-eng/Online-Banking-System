# Apex Online Banking System 🏦

A robust, transaction-secure core banking simulator engine built using **Java** and **MySQL (RDBMS)**. This application simulates real-world enterprise banking workflows, focusing on absolute data integrity, cryptographic security, and structural flow routing.

## 🚀 Enterprise Features Implemented
* **Relational Database Architecture:** Seamlessly maps customer registration models to secure account profiles utilizing Primary/Foreign key constraints via JDBC.
* **ACID Transaction Compliance:** Implements explicit transactional savepoints (`setAutoCommit(false)`, `commit()`, and `rollback()`) to eliminate partial data writes during fund transfers.
* **Cryptographic Security Gate:** Uses **SHA-256 password hashing** algorithms via Java's `MessageDigest` to encrypt and verify user credentials securely.
* **Transaction Ledger Audit Log:** Dynamically records financial actions (Deposits, Withdrawals, Transfers) with custom descriptions into a relational transaction history table.
* **Automated Physical File Generation:** Interacts with system I/O streams using `FileWriter` to automatically output structured `.txt` confirmation receipts on successful transactions.

## 🛠️ Technology Stack
* **Language:** Java (JDK 8+)
* **Database Management:** MySQL Server via XAMPP Control Panel
* **Driver Connectivity:** JDBC (`mysql-connector-j-9.7.0.jar`)
* **Development Environment:** Visual Studio Code

## 🗄️ Database Schema Design
The system relies on a three-tier relational schema structure:
1. `users` table: Tracks profile credentials and secure SHA-256 password hashes.
2. `accounts` table: Links unique 12-digit account strings to users with balance metrics.
3. `transactions` table: Tracks complete financial history and movement logs.

## 💻 How to Run the Project
1. Clone this repository to your local system.
2. Start the **Apache** and **MySQL** modules inside your **XAMPP Control Panel**.
3. Import the database layout structure into your local `phpMyAdmin`.
4. Add the `mysql-connector-j` driver file into your Java runtime dependencies path.
5. Compile and execute `App.java` to launch the console interactive dashboard dashboard.