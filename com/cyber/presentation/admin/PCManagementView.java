package com.cyber.presentation.admin;

import com.cyber.model.PC;
import com.cyber.service.PCService;
import com.cyber.util.ConsoleInput;

import java.util.Scanner;

public class PCManagementView {
    private final PCService pcService = new PCService();
    private final Scanner sc = new Scanner(System.in);

    public void menu() {
        while (true) {
            System.out.println("\n--- QUAN LY MAY TRAM ---");
            System.out.println("1. Them may");
            System.out.println("2. Cap nhat may");
            System.out.println("3. Xoa may");
            System.out.println("4. Xem danh sach");
            System.out.println("0. Quay lai");
            int choice = ConsoleInput.readInt(sc, "Chon chuc nang: ");

            switch (choice) {
                case 1:
                    addPC();
                    break;
                case 2:
                    updatePC();
                    break;
                case 3:
                    deletePC();
                    break;
                case 4:
                    viewPCs();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    public void addPC() {
        try {
            PC pc = inputPC(false);
            pc.setStatus("AVAILABLE");
            pcService.addPC(pc);
            System.out.println("Them may thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void updatePC() {
        try {
            PC pc = inputPC(true);
            pcService.updatePC(pc);
            System.out.println("Cap nhat may thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void deletePC() {
        try {
            int id = ConsoleInput.readPositiveInt(sc, "Nhap ID can xoa: ");
            pcService.deletePC(id);
            System.out.println("Xoa may thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewPCs() {
        for (PC pc : pcService.getAllPC()) {
            System.out.println(pc);
        }
    }

    private PC inputPC(boolean isUpdate) {
        PC pc = new PC();

        if (isUpdate) {
            pc.setId(ConsoleInput.readPositiveInt(sc, "ID may: "));
        }

        pc.setName(ConsoleInput.readRequiredString(sc, "Ten may: "));

        String area = readArea();
        pc.setArea(area);
        System.out.println(pcService.getPresetDescription(area));

        if (isUpdate) {
            pc.setStatus(ConsoleInput.readChoice(sc, "Trang thai (AVAILABLE/USING/MAINTENANCE): ",
                    "AVAILABLE", "USING", "MAINTENANCE"));
        }

        return pc;
    }

    private String readArea() {
        while (true) {
            String area = ConsoleInput.readChoice(sc, "Khu vuc (STANDARD/VIP/STREAM): ",
                    "STANDARD", "VIP", "STREAM");
            if (pcService.isSupportedArea(area)) {
                return area;
            }
            System.out.println("Khu vuc khong hop le. Vui long chon STANDARD, VIP hoac STREAM.");
        }
    }
}
