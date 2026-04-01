package com.cyber;

import com.cyber.model.User;
import com.cyber.presentation.admin.AdminView;
import com.cyber.presentation.auth.AuthView;
import com.cyber.presentation.customer.CustomerView;
import com.cyber.presentation.staff.StaffView;
import com.cyber.util.ConsoleInput;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AuthView authView = new AuthView();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            User user = null;

            while (user == null) {
                System.out.println("\n===== CYBER GAME =====");
                System.out.println("1. Login");
                System.out.println("2. Register Customer");
                System.out.println("0. Exit");
                int choice = ConsoleInput.readInt(scanner, "Choose: ");

                switch (choice) {
                    case 1:
                        user = authView.login();
                        break;
                    case 2:
                        authView.register();
                        break;
                    case 0:
                        System.out.println("Tam biet.");
                        return;
                    default:
                        System.out.println("Lua chon khong hop le.");
                }
            }

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminView().menu();
            } else if ("STAFF".equalsIgnoreCase(user.getRole())) {
                new StaffView().menu(user);
            } else {
                new CustomerView().menu(user);
            }
        }
    }
}
