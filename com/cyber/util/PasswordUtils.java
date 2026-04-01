package com.cyber.util;

public final class PasswordUtils {
    private PasswordUtils() {
    }

    public static String hashPassword(String password) {
        return HashUtil.sha256(password);
    }

    public static boolean checkPassword(String password, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        return HashUtil.matches(password, storedPassword) || password.equals(storedPassword);
    }
}
