# Bank Management System Mini Project

A complete, robust, and full-featured desktop application built using **Core Java**, **Java Swing**, **JDBC**, and **MySQL**. Designed for Engineering (B.Tech / MCA / BE) Mini Projects.

---

## 📁 Project Structure

```
BankManagementSystem/
│
├── src/
│   ├── Main.java                        # Application Entry Point
│   ├── database/
│   │   └── DBConnection.java            # Database Connection Configuration
│   ├── model/
│   │   ├── Customer.java                # Customer POJO
│   │   ├── Account.java                 # Account POJO
│   │   └── Transaction.java             # Transaction Log POJO
│   ├── dao/
│   │   ├── CustomerDAO.java             # Data Access Object for Customers
│   │   ├── AccountDAO.java              # Data Access Object for Accounts
│   │   └── TransactionDAO.java          # Data Access Object for Transactions
│   ├── service/
│   │   └── BankService.java             # Core Business Logic & Transaction Mgmt
│   └── ui/
│       ├── LoginFrame.java              # Admin Login Window
│       ├── DashboardFrame.java          # Main System Dashboard
│       ├── CustomerFrame.java           # Customer CRUD Management Screen
│       ├── AccountFrame.java            # Account Opening & Listing Screen
│       ├── DepositFrame.java            # Money Deposit Screen
│       ├── WithdrawFrame.java           # Cash Withdrawal Screen
│       ├── TransferFrame.java           # Money Transfer (Commit/Rollback) Screen
│       └── TransactionFrame.java        # Audit Logs Screen
│
├── database/
│   └── bank_management.sql             # Full MySQL Schema & Seed Data Script
│
└── README.md                            # Documentation & Setup Guide
```

---

## 🔑 Default Login Credentials

- **Username:** `admin`
- **Password:** `admin123`

---

## 🛠️ Step-by-Step Setup & Execution Guide

### 1. Create MySQL Database & Run SQL Script

1. Open your MySQL Client (MySQL Workbench, phpMyAdmin, or MySQL Command Line Client).
2. Connect to your local MySQL Server.
3. Run the SQL script provided in `database/bank_management.sql`:
   - **Command Line:**
     ```bash
     mysql -u root -p < database/bank_management.sql
     ```
   - **MySQL Workbench:** Open `database/bank_management.sql` file and execute all statements.
4. Verify that the database `bank_management` and the 4 tables (`users`, `customers`, `accounts`, `transactions`) are created.

---

### 2. Configure Database Credentials in Java

Open `src/database/DBConnection.java` and update your local MySQL connection details:

```java
private static final String HOST = "localhost";
private static final String PORT = "3306";
private static final String DB_NAME = "bank_management";

// Update with your MySQL credentials
private static final String USERNAME = "root";
private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";
```

---

### 3. Add MySQL Connector/J Jar to Project

To enable JDBC connectivity to MySQL:

1. Download **MySQL Connector/J** (version 8.0.x or 8.3.x / 9.x) from the official website:
   [https://dev.mysql.com/downloads/connector/j/](https://dev.mysql.com/downloads/connector/j/) or Maven Central repository (`mysql-connector-j-8.x.x.jar`).
2. Add the `.jar` file to your IDE dependencies:
   - **IntelliJ IDEA:**
     - Go to `File` -> `Project Structure...` -> `Modules` -> `Dependencies`.
     - Click the `+` icon -> `JARs or Directories...`.
     - Select your downloaded `mysql-connector-j-x.x.x.jar` file and click **Apply** / **OK**.
   - **Eclipse:**
     - Right-click project -> `Build Path` -> `Add External Archives...`.
     - Select the `mysql-connector-j-x.x.x.jar` file.

---

### 4. Opening and Running the Project in IntelliJ IDEA

1. Open **IntelliJ IDEA**.
2. Click **Open** and select the `BankManagementSystem` directory.
3. Set the project SDK:
   - Go to `File` -> `Project Structure` -> `Project`.
   - Ensure a Java JDK (version 17 or higher recommended) is selected.
4. Navigate to `src/Main.java` in the Project Explorer tree.
5. Right-click `Main.java` and click **Run 'Main.main()'**.

---

### 5. Running from Command Line (Terminal / Command Prompt)

```bash
# Navigate into project directory
cd BankManagementSystem

# Compile Java files with MySQL Connector Jar in classpath (Windows syntax example)
javac -cp "libs/mysql-connector-j-8.3.0.jar;src" -d bin src/Main.java src/database/*.java src/model/*.java src/dao/*.java src/service/*.java src/ui/*.java

# Run Application
java -cp "libs/mysql-connector-j-8.3.0.jar;bin" Main
```

---

## ⚡ Features Overview

1. **User Authentication:** Login validation using MySQL `users` table.
2. **Customer Management:** Full CRUD (Add, View, Edit, Delete, Search) for customer personal details and ID proofs (Aadhar/PAN).
3. **Account Management:** Open Savings/Current accounts with auto-generated unique account numbers (e.g. `ACC1001`) and customer binding.
4. **Transactions & Audit:**
   - **Deposit:** Increase balance and record deposit log.
   - **Withdrawal:** Safety checks preventing overdraft or negative withdrawals.
   - **Transfer:** Atomic DB transaction using JDBC `setAutoCommit(false)`, `commit()`, and `rollback()` handling.
5. **Dashboard:** Interactive Java Swing Dashboard displaying live Customer and Account count metrics.

---

## ❓ Common Errors & Troubleshooting

| Error | Cause | Solution |
| :--- | :--- | :--- |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | MySQL Connector JAR is not added to classpath. | Follow Step 3 above to add `mysql-connector-j-x.x.x.jar` to IDE dependencies. |
| `SQLException: Access denied for user 'root'@'localhost'` | Incorrect MySQL password in `DBConnection.java`. | Open `src/database/DBConnection.java` and update `PASSWORD` variable. |
| `SQLException: Unknown database 'bank_management'` | Database was not created before running Java code. | Execute `database/bank_management.sql` script in MySQL. |
| `CommunicationsException: Communications link failure` | MySQL Server is not running. | Start your MySQL Service (via Services.msc, XAMPP, or MySQL Workbench). |
| `Insufficient balance error` | Account balance is less than requested withdrawal/transfer amount. | Deposit funds into the account first before attempting withdrawal or transfer. |
