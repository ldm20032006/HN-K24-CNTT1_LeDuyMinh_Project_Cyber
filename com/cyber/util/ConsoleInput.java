package com.cyber.util;

import java.util.Arrays;
import java.util.Scanner;

public final class ConsoleInput {
    private ConsoleInput() {
    }

    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Khong duoc de trong. Vui long nhap so hop le.");
                continue;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Gia tri khong hop le. Vui long nhap so nguyen.");
            }
        }
    }

    public static int readPositiveInt(Scanner sc, String prompt) {
        while (true) {
            int value = readInt(sc, prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Gia tri phai lon hon 0.");
        }
    }

    public static int readNonNegativeInt(Scanner sc, String prompt) {
        while (true) {
            int value = readInt(sc, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Gia tri phai lon hon hoac bang 0.");
        }
    }

    public static double readNonNegativeDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Khong duoc de trong. Vui long nhap so hop le.");
                continue;
            }

            try {
                double value = Double.parseDouble(input);
                if (value < 0) {
                    System.out.println("Gia tri phai lon hon hoac bang 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Gia tri khong hop le. Vui long nhap so.");
            }
        }
    }

    public static String readRequiredString(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Khong duoc de trong.");
        }
    }

    public static String readOptionalString(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    public static String readChoice(Scanner sc, String prompt, String... allowedValues) {
        while (true) {
            String input = readRequiredString(sc, prompt).toUpperCase();
            for (String value : allowedValues) {
                if (value.equalsIgnoreCase(input)) {
                    return value.toUpperCase();
                }
            }
            System.out.println("Gia tri khong hop le. Chi chap nhan: " + String.join(", ", Arrays.asList(allowedValues)));
        }
    }

    public static boolean readYesNo(Scanner sc, String prompt) {
        return "Y".equals(readChoice(sc, prompt, "Y", "N"));
    }
}
