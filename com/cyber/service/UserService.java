package com.cyber.service;

import com.cyber.model.User;

public interface UserService {
    void register(User user);

    User findByUsername(String username);
}
