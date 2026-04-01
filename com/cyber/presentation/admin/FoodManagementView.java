package com.cyber.presentation.admin;

import com.cyber.model.Food;
import com.cyber.service.FoodService;
import com.cyber.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class FoodManagementView {
    private final FoodService foodService = new FoodService();
    private final Scanner sc = new Scanner(System.in);

    public void menu() {
        while (true) {
            System.out.println("\n--- QUAN LY MENU F&B ---");
            System.out.println("1. Them mon/do uong");
            System.out.println("2. Cap nhat mon/do uong");
            System.out.println("3. Xoa mon/do uong");
            System.out.println("4. Xem danh sach");
            System.out.println("0. Quay lai");
            int choice = ConsoleInput.readInt(sc, "Chon chuc nang: ");

            switch (choice) {
                case 1:
                    addFood();
                    break;
                case 2:
                    updateFood();
                    break;
                case 3:
                    deleteFood();
                    break;
                case 4:
                    viewFoods();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    public void addFood() {
        try {
            Food food = inputFood(false);
            foodService.addFood(food);
            System.out.println("Them thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateFood() {
        try {
            Food food = inputFood(true);
            foodService.updateFood(food);
            System.out.println("Cap nhat thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteFood() {
        try {
            int id = ConsoleInput.readPositiveInt(sc, "Nhap ID can xoa: ");
            foodService.deleteFood(id);
            System.out.println("Xoa thanh cong!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewFoods() {
        List<Food> list = foodService.getAllFood();
        for (Food food : list) {
            System.out.println(food);
        }
    }

    private Food inputFood(boolean isUpdate) {
        Food food = new Food();

        if (isUpdate) {
            food.setId(ConsoleInput.readPositiveInt(sc, "ID: "));
        }

        food.setName(ConsoleInput.readRequiredString(sc, "Ten san pham: "));
        food.setType(ConsoleInput.readChoice(sc, "Loai (FOOD/DRINK): ", "FOOD", "DRINK"));
        food.setDescription(ConsoleInput.readOptionalString(sc, "Mo ta: "));
        food.setPrice(ConsoleInput.readNonNegativeDouble(sc, "Gia: "));
        food.setStock(ConsoleInput.readNonNegativeInt(sc, "So luong ton kho: "));

        return food;
    }
}
