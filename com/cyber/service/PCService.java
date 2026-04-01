package com.cyber.service;

import com.cyber.dao.PCDAO;
import com.cyber.dao.impl.PCDAOImpl;
import com.cyber.model.PC;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PCService {
    private final PCDAO pcDAO = new PCDAOImpl();
    private static final Map<String, AreaPreset> AREA_PRESETS = new LinkedHashMap<>();

    static {
        AREA_PRESETS.put("STANDARD", new AreaPreset(
                "PC Standard - CPU i5, RAM 16GB, RTX 3060",
                20000
        ));
        AREA_PRESETS.put("VIP", new AreaPreset(
                "PC VIP - CPU i7, RAM 32GB, RTX 4070",
                40000
        ));
        AREA_PRESETS.put("STREAM", new AreaPreset(
                "PC Stream - CPU i9, RAM 32GB, RTX 4080, mic + webcam",
                50000
        ));
    }

    public void addPC(PC pc) {
        applyAreaPreset(pc);
        pcDAO.insert(pc);
    }

    public List<PC> getAllPC() {
        return pcDAO.findAll();
    }

    public PC findById(int id) {
        return pcDAO.findById(id);
    }

    public void updatePC(PC pc) {
        applyAreaPreset(pc);
        pcDAO.update(pc);
    }

    public void deletePC(int id) {
        pcDAO.delete(id);
    }

    public boolean isSupportedArea(String area) {
        return AREA_PRESETS.containsKey(normalizeArea(area));
    }

    public String getPresetDescription(String area) {
        AreaPreset preset = AREA_PRESETS.get(normalizeArea(area));
        if (preset == null) {
            throw new IllegalArgumentException("Khu vuc khong hop le: " + area);
        }
        return "Cau hinh: " + preset.config + " | Gia moi gio: " + preset.pricePerHour;
    }

    private void applyAreaPreset(PC pc) {
        String normalizedArea = normalizeArea(pc.getArea());
        AreaPreset preset = AREA_PRESETS.get(normalizedArea);
        if (preset == null) {
            throw new IllegalArgumentException("Khu vuc khong hop le. Chi chap nhan STANDARD, VIP, STREAM.");
        }

        pc.setArea(normalizedArea);
        pc.setConfig(preset.config);
        pc.setPricePerHour(preset.pricePerHour);
    }

    private String normalizeArea(String area) {
        return area == null ? "" : area.trim().toUpperCase();
    }

    private record AreaPreset(String config, double pricePerHour) {
    }
}
