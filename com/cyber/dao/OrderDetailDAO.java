package com.cyber.dao;

import com.cyber.model.OrderDetail;

import java.util.List;

public interface OrderDetailDAO {
    void insert(OrderDetail orderDetail);

    List<OrderDetail> findAll();

    List<OrderDetail> findByOrderId(int orderId);
}
