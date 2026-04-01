package com.cyber.service;

import com.cyber.dao.UserDAO;
import com.cyber.dao.impl.UserDAOImpl;
import com.cyber.model.User;
import com.cyber.util.DBConnection;
import com.cyber.util.PasswordUtils;
import com.cyber.util.WalletTransactionSupport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AuthService {
    private final UserDAO userDAO = new UserDAOImpl();

    public boolean register(User user) {
        if (userDAO.findByUsername(user.getUsername()) != null) {
            return false;
        }

        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("CUSTOMER");
        }

        user.setPassword(PasswordUtils.hashPassword(user.getPassword()));
        userDAO.insert(user);

        User createdUser = userDAO.findByUsername(user.getUsername());
        if (createdUser != null && createdUser.getBalance() > 0) {
            tryCreateTopupTransaction(createdUser);
        }
        return true;
    }

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);

        if (user != null && PasswordUtils.checkPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    private void tryCreateTopupTransaction(User user) {
        String sql = """
                INSERT INTO wallet_transactions(user_id, booking_id, type, amount, description, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            WalletTransactionSupport.ensureTableExists(conn);
            ps.setInt(1, user.getId());
            ps.setNull(2, java.sql.Types.INTEGER);
            ps.setString(3, "TOPUP");
            ps.setDouble(4, user.getBalance());
            ps.setString(5, "Nap vi ban dau khi dang ky");
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the luu giao dich nap vi ban dau.", e);
        }
    }

}
