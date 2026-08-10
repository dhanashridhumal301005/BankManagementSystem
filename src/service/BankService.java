package service;

import dao.AccountDAO;
import dao.CustomerDAO;
import dao.TransactionDAO;
import database.DBConnection;
import model.Account;
import model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankService {

    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public BankService() {
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Authenticate user credentials against users table in MySQL
     */
    public boolean authenticateUser(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Deposit funds into an account
     */
    public boolean depositMoney(String accountNumber, double amount, String description) throws SQLException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.getAccountByNumber(accountNumber, conn);
                if (account == null) {
                    throw new SQLException("Account number '" + accountNumber + "' not found.");
                }

                double newBalance = account.getBalance() + amount;
                accountDAO.updateBalance(accountNumber, newBalance, conn);

                Transaction tx = new Transaction(
                        0,
                        accountNumber,
                        "Deposit",
                        amount,
                        null,
                        description != null && !description.trim().isEmpty() ? description : "Cash Deposit",
                        null
                );
                transactionDAO.addTransaction(tx, conn);

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Withdraw funds from an account with balance validation
     */
    public boolean withdrawMoney(String accountNumber, double amount, String description) throws SQLException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.getAccountByNumber(accountNumber, conn);
                if (account == null) {
                    throw new SQLException("Account number '" + accountNumber + "' not found.");
                }

                if (account.getBalance() < amount) {
                    throw new IllegalArgumentException("Insufficient funds! Available balance: ₹" + String.format("%.2f", account.getBalance()));
                }

                double newBalance = account.getBalance() - amount;
                accountDAO.updateBalance(accountNumber, newBalance, conn);

                Transaction tx = new Transaction(
                        0,
                        accountNumber,
                        "Withdrawal",
                        amount,
                        null,
                        description != null && !description.trim().isEmpty() ? description : "Cash Withdrawal",
                        null
                );
                transactionDAO.addTransaction(tx, conn);

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Transfer funds between two accounts using Database Transactions (commit/rollback)
     */
    public boolean transferMoney(String fromAccNum, String toAccNum, double amount, String description) throws SQLException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }
        if (fromAccNum.equalsIgnoreCase(toAccNum)) {
            throw new IllegalArgumentException("Source and Destination accounts cannot be the same!");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Begin DB Transaction
            try {
                Account fromAcc = accountDAO.getAccountByNumber(fromAccNum, conn);
                if (fromAcc == null) {
                    throw new SQLException("Source account '" + fromAccNum + "' not found.");
                }

                Account toAcc = accountDAO.getAccountByNumber(toAccNum, conn);
                if (toAcc == null) {
                    throw new SQLException("Destination account '" + toAccNum + "' not found.");
                }

                if (fromAcc.getBalance() < amount) {
                    throw new IllegalArgumentException("Insufficient funds in source account! Available balance: ₹" + String.format("%.2f", fromAcc.getBalance()));
                }

                // Deduct from Source
                double newFromBalance = fromAcc.getBalance() - amount;
                accountDAO.updateBalance(fromAccNum, newFromBalance, conn);

                // Add to Destination
                double newToBalance = toAcc.getBalance() + amount;
                accountDAO.updateBalance(toAccNum, newToBalance, conn);

                String note = description != null && !description.trim().isEmpty() ? description : "Fund Transfer";

                // Sender Transaction Record
                Transaction txFrom = new Transaction(
                        0,
                        fromAccNum,
                        "Transfer Out",
                        amount,
                        toAccNum,
                        note + " (Sent to " + toAccNum + ")",
                        null
                );
                transactionDAO.addTransaction(txFrom, conn);

                // Receiver Transaction Record
                Transaction txTo = new Transaction(
                        0,
                        toAccNum,
                        "Transfer In",
                        amount,
                        fromAccNum,
                        note + " (Received from " + fromAccNum + ")",
                        null
                );
                transactionDAO.addTransaction(txTo, conn);

                conn.commit(); // Commit DB Transaction
                return true;
            } catch (Exception e) {
                conn.rollback(); // Rollback DB Transaction on error
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public int getTotalCustomers() throws SQLException {
        return customerDAO.getTotalCustomersCount();
    }

    public int getTotalAccounts() throws SQLException {
        return accountDAO.getTotalAccountsCount();
    }
}
