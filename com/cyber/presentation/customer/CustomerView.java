package com.cyber.presentation.customer;

import com.cyber.model.Food;
import com.cyber.model.PC;
import com.cyber.model.User;
import com.cyber.model.WalletTransaction;
import com.cyber.service.CustomerAccountService;
import com.cyber.service.CustomerBookingService;
import com.cyber.service.FoodService;
import com.cyber.util.ConsoleInput;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CustomerView {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner sc = new Scanner(System.in);
    private final CustomerBookingService customerBookingService = new CustomerBookingService();
    private final CustomerAccountService customerAccountService = new CustomerAccountService();
    private final FoodService foodService = new FoodService();

    public void menu(User user) {
        while (true) {
            System.out.println("\n===== CUSTOMER MENU =====");
            System.out.println("Xin chao: " + user.getUsername());
            System.out.println("1. Xem may trong theo khu vuc");
            System.out.println("2. Dat may");
            System.out.println("3. Dat do an/uong cho booking");
            System.out.println("4. Xem lich su booking");
            System.out.println("5. Xem so du va lich su giao dich");
            System.out.println("0. Dang xuat");
            int choice = ConsoleInput.readInt(sc, "Chon chuc nang: ");

            switch (choice) {
                case 1:
                    viewAvailablePCs();
                    break;
                case 2:
                    createBooking(user);
                    break;
                case 3:
                    createFoodOrder(user);
                    break;
                case 4:
                    viewBookingHistory(user);
                    break;
                case 5:
                    viewAccountSummary(user);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    private void viewAvailablePCs() {
        try {
            String area = readArea();
            LocalDateTime startTime = readDateTime("Nhap thoi gian bat dau (yyyy-MM-dd HH:mm): ");
            LocalDateTime endTime = readDateTime("Nhap thoi gian ket thuc (yyyy-MM-dd HH:mm): ");

            List<PC> availablePCs = customerBookingService.findAvailablePCs(area, startTime, endTime);
            if (availablePCs.isEmpty()) {
                System.out.println("Khong co may trong trong khu vuc nay o khung gio da chon.");
                return;
            }

            System.out.println("\nDanh sach may trong:");
            for (PC pc : availablePCs) {
                System.out.println(formatPC(pc));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void createBooking(User user) {
        try {
            String area = readArea();
            LocalDateTime startTime = readDateTime("Nhap thoi gian bat dau (yyyy-MM-dd HH:mm): ");
            LocalDateTime endTime = readDateTime("Nhap thoi gian ket thuc (yyyy-MM-dd HH:mm): ");

            List<PC> availablePCs = customerBookingService.findAvailablePCs(area, startTime, endTime);
            if (availablePCs.isEmpty()) {
                System.out.println("Khong co may trong trong khu vuc nay o khung gio da chon.");
                return;
            }

            System.out.println("\nMay co the dat:");
            for (PC pc : availablePCs) {
                System.out.println(formatPC(pc));
            }

            int pcId = ConsoleInput.readPositiveInt(sc, "Nhap ID may muon dat: ");

            CustomerBookingService.BookingReceipt receipt =
                    customerBookingService.createBooking(user, pcId, startTime, endTime);

            System.out.println("\nDat may thanh cong!");
            System.out.println("Booking ID: " + receipt.booking().getId());
            System.out.println("May: " + receipt.pc().getName() + " | Khu vuc: " + receipt.pc().getArea());
            System.out.println("Khung gio: " + formatDateTime(receipt.booking().getStartTime())
                    + " -> " + formatDateTime(receipt.booking().getEndTime()));
            System.out.println("Tien may du kien: " + receipt.estimatedPcCost());
            System.out.println("So du se duoc tru khi nhan vien hoan thanh don.");
            System.out.println("Neu can, ban co the vao muc 'Dat do an/uong cho booking' de goi mon sau.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void createFoodOrder(User user) {
        try {
            List<CustomerBookingService.FoodSelection> foodSelections = readFoodSelectionsWithoutConfirmation();
            if (foodSelections.isEmpty()) {
                System.out.println("Ban chua chon mon nao.");
                return;
            }

            CustomerBookingService.BookingOption bookingOption =
                    customerBookingService.getCurrentBookingForFoodOrder(user.getId());
            if (bookingOption == null) {
                System.out.println("Khong co booking hop le nao de dat F&B.");
                return;
            }

            double totalFoodPrice = customerBookingService.calculateFoodSelectionsTotal(foodSelections);
            ensureEnoughBalance(user, totalFoodPrice);

            CustomerBookingService.OrderReceipt receipt = customerBookingService.addFoodToBooking(
                    user,
                    bookingOption.booking().getId(),
                    foodSelections
            );

            System.out.println("\nDat F&B thanh cong cho booking #" + receipt.booking().getId());
            System.out.println("May hien tai: " + (bookingOption.pc() == null ? "N/A" : bookingOption.pc().getName()));
            System.out.println("Order F&B ID: " + receipt.order().getId());
            for (CustomerBookingService.OrderLineSummary line : receipt.orderLines()) {
                System.out.println("- " + line.foodName() + " x" + line.quantity()
                        + " = " + line.lineTotal());
            }
            System.out.println("Tong tien F&B: " + receipt.order().getTotalPrice());
            System.out.println("Da tru tien F&B ngay lap tuc.");
            System.out.println("So du con lai: " + receipt.remainingBalance());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewBookingHistory(User user) {
        List<CustomerBookingService.BookingHistoryEntry> history =
                customerBookingService.getBookingHistory(user.getId());

        if (history.isEmpty()) {
            System.out.println("Ban chua co booking nao.");
            return;
        }

        for (CustomerBookingService.BookingHistoryEntry entry : history) {
            System.out.println("\nBooking ID: " + entry.booking().getId());
            System.out.println("May: " + (entry.pc() == null ? "Khong tim thay" : entry.pc().getName()));
            System.out.println("Khu vuc: " + (entry.pc() == null ? "N/A" : entry.pc().getArea()));
            System.out.println("Khung gio: " + formatDateTime(entry.booking().getStartTime())
                    + " -> " + formatDateTime(entry.booking().getEndTime()));
            System.out.println("Trang thai booking: " + entry.booking().getStatus());
            System.out.println("Tien may du kien: " + entry.estimatedPcCost());

            if (entry.order() != null) {
                System.out.println("Order F&B: " + entry.order().getId()
                        + " | Trang thai: " + entry.order().getStatus()
                        + " | Tong tien: " + entry.order().getTotalPrice());
                for (CustomerBookingService.OrderLineSummary line : entry.orderLines()) {
                    System.out.println("- " + line.foodName() + " x" + line.quantity()
                            + " = " + line.lineTotal());
                }
            } else {
                System.out.println("Khong co order F&B.");
            }
        }
    }

    private void viewAccountSummary(User user) {
        try {
            User latestUser = customerAccountService.getLatestUserProfile(user.getId());
            if (latestUser == null) {
                System.out.println("Khong tim thay thong tin tai khoan.");
                return;
            }

            System.out.println("\nSo du hien tai: " + latestUser.getBalance());
            List<WalletTransaction> transactions = customerAccountService.getTransactionHistory(user.getId());
            if (transactions.isEmpty()) {
                System.out.println("Chua co giao dich vi dien tu nao.");
                return;
            }

            System.out.println("Lich su giao dich:");
            for (WalletTransaction transaction : transactions) {
                System.out.println(formatDateTime(transaction.getCreatedAt())
                        + " | " + transaction.getType()
                        + " | " + transaction.getAmount()
                        + " | Booking=" + (transaction.getBookingId() == null ? "N/A" : transaction.getBookingId())
                        + " | " + transaction.getDescription());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private List<CustomerBookingService.FoodSelection> readFoodSelections() {
        List<CustomerBookingService.FoodSelection> selections = new ArrayList<>();

        if (!ConsoleInput.readYesNo(sc, "Ban co muon dat them F&B khong? (Y/N): ")) {
            return selections;
        }

        while (true) {
            List<Food> foods = foodService.getAllFood();
            boolean hasStock = false;
            System.out.println("\nMenu F&B:");
            for (Food food : foods) {
                if (food.getStock() > 0) {
                    hasStock = true;
                    System.out.println(formatCustomerFood(food));
                }
            }

            if (!hasStock) {
                System.out.println("Menu hien khong con mon nao.");
                return selections;
            }

            int foodId = ConsoleInput.readNonNegativeInt(sc, "Nhap ID mon can them (0 de dung): ");
            if (foodId == 0) {
                return selections;
            }

            Food food = foodService.findById(foodId);
            if (food == null || food.getStock() <= 0) {
                System.out.println("Mon khong ton tai hoac da het hang.");
                continue;
            }

            int quantity = ConsoleInput.readPositiveInt(sc, "Nhap so luong: ");

            selections.add(new CustomerBookingService.FoodSelection(foodId, quantity));
            System.out.println("Da them " + food.getName() + " x" + quantity);
        }
    }

    private List<CustomerBookingService.FoodSelection> readFoodSelectionsWithoutConfirmation() {
        List<CustomerBookingService.FoodSelection> selections = new ArrayList<>();

        while (true) {
            List<Food> foods = foodService.getAllFood();
            boolean hasStock = false;
            System.out.println("\nMenu F&B:");
            for (Food food : foods) {
                if (food.getStock() > 0) {
                    hasStock = true;
                    System.out.println(formatCustomerFood(food));
                }
            }

            if (!hasStock) {
                System.out.println("Menu hien khong con mon nao.");
                return selections;
            }

            int foodId = ConsoleInput.readNonNegativeInt(sc, "Nhap ID mon can them (0 de xac nhan): ");
            if (foodId == 0) {
                return selections;
            }

            Food food = foodService.findById(foodId);
            if (food == null || food.getStock() <= 0) {
                System.out.println("Mon khong ton tai hoac da het hang.");
                continue;
            }

            int quantity = ConsoleInput.readPositiveInt(sc, "Nhap so luong: ");
            selections.add(new CustomerBookingService.FoodSelection(foodId, quantity));
            System.out.println("Da them " + food.getName() + " x" + quantity);
        }
    }

    private void ensureEnoughBalance(User user, double totalFoodPrice) {
        while (true) {
            User latestUser = customerAccountService.getLatestUserProfile(user.getId());
            if (latestUser != null && latestUser.getBalance() >= totalFoodPrice) {
                return;
            }

            double currentBalance = latestUser == null ? 0 : latestUser.getBalance();
            double needMore = Math.max(0, totalFoodPrice - currentBalance);
            System.out.println("So du hien tai khong du. Can them it nhat: " + needMore);
            if (!ConsoleInput.readYesNo(sc, "Ban co muon nap them tien ngay bay gio khong? (Y/N): ")) {
                throw new IllegalArgumentException("Da huy dat F&B do so du khong du.");
            }

            double amount = ConsoleInput.readNonNegativeDouble(sc, "Nhap so tien muon nap them: ");
            if (amount <= 0) {
                System.out.println("So tien nap them phai lon hon 0.");
                continue;
            }

            double newBalance = customerAccountService.topUpBalance(user.getId(), amount);
            System.out.println("Nap tien thanh cong. So du moi: " + newBalance);
        }
    }

    private String readArea() {
        return ConsoleInput.readChoice(sc, "Khu vuc (STANDARD/VIP/STREAM): ", "STANDARD", "VIP", "STREAM");
    }

    private LocalDateTime readDateTime(String prompt) {
        while (true) {
            String input = ConsoleInput.readRequiredString(sc, prompt);
            try {
                return LocalDateTime.parse(input, TIME_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Sai dinh dang. Vi du hop le: 2026-03-30 18:30");
            }
        }
    }

    private String formatPC(PC pc) {
        return "ID=" + pc.getId()
                + " | " + pc.getName()
                + " | " + pc.getArea()
                + " | " + pc.getConfig()
                + " | " + pc.getPricePerHour() + "/gio"
                + " | " + pc.getStatus();
    }

    private String formatFood(Food food) {
        return "ID=" + food.getId()
                + " | " + food.getName()
                + " | " + food.getType()
                + " | Gia=" + food.getPrice()
                + " | Ton=" + food.getStock();
    }

    private String formatCustomerFood(Food food) {
        return "ID=" + food.getId()
                + " | " + food.getName()
                + " | Gia=" + food.getPrice();
    }

    private String formatBookingOption(CustomerBookingService.BookingOption option) {
        return "Booking ID=" + option.booking().getId()
                + " | May=" + (option.pc() == null ? "N/A" : option.pc().getName())
                + " | Khu vuc=" + (option.pc() == null ? "N/A" : option.pc().getArea())
                + " | Khung gio=" + formatDateTime(option.booking().getStartTime())
                + " -> " + formatDateTime(option.booking().getEndTime())
                + " | Trang thai=" + option.booking().getStatus()
                + " | Tien may du kien=" + option.estimatedPcCost()
                + " | Da co order F&B=" + (option.hasFoodOrder() ? "YES" : "NO");
    }

    private String formatDateTime(LocalDateTime time) {
        return time.format(TIME_FORMAT);
    }
}
