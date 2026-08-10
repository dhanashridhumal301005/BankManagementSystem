package dao;

import database.DBConnection;
import model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public boolean addTransaction(Transaction tx, Connection conn) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount, related_account, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tx.getAccountNumber());
            pstmt.setString(2, tx.getTransactionType());
            pstmt.setDouble(3, tx.getAmount());
            pstmt.setString(4, tx.getRelatedAccount());
            pstmt.setString(5, tx.getDescription());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean addTransaction(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return addTransaction(tx, conn);
        }
    }

    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return list;
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY transaction_id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToTransaction(rs));
            }
        }
        return list;
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getInt("transaction_id"),
                rs.getString("account_number"),
                rs.getString("transaction_type"),
                rs.getDouble("amount"),
                rs.getString("related_account"),
                rs.getString("description"),
                rs.getTimestamp("timestamp")
        );
    }
}
