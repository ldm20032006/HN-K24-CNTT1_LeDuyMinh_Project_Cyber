package com.cyber.service;
import com.cyber.dao.FoodDAO;
import com.cyber.dao.impl.FoodDAOImpl;
import com.cyber.model.Food;

import java.util.List;

public class FoodService {
    private final FoodDAO foodDAO = new FoodDAOImpl();

    public void addFood(Food food) {
        foodDAO.insert(food);
    }

    public void updateFood(Food food) {
        foodDAO.update(food);
    }

    public void deleteFood(int id) {
        foodDAO.delete(id);
    }

    public List<Food> getAllFood() {
        return foodDAO.findAll();
    }

    public Food findById(int id) {
        return foodDAO.findById(id);
    }
}
