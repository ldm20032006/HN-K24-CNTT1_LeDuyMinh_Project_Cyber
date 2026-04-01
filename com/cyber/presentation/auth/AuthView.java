package com.cyber.presentation.auth;

import com.cyber.model.User;
import com.cyber.service.AuthService;
import com.cyber.util.ConsoleInput;

import java.util.Scanner;

public class AuthView {
    private final AuthService authService = new AuthService();
    private final Scanner sc = new Scanner(System.in);

    public User login() {
        String username = ConsoleInput.readRequiredString(sc, "Username: ");

        String password = ConsoleInput.readRequiredString(sc, "Password: ");

        User user = authService.login(username, password);

        if (user == null) {
            System.out.println("Sai tai khoan hoac mat khau!");
        } else {
            System.out.println("Dang nhap thanh cong voi vai tro: " + user.getRole());
        }

        return user;
    }

    public boolean register() {
        User user = new User();

        user.setUsername(readAvailableUsername());

        user.setPassword(ConsoleInput.readRequiredString(sc, "Password: "));

        user.setPhone(ConsoleInput.readRequiredString(sc, "Phone: "));

        user.setRole("CUSTOMER");
        user.setFullName("");
        user.setBalance(readDepositAmount());

        boolean created = authService.register(user);
        if (created) {
            System.out.println("Dang ky thanh cong!");
        } else {
            System.out.println("Username da ton tai!");
        }
        return created;
    }

    private String readAvailableUsername() {
        while (true) {
            String username = ConsoleInput.readRequiredString(sc, "Username: ");
            if (authService.findByUsername(username) != null) {
                System.out.println("Username da ton tai. Vui long chon username khac.");
                continue;
            }
            return username;
        }
    }

    private double readDepositAmount() {
        return ConsoleInput.readNonNegativeDouble(sc, "So tien muon nap: ");
    }
}
