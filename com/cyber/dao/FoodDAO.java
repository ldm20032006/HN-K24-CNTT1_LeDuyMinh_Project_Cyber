package com.cyber.dao;

import com.cyber.model.Food;

import java.util.List;

public interface FoodDAO {
    void insert(Food food);

    void update(Food food);

    void delete(int id);

    List<Food> findAll();

    Food findById(int id);
}
