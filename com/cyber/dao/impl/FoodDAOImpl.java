package com.cyber.dao.impl;

import com.cyber.dao.FoodDAO;
import com.cyber.model.Food;
import com.cyber.util.DBConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FoodDAOImpl implements FoodDAO {
    @Override
    public void insert(Food food) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(buildInsertSql(conn))) {
            ps.setString(1, food.getName());
            if (hasTypeColumn(conn)) {
                ps.setString(2, normalizeType(food.getType()));
                ps.setString(3, food.getDescription());
                ps.setDouble(4, food.getPrice());
                ps.setInt(5, food.getStock());
            } else {
                ps.setString(2, food.getDescription());
                ps.setDouble(3, food.getPrice());
                ps.setInt(4, food.getStock());
            }
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the them mon F&B.", e);
        }
    }

    @Override
    public void update(Food food) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(buildUpdateSql(conn))) {
            ps.setString(1, food.getName());
            if (hasTypeColumn(conn)) {
                ps.setString(2, normalizeType(food.getType()));
                ps.setString(3, food.getDescription());
                ps.setDouble(4, food.getPrice());
                ps.setInt(5, food.getStock());
                ps.setInt(6, food.getId());
            } else {
                ps.setString(2, food.getDescription());
                ps.setDouble(3, food.getPrice());
                ps.setInt(4, food.getStock());
                ps.setInt(5, food.getId());
            }
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the cap nhat mon F&B.", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM foods WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            dropFoodForeignKeys(conn);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the xoa mon F&B.", e);
        }
    }

    @Override
    public List<Food> findAll() {
        List<Food> foods = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(buildFindAllSql(conn));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                foods.add(mapFood(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay danh sach F&B.", e);
        }

        return foods;
    }

    @Override
    public Food findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(buildFindByIdSql(conn))) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapFood(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay mon F&B theo id.", e);
        }

        return null;
    }

    private String buildInsertSql(Connection conn) throws Exception {
        if (hasTypeColumn(conn)) {
            return "INSERT INTO foods(name, type, description, price, stock) VALUES (?, ?, ?, ?, ?)";
        }
        return "INSERT INTO foods(name, description, price, stock) VALUES (?, ?, ?, ?)";
    }

    private String buildUpdateSql(Connection conn) throws Exception {
        if (hasTypeColumn(conn)) {
            return "UPDATE foods SET name=?, type=?, description=?, price=?, stock=? WHERE id=?";
        }
        return "UPDATE foods SET name=?, description=?, price=?, stock=? WHERE id=?";
    }

    private String buildFindAllSql(Connection conn) throws Exception {
        if (hasTypeColumn(conn)) {
            return "SELECT id, name, type, description, price, stock FROM foods ORDER BY id";
        }
        return "SELECT id, name, 'FOOD' AS type, description, price, stock FROM foods ORDER BY id";
    }

    private String buildFindByIdSql(Connection conn) throws Exception {
        if (hasTypeColumn(conn)) {
            return "SELECT id, name, type, description, price, stock FROM foods WHERE id = ?";
        }
        return "SELECT id, name, 'FOOD' AS type, description, price, stock FROM foods WHERE id = ?";
    }

    private boolean hasTypeColumn(Connection conn) throws Exception {
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet rs = metaData.getColumns(conn.getCatalog(), null, "foods", "type")) {
            return rs.next();
        }
    }

    private void dropFoodForeignKeys(Connection conn) throws Exception {
        String sql = """
                SELECT constraint_name
                FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE()
                  AND table_name = 'order_details'
                  AND column_name = 'food_id'
                  AND referenced_table_name = 'foods'
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String constraintName = rs.getString("constraint_name");
                try (Statement statement = conn.createStatement()) {
                    statement.execute("ALTER TABLE order_details DROP FOREIGN KEY " + constraintName);
                }
            }
        }
    }

    private Food mapFood(ResultSet rs) throws Exception {
        Food food = new Food();
        food.setId(rs.getInt("id"));
        food.setName(rs.getString("name"));
        food.setType(normalizeType(rs.getString("type")));
        food.setDescription(rs.getString("description"));
        food.setPrice(rs.getDouble("price"));
        food.setStock(rs.getInt("stock"));
        return food;
    }

    private String normalizeType(String type) {
        return type == null || type.isBlank() ? "FOOD" : type.toUpperCase();
    }
}
