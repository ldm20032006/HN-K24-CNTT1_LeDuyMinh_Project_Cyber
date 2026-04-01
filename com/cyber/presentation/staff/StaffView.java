package com.cyber.presentation.staff;

import com.cyber.model.User;
import com.cyber.service.StaffWorkflowService;
import com.cyber.util.ConsoleInput;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class StaffView {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner sc = new Scanner(System.in);
    private final StaffWorkflowService staffWorkflowService = new StaffWorkflowService();

    public void menu(User user) {
        while (true) {
            System.out.println("\n===== STAFF MENU =====");
            System.out.println("Xin chao: " + user.getUsername());
            System.out.println("1. Xem danh sach yeu cau dat may");
            System.out.println("2. Chuyen yeu cau sang dang phuc vu");
            System.out.println("3. Hoan thanh don va tru vi");
            System.out.println("0. Dang xuat");
            int choice = ConsoleInput.readInt(sc, "Chon chuc nang: ");
            switch (choice) {
                case 1:
                    showBookingRequests();
                    break;
                case 2:
                    markServing();
                    break;
                case 3:
                    completeOrder();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    private void showBookingRequests() {
        try {
            List<StaffWorkflowService.BookingRequestSummary> requests = staffWorkflowService.getAllBookingRequests();
            if (requests.isEmpty()) {
                System.out.println("Chua co booking nao.");
                return;
            }

            for (StaffWorkflowService.BookingRequestSummary request : requests) {
                System.out.println("\nBooking ID: " + request.booking().getId()
                        + " | Trang thai: " + request.booking().getStatus());
                if (request.customer() == null) {
                    System.out.println("Khach: N/A");
                } else {
                    System.out.println("Khach: " + request.customer().getUsername()
                            + " | Ten: " + safeText(request.customer().getFullName())
                            + " | SDT: " + safeText(request.customer().getPhone())
                            + " | So du: " + request.customer().getBalance());
                }
                System.out.println("May: " + (request.pc() == null ? "N/A" : request.pc().getName())
                        + " | Khu vuc: " + (request.pc() == null ? "N/A" : request.pc().getArea()));
                System.out.println("Khung gio: " + formatDateTime(request.booking().getStartTime())
                        + " -> " + formatDateTime(request.booking().getEndTime()));
                System.out.println("Tien may du kien: " + request.estimatedPcCost());

                if (request.order() != null) {
                    System.out.println("Order F&B: " + request.order().getId()
                            + " | Trang thai: " + request.order().getStatus()
                            + " | Tong tien: " + request.order().getTotalPrice());
                    if (request.items().isEmpty()) {
                        System.out.println("Khong co mon can chuan bi.");
                    } else {
                        System.out.println("Danh sach mon can chuan bi:");
                        for (StaffWorkflowService.OrderItemSummary item : request.items()) {
                            System.out.println("- " + item.foodName() + " x" + item.quantity()
                                    + " = " + item.lineTotal());
                        }
                    }
                } else {
                    System.out.println("Khong co order F&B.");
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void markServing() {
        try {
            int bookingId = ConsoleInput.readPositiveInt(sc, "Nhap Booking ID can chuyen sang dang phuc vu: ");
            staffWorkflowService.markServing(bookingId);
            System.out.println("Da cap nhat booking sang trang thai DANG PHUC VU.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void completeOrder() {
        try {
            int bookingId = ConsoleInput.readPositiveInt(sc, "Nhap Booking ID can hoan thanh: ");
            StaffWorkflowService.CompletionResult result = staffWorkflowService.completeOrder(bookingId);
            System.out.println("Hoan thanh don thanh cong.");
            System.out.println("Tien may: " + result.pcCost());
            System.out.println("Tien F&B: " + result.foodCost());
            System.out.println("Tong tru vi: " + result.totalAmount());
            System.out.println("So du con lai: " + result.remainingBalance());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private String formatDateTime(java.time.LocalDateTime time) {
        return time.format(TIME_FORMAT);
    }

    private String safeText(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
