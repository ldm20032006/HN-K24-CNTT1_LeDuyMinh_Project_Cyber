package com.cyber.dao.impl;

import com.cyber.dao.PCDAO;
import com.cyber.model.PC;
import com.cyber.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PCDAOImpl implements PCDAO {
    @Override
    public void insert(PC pc) {
        String sql = "INSERT INTO pcs(name, area, config, price_per_hour, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pc.getName());
            ps.setString(2, pc.getArea());
            ps.setString(3, pc.getConfig());
            ps.setDouble(4, pc.getPricePerHour());
            ps.setString(5, pc.getStatus());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the them may tram.", e);
        }
    }

    @Override
    public void update(PC pc) {
        String sql = "UPDATE pcs SET name=?, area=?, config=?, price_per_hour=?, status=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pc.getName());
            ps.setString(2, pc.getArea());
            ps.setString(3, pc.getConfig());
            ps.setDouble(4, pc.getPricePerHour());
            ps.setString(5, pc.getStatus());
            ps.setInt(6, pc.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the cap nhat may tram.", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM pcs WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Khong the xoa may tram.", e);
        }
    }

    @Override
    public List<PC> findAll() {
        String sql = "SELECT * FROM pcs ORDER BY id";
        List<PC> pcs = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PC pc = new PC();
                pc.setId(rs.getInt("id"));
                pc.setName(rs.getString("name"));
                pc.setArea(rs.getString("area"));
                pc.setConfig(rs.getString("config"));
                pc.setPricePerHour(rs.getDouble("price_per_hour"));
                pc.setStatus(rs.getString("status"));
                pcs.add(pc);
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay danh sach may tram.", e);
        }

        return pcs;
    }

    @Override
    public PC findById(int id) {
        String sql = "SELECT * FROM pcs WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PC pc = new PC();
                    pc.setId(rs.getInt("id"));
                    pc.setName(rs.getString("name"));
                    pc.setArea(rs.getString("area"));
                    pc.setConfig(rs.getString("config"));
                    pc.setPricePerHour(rs.getDouble("price_per_hour"));
                    pc.setStatus(rs.getString("status"));
                    return pc;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay may tram theo id.", e);
        }

        return null;
    }
}
