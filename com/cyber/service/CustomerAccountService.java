package com.cyber.service;

import com.cyber.dao.UserDAO;
import com.cyber.dao.impl.UserDAOImpl;
import com.cyber.model.User;
import com.cyber.model.WalletTransaction;
import com.cyber.util.DBConnection;
import com.cyber.util.WalletTransactionSupport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerAccountService {
    private final UserDAO userDAO = new UserDAOImpl();

    public User getLatestUserProfile(int userId) {
        return userDAO.findById(userId);
    }

    public List<WalletTransaction> getTransactionHistory(int userId) {
        String sql = """
                SELECT id, user_id, booking_id, type, amount, description, created_at
                FROM wallet_transactions
                WHERE user_id = ?
                ORDER BY created_at DESC, id DESC
                """;

        List<WalletTransaction> transactions = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            WalletTransactionSupport.ensureTableExists(conn);
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WalletTransaction transaction = new WalletTransaction();
                    transaction.setId(rs.getInt("id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    int bookingId = rs.getInt("booking_id");
                    transaction.setBookingId(rs.wasNull() ? null : bookingId);
                    transaction.setType(rs.getString("type"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setDescription(rs.getString("description"));
                    transaction.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    transactions.add(transaction);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay lich su giao dich.", e);
        }

        return transactions;
    }

    public double topUpBalance(int userId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("So tien nap them phai lon hon 0.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                WalletTransactionSupport.ensureTableExists(conn);
                User user = userDAO.findById(userId);
                if (user == null) {
                    throw new IllegalArgumentException("Khong tim thay tai khoan khach hang.");
                }

                double newBalance = roundMoney(user.getBalance() + amount);
                try (PreparedStatement updateUser = conn.prepareStatement("UPDATE users SET balance = ? WHERE id = ?")) {
                    updateUser.setDouble(1, newBalance);
                    updateUser.setInt(2, userId);
                    updateUser.executeUpdate();
                }

                try (PreparedStatement insertTransaction = conn.prepareStatement("""
                        INSERT INTO wallet_transactions(user_id, booking_id, type, amount, description, created_at)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """)) {
                    insertTransaction.setInt(1, userId);
                    insertTransaction.setNull(2, java.sql.Types.INTEGER);
                    insertTransaction.setString(3, "TOPUP");
                    insertTransaction.setDouble(4, amount);
                    insertTransaction.setString(5, "Khach hang tu nap them tien");
                    insertTransaction.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                    insertTransaction.executeUpdate();
                }

                conn.commit();
                return newBalance;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Khong the nap them tien vao tai khoan.", e);
        }
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
