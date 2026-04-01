package com.cyber.dao;

import com.cyber.model.Order;

import java.util.List;

public interface OrderDAO {
    int insert(Order order);

    List<Order> findAll();

    Order findById(int id);

    List<Order> findByBookingId(int bookingId);

    List<Order> findByUserId(int userId);

    void updateStatus(int orderId, String status);
}
