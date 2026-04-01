package com.cyber.dao;

import com.cyber.model.Category;

import java.util.List;

public interface CategoryDAO {
    void insert(Category category);

    List<Category> findAll();
}
