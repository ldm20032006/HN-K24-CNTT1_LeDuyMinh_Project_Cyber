package com.cyber.dao;

import com.cyber.model.PC;

import java.util.List;

public interface PCDAO {
    void insert(PC pc);

    void update(PC pc);

    void delete(int id);

    List<PC> findAll();

    PC findById(int id);
}
