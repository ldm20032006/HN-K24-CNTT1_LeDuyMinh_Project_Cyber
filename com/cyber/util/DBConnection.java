package com.cyber.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Khong tim thay MySQL JDBC driver. Hay them mysql-connector-j vao classpath cua project.",
                    e
            );
        }

        return DriverManager.getConnection(
                AppConfig.getRequired("db.url"),
                AppConfig.getRequired("db.user"),
                AppConfig.getRequired("db.password")
        );
    }
}
