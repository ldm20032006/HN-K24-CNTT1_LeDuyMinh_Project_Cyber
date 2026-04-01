package com.cyber.dao.impl;

import com.cyber.dao.OrderDetailDAO;
import com.cyber.model.OrderDetail;
import com.cyber.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailDAOImpl implements OrderDetailDAO {
    @Override
    public void insert(OrderDetail orderDetail) {
        String sql = "INSERT INTO order_details(order_id, food_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderDetail.getOrderId());
            ps.setInt(2, orderDetail.getFoodId());
            ps.setInt(3, orderDetail.getQuantity());
            ps.setDouble(4, orderDetail.getPrice());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the tao chi tiet order.", e);
        }
    }

    @Override
    public List<OrderDetail> findAll() {
        String sql = "SELECT * FROM order_details ORDER BY id";
        List<OrderDetail> details = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                details.add(mapOrderDetail(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay danh sach chi tiet order.", e);
        }

        return details;
    }

    @Override
    public List<OrderDetail> findByOrderId(int orderId) {
        String sql = "SELECT * FROM order_details WHERE order_id = ? ORDER BY id";
        List<OrderDetail> details = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(mapOrderDetail(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay chi tiet order theo order.", e);
        }

        return details;
    }

    private OrderDetail mapOrderDetail(ResultSet rs) throws Exception {
        OrderDetail detail = new OrderDetail();
        detail.setId(rs.getInt("id"));
        detail.setOrderId(rs.getInt("order_id"));
        detail.setFoodId(rs.getInt("food_id"));
        detail.setQuantity(rs.getInt("quantity"));
        detail.setPrice(rs.getDouble("price"));
        return detail;
    }
}
