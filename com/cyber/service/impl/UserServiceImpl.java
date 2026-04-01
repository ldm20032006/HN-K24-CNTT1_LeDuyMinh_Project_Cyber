package com.cyber.service.impl;

import com.cyber.dao.UserDAO;
import com.cyber.dao.impl.UserDAOImpl;
import com.cyber.model.User;
import com.cyber.service.UserService;
import com.cyber.util.DBConnection;
import com.cyber.util.HashUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserDAO userDAO;

    public UserServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public void register(User user) {
        user.setPassword(HashUtil.sha256(user.getPassword()));
        userDAO.insert(user);
    }

    @Override
    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    public List<User> getUser() {
        List<User> userList = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = DBConnection.getConnection();
            preparedStatement = connection.prepareStatement("select * from users");
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                User user = new User(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("full_name"),
                        resultSet.getString("phone"),
                        resultSet.getDouble("balance"),
                        resultSet.getString("role")
                );
                userList.add(user);
            }
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return userList;
    }
}
