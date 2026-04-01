package com.cyber.service;

import com.cyber.dao.BookingDAO;
import com.cyber.dao.FoodDAO;
import com.cyber.dao.OrderDAO;
import com.cyber.dao.OrderDetailDAO;
import com.cyber.dao.PCDAO;
import com.cyber.dao.UserDAO;
import com.cyber.dao.impl.BookingDAOImpl;
import com.cyber.dao.impl.FoodDAOImpl;
import com.cyber.dao.impl.OrderDAOImpl;
import com.cyber.dao.impl.OrderDetailDAOImpl;
import com.cyber.dao.impl.PCDAOImpl;
import com.cyber.dao.impl.UserDAOImpl;
import com.cyber.model.Booking;
import com.cyber.model.Food;
import com.cyber.model.Order;
import com.cyber.model.OrderDetail;
import com.cyber.model.PC;
import com.cyber.model.User;
import com.cyber.util.DBConnection;
import com.cyber.util.WalletTransactionSupport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StaffWorkflowService {
    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final OrderDAO orderDAO = new OrderDAOImpl();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAOImpl();
    private final UserDAO userDAO = new UserDAOImpl();
    private final PCDAO pcDAO = new PCDAOImpl();
    private final FoodDAO foodDAO = new FoodDAOImpl();

    public List<BookingRequestSummary> getAllBookingRequests() {
        List<BookingRequestSummary> requests = new ArrayList<>();

        for (Booking booking : bookingDAO.findAll()) {
            User customer = userDAO.findById(booking.getUserId());
            PC pc = pcDAO.findById(booking.getPcId());
            Order order = findFirstOrderByBookingId(booking.getId());

            List<OrderItemSummary> items = new ArrayList<>();
            if (order != null) {
                for (OrderDetail detail : orderDetailDAO.findByOrderId(order.getId())) {
                    Food food = foodDAO.findById(detail.getFoodId());
                    String name = food == null ? "Mon da xoa" : food.getName();
                    items.add(new OrderItemSummary(name, detail.getQuantity(), detail.getPrice()));
                }
            }

            requests.add(new BookingRequestSummary(
                    booking,
                    customer,
                    pc,
                    order,
                    items,
                    calculatePcCost(pc, booking.getStartTime(), booking.getEndTime())
            ));
        }

        requests.sort(Comparator.comparing(summary -> summary.booking().getStartTime()));
        return requests;
    }

    public void markServing(int bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Khong tim thay booking.");
        }
        if (!"PENDING_CONFIRMATION".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Chi booking o trang thai cho xac nhan moi co the chuyen sang dang phuc vu.");
        }

        bookingDAO.updateStatus(bookingId, "SERVING");
        Order order = findFirstOrderByBookingId(bookingId);
        if (order != null && "PENDING_CONFIRMATION".equalsIgnoreCase(order.getStatus())) {
            orderDAO.updateStatus(order.getId(), "SERVING");
        }
    }

    public CompletionResult completeOrder(int bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Khong tim thay booking.");
        }
        if (!"SERVING".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Chi booking dang phuc vu moi co the hoan thanh.");
        }

        User user = userDAO.findById(booking.getUserId());
        PC pc = pcDAO.findById(booking.getPcId());
        Order order = findFirstOrderByBookingId(bookingId);
        double pcCost = calculatePcCost(pc, booking.getStartTime(), booking.getEndTime());
        double foodCost = order == null ? 0 : order.getTotalPrice();
        double totalAmount = pcCost;

        if (user == null) {
            throw new IllegalStateException("Khong tim thay thong tin khach hang.");
        }
        if (user.getBalance() < totalAmount) {
            throw new IllegalArgumentException("So du khong du de hoan thanh don. Can them " + totalAmount + ", hien co " + user.getBalance());
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                WalletTransactionSupport.ensureTableExists(conn);
                updateBookingStatus(conn, bookingId, "COMPLETED");
                if (order != null) {
                    updateOrderStatus(conn, order.getId(), "COMPLETED");
                }

                double remainingBalance = roundMoney(user.getBalance() - totalAmount);
                updateUserBalance(conn, user.getId(), remainingBalance);
                insertWalletTransaction(
                        conn,
                        user.getId(),
                        bookingId,
                        "PC_PAYMENT",
                        -totalAmount,
                        "Thanh toan tien may cho booking #" + bookingId
                );

                conn.commit();
                return new CompletionResult(bookingId, pcCost, foodCost, totalAmount, remainingBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Khong the hoan thanh don hang.", e);
        }
    }

    private Order findFirstOrderByBookingId(int bookingId) {
        List<Order> orders = orderDAO.findByBookingId(bookingId);
        return orders.isEmpty() ? null : orders.get(0);
    }

    private double calculatePcCost(PC pc, LocalDateTime startTime, LocalDateTime endTime) {
        if (pc == null) {
            return 0;
        }
        double hours = Duration.between(startTime, endTime).toMinutes() / 60.0;
        return roundMoney(hours * pc.getPricePerHour());
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    private void updateBookingStatus(Connection conn, int bookingId, String status) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            ps.executeUpdate();
        }
    }

    private void updateOrderStatus(Connection conn, int orderId, String status) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private void updateUserBalance(Connection conn, int userId, double newBalance) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET balance = ? WHERE id = ?")) {
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void insertWalletTransaction(Connection conn,
                                         int userId,
                                         Integer bookingId,
                                         String type,
                                         double amount,
                                         String description) throws Exception {
        String sql = """
                INSERT INTO wallet_transactions(user_id, booking_id, type, amount, description, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (bookingId == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, bookingId);
            }
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setString(5, description);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    public record OrderItemSummary(String foodName, int quantity, double lineTotal) {
    }

    public record BookingRequestSummary(Booking booking,
                                        User customer,
                                        PC pc,
                                        Order order,
                                        List<OrderItemSummary> items,
                                        double estimatedPcCost) {
    }

    public record CompletionResult(int bookingId,
                                   double pcCost,
                                   double foodCost,
                                   double totalAmount,
                                   double remainingBalance) {
    }
}
