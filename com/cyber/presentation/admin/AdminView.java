package com.cyber.presentation.admin;

import com.cyber.util.ConsoleInput;

import java.util.Scanner;

public class AdminView {
    private final Scanner sc = new Scanner(System.in);

    public void menu() {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Quan ly may tram");
            System.out.println("2. Quan ly menu F&B");
            System.out.println("0. Dang xuat");
            int choice = ConsoleInput.readInt(sc, "Chon chuc nang: ");

            switch (choice) {
                case 1:
                    new PCManagementView().menu();
                    break;
                case 2:
                    new FoodManagementView().menu();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }
}
