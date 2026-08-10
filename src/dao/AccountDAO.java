package dao;

import database.DBConnection;
import model.Account;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean createAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, account.getAccountNumber());
            pstmt.setInt(2, account.getCustomerId());
            pstmt.setString(3, account.getAccountType());
            pstmt.setDouble(4, account.getBalance());
            return pstmt.executeUpdate() > 0;
        }
    }

    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT a.*, c.full_name AS customer_name FROM accounts a " +
                     "JOIN customers c ON a.customer_id = c.customer_id " +
                     "WHERE a.account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    // Overloaded method to run within an existing connection / transaction
    public Account getAccountByNumber(String accountNumber, Connection conn) throws SQLException {
        String sql = "SELECT a.*, c.full_name AS customer_name FROM accounts a " +
                     "JOIN customers c ON a.customer_id = c.customer_id " +
                     "WHERE a.account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    public List<Account> getAllAccounts() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT a.*, c.full_name AS customer_name FROM accounts a " +
                     "JOIN customers c ON a.customer_id = c.customer_id " +
                     "ORDER BY a.account_id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
        }
        return accounts;
    }

    public List<Account> getAccountsByCustomerId(int customerId) throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT a.*, c.full_name AS customer_name FROM accounts a " +
                     "JOIN customers c ON a.customer_id = c.customer_id " +
                     "WHERE a.customer_id = ? ORDER BY a.account_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapResultSetToAccount(rs));
                }
            }
        }
        return accounts;
    }

    public boolean updateBalance(String accountNumber, double newBalance, Connection conn) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateBalance(String accountNumber, double newBalance) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updateBalance(accountNumber, newBalance, conn);
        }
    }

    public int getTotalAccountsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public String generateNextAccountNumber() throws SQLException {
        String sql = "SELECT MAX(account_id) FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int nextId = 1001;
            if (rs.next()) {
                int maxId = rs.getInt(1);
                if (maxId > 0) {
                    nextId = 1000 + maxId + 1;
                }
            }
            return "ACC" + nextId;
        }
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account(
                rs.getInt("account_id"),
                rs.getString("account_number"),
                rs.getInt("customer_id"),
                rs.getString("account_type"),
                rs.getDouble("balance"),
                rs.getTimestamp("created_at")
        );
        try {
            account.setCustomerName(rs.getString("customer_name"));
        } catch (SQLException ignored) {
            // Column may not be present if not joined
        }
        return account;
    }
}
