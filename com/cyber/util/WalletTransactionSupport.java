package com.cyber.util;

import java.sql.Connection;
import java.sql.Statement;

public final class WalletTransactionSupport {
    private WalletTransactionSupport() {
    }

    public static void ensureTableExists(Connection conn) throws Exception {
        String sql = """
                CREATE TABLE IF NOT EXISTS wallet_transactions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    booking_id INT NULL,
                    type VARCHAR(30) NOT NULL,
                    amount DOUBLE NOT NULL,
                    description VARCHAR(255),
                    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id),
                    FOREIGN KEY (booking_id) REFERENCES bookings(id)
                )
                """;

        try (Statement statement = conn.createStatement()) {
            statement.execute(sql);
        }
    }
}
