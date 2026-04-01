package com.cyber.dao;

import com.cyber.model.User;

public interface UserDAO {
    void insert(User user);

    User findById(int id);

    User findByUsername(String username);

    void updateBalance(int userId, double newBalance);
}
