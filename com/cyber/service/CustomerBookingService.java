package com.cyber.service;

import com.cyber.dao.BookingDAO;
import com.cyber.dao.FoodDAO;
import com.cyber.dao.OrderDAO;
import com.cyber.dao.OrderDetailDAO;
import com.cyber.dao.PCDAO;
import com.cyber.dao.impl.BookingDAOImpl;
import com.cyber.dao.impl.FoodDAOImpl;
import com.cyber.dao.impl.OrderDAOImpl;
import com.cyber.dao.impl.OrderDetailDAOImpl;
import com.cyber.dao.impl.PCDAOImpl;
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
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerBookingService {
    private final PCDAO pcDAO = new PCDAOImpl();
    private final FoodDAO foodDAO = new FoodDAOImpl();
    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final OrderDAO orderDAO = new OrderDAOImpl();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAOImpl();

    public List<PC> findAvailablePCs(String area, LocalDateTime startTime, LocalDateTime endTime) {
        validateTimeRange(startTime, endTime);

        List<PC> availablePCs = new ArrayList<>();
        for (PC pc : pcDAO.findAll()) {
            if (!pc.getArea().equalsIgnoreCase(area)) {
                continue;
            }
            if (!"AVAILABLE".equalsIgnoreCase(pc.getStatus())) {
                continue;
            }
            if (!bookingDAO.existsOverlappingBooking(pc.getId(), startTime, endTime)) {
                availablePCs.add(pc);
            }
        }
        return availablePCs;
    }

    public BookingReceipt createBooking(User user,
                                        int pcId,
                                        LocalDateTime startTime,
                                        LocalDateTime endTime) {
        validateTimeRange(startTime, endTime);

        PC pc = pcDAO.findById(pcId);
        if (pc == null) {
            throw new IllegalArgumentException("Khong tim thay may da chon.");
        }
        if (!"AVAILABLE".equalsIgnoreCase(pc.getStatus())) {
            throw new IllegalArgumentException("May hien khong san sang de dat.");
        }
        if (bookingDAO.existsOverlappingBookingForUser(user.getId(), startTime, endTime)) {
            throw new IllegalArgumentException("Tai khoan nay da co booking khac trong khung gio nay.");
        }
        if (bookingDAO.existsOverlappingBooking(pcId, startTime, endTime)) {
            throw new IllegalArgumentException("May da co nguoi dat trong khung gio nay.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int bookingId = insertBooking(conn, user.getId(), pcId, startTime, endTime);

                Booking booking = new Booking(bookingId, user.getId(), pcId, startTime, endTime, "PENDING_CONFIRMATION");
                double estimatedPcCost = calculateEstimatedPcCost(pc, startTime, endTime);

                conn.commit();
                return new BookingReceipt(booking, pc, estimatedPcCost, null, List.of());
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Khong the tao booking cho khach hang.", e);
        }
    }

    public OrderReceipt addFoodToBooking(User user, int bookingId, List<FoodSelection> foodSelections) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Khong tim thay booking.");
        }
        if (booking.getUserId() != user.getId()) {
            throw new IllegalArgumentException("Ban khong duoc dat F&B cho booking cua nguoi khac.");
        }
        if (!"PENDING_CONFIRMATION".equalsIgnoreCase(booking.getStatus())
                && !"SERVING".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Chi duoc dat F&B cho booking dang cho xac nhan hoac dang phuc vu.");
        }
        if (!orderDAO.findByBookingId(bookingId).isEmpty()) {
            throw new IllegalArgumentException("Booking nay da co order F&B roi.");
        }

        List<ResolvedFoodSelection> resolvedSelections = resolveFoodSelections(foodSelections);
        if (resolvedSelections.isEmpty()) {
            throw new IllegalArgumentException("Ban chua chon mon F&B nao.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                WalletTransactionSupport.ensureTableExists(conn);
                double totalFoodPrice = 0;
                for (ResolvedFoodSelection selection : resolvedSelections) {
                    totalFoodPrice += selection.lineTotal();
                }
                totalFoodPrice = roundMoney(totalFoodPrice);

                User latestUser = findUserById(conn, user.getId());
                if (latestUser == null) {
                    throw new IllegalArgumentException("Khong tim thay tai khoan khach hang.");
                }
                if (latestUser.getBalance() < totalFoodPrice) {
                    throw new IllegalArgumentException("So du khong du de mua F&B. Can " + totalFoodPrice + ", hien co " + latestUser.getBalance());
                }

                int orderId = insertOrder(conn, user.getId(), bookingId, totalFoodPrice);
                Order order = new Order(orderId, user.getId(), bookingId, totalFoodPrice, "PAID");
                List<OrderLineSummary> orderLines = new ArrayList<>();

                for (ResolvedFoodSelection selection : resolvedSelections) {
                    insertOrderDetail(conn, orderId, selection.food().getId(), selection.quantity(), selection.lineTotal());
                    decreaseFoodStock(conn, selection.food().getId(), selection.quantity());
                    orderLines.add(new OrderLineSummary(
                            selection.food().getId(),
                            selection.food().getName(),
                            selection.quantity(),
                            selection.food().getPrice(),
                            selection.lineTotal()
                    ));
                }

                double remainingBalance = roundMoney(latestUser.getBalance() - totalFoodPrice);
                updateUserBalance(conn, latestUser.getId(), remainingBalance);
                insertWalletTransaction(
                        conn,
                        latestUser.getId(),
                        bookingId,
                        "FOOD_PAYMENT",
                        -totalFoodPrice,
                        "Khach hang tu thanh toan F&B cho booking #" + bookingId
                );

                conn.commit();
                return new OrderReceipt(booking, order, orderLines, remainingBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Khong the dat F&B cho booking.", e);
        }
    }

    public List<BookingOption> getBookingsAvailableForFoodOrder(int userId) {
        List<BookingOption> bookingOptions = new ArrayList<>();

        for (Booking booking : bookingDAO.findByUserId(userId)) {
            if (!"PENDING_CONFIRMATION".equalsIgnoreCase(booking.getStatus())
                    && !"SERVING".equalsIgnoreCase(booking.getStatus())) {
                continue;
            }
            if (booking.getEndTime().isBefore(LocalDateTime.now())) {
                continue;
            }

            PC pc = pcDAO.findById(booking.getPcId());
            boolean hasFoodOrder = !orderDAO.findByBookingId(booking.getId()).isEmpty();
            bookingOptions.add(new BookingOption(
                    booking,
                    pc,
                    calculateEstimatedPcCost(pc, booking.getStartTime(), booking.getEndTime()),
                    hasFoodOrder
            ));
        }

        return bookingOptions;
    }

    public BookingOption getCurrentBookingForFoodOrder(int userId) {
        List<BookingOption> bookingOptions = getBookingsAvailableForFoodOrder(userId);
        if (bookingOptions.isEmpty()) {
            return null;
        }

        BookingOption bestOption = bookingOptions.get(0);
        long bestDistance = distanceToNow(bestOption.booking());
        for (BookingOption option : bookingOptions) {
            long distance = distanceToNow(option.booking());
            if (distance < bestDistance) {
                bestOption = option;
                bestDistance = distance;
            }
        }
        return bestOption;
    }

    public double calculateFoodSelectionsTotal(List<FoodSelection> foodSelections) {
        List<ResolvedFoodSelection> resolvedSelections = resolveFoodSelections(foodSelections);
        double total = 0;
        for (ResolvedFoodSelection selection : resolvedSelections) {
            total += selection.lineTotal();
        }
        return roundMoney(total);
    }

    public List<BookingHistoryEntry> getBookingHistory(int userId) {
        List<BookingHistoryEntry> history = new ArrayList<>();

        for (Booking booking : bookingDAO.findByUserId(userId)) {
            PC pc = pcDAO.findById(booking.getPcId());
            Order order = null;
            List<OrderLineSummary> lines = new ArrayList<>();

            List<Order> orders = orderDAO.findByBookingId(booking.getId());
            if (!orders.isEmpty()) {
                order = orders.get(0);
                for (OrderDetail detail : orderDetailDAO.findByOrderId(order.getId())) {
                    Food food = foodDAO.findById(detail.getFoodId());
                    String foodName = food == null ? "Mon da xoa" : food.getName();
                    double unitPrice = detail.getQuantity() == 0 ? 0 : detail.getPrice() / detail.getQuantity();
                    lines.add(new OrderLineSummary(
                            detail.getFoodId(),
                            foodName,
                            detail.getQuantity(),
                            unitPrice,
                            detail.getPrice()
                    ));
                }
            }

            history.add(new BookingHistoryEntry(
                    booking,
                    pc,
                    calculateEstimatedPcCost(pc, booking.getStartTime(), booking.getEndTime()),
                    order,
                    lines
            ));
        }

        return history;
    }

    private List<ResolvedFoodSelection> resolveFoodSelections(List<FoodSelection> foodSelections) {
        List<ResolvedFoodSelection> resolvedSelections = new ArrayList<>();
        if (foodSelections == null) {
            return resolvedSelections;
        }

        for (FoodSelection selection : foodSelections) {
            if (selection.quantity() <= 0) {
                throw new IllegalArgumentException("So luong mon phai lon hon 0.");
            }

            Food food = foodDAO.findById(selection.foodId());
            if (food == null) {
                throw new IllegalArgumentException("Khong tim thay mon co id = " + selection.foodId());
            }
            if (food.getStock() < selection.quantity()) {
                throw new IllegalArgumentException("Mon " + food.getName() + " khong du ton kho.");
            }

            resolvedSelections.add(new ResolvedFoodSelection(food, selection.quantity()));
        }

        return resolvedSelections;
    }
    private int insertBooking(Connection conn, int userId, int pcId, LocalDateTime startTime, LocalDateTime endTime) throws Exception {
        String sql = "INSERT INTO bookings(user_id, pc_id, start_time, end_time, status) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setInt(2, pcId);
            ps.setTimestamp(3, Timestamp.valueOf(startTime));
            ps.setTimestamp(4, Timestamp.valueOf(endTime));
            ps.setString(5, "PENDING_CONFIRMATION");
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new IllegalStateException("Khong tao duoc booking.");
    }

    private int insertOrder(Connection conn, int userId, int bookingId, double totalPrice) throws Exception {
        String sql = "INSERT INTO orders(user_id, booking_id, total_price, status) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookingId);
            ps.setDouble(3, totalPrice);
            ps.setString(4, "PAID");
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new IllegalStateException("Khong tao duoc order.");
    }

    private void insertOrderDetail(Connection conn, int orderId, int foodId, int quantity, double lineTotal) throws Exception {
        String sql = "INSERT INTO order_details(order_id, food_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, foodId);
            ps.setInt(3, quantity);
            ps.setDouble(4, lineTotal);
            ps.executeUpdate();
        }
    }

    private void decreaseFoodStock(Connection conn, int foodId, int quantity) throws Exception {
        String sql = "UPDATE foods SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, foodId);
            ps.setInt(3, quantity);
            int updatedRows = ps.executeUpdate();
            if (updatedRows == 0) {
                throw new IllegalArgumentException("Ton kho mon an khong du de dat.");
            }
        }
    }

    private void updateUserBalance(Connection conn, int userId, double newBalance) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET balance = ? WHERE id = ?")) {
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private User findUserById(Connection conn, int userId) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setPhone(rs.getString("phone"));
                    user.setBalance(rs.getDouble("balance"));
                    user.setRole(rs.getString("role"));
                    return user;
                }
            }
        }
        return null;
    }

    private void insertWalletTransaction(Connection conn,
                                         int userId,
                                         Integer bookingId,
                                         String type,
                                         double amount,
                                         String description) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO wallet_transactions(user_id, booking_id, type, amount, description, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """)) {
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

    private void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Thoi gian dat may khong duoc de trong.");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Khong duoc dat may o thoi gian trong qua khu.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Thoi gian bat dau phai nho hon thoi gian ket thuc.");
        }
    }

    private double calculateEstimatedPcCost(PC pc, LocalDateTime startTime, LocalDateTime endTime) {
        if (pc == null) {
            return 0;
        }
        double hours = Duration.between(startTime, endTime).toMinutes() / 60.0;
        return roundMoney(hours * pc.getPricePerHour());
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    private long distanceToNow(Booking booking) {
        LocalDateTime now = LocalDateTime.now();
        if ((now.isEqual(booking.getStartTime()) || now.isAfter(booking.getStartTime()))
                && now.isBefore(booking.getEndTime())) {
            return 0;
        }
        return Math.abs(Duration.between(now, booking.getStartTime()).toMinutes());
    }

    public record FoodSelection(int foodId, int quantity) {
    }

    private record ResolvedFoodSelection(Food food, int quantity) {
        double lineTotal() {
            return food.getPrice() * quantity;
        }
    }

    public record OrderLineSummary(int foodId, String foodName, int quantity, double unitPrice, double lineTotal) {
    }

    public record BookingReceipt(Booking booking,
                                 PC pc,
                                 double estimatedPcCost,
                                 Order order,
                                 List<OrderLineSummary> orderLines) {
    }

    public record BookingHistoryEntry(Booking booking,
                                      PC pc,
                                      double estimatedPcCost,
                                      Order order,
                                      List<OrderLineSummary> orderLines) {
    }

    public record BookingOption(Booking booking,
                                PC pc,
                                double estimatedPcCost,
                                boolean hasFoodOrder) {
    }

    public record OrderReceipt(Booking booking,
                               Order order,
                               List<OrderLineSummary> orderLines,
                               double remainingBalance) {
    }
}
