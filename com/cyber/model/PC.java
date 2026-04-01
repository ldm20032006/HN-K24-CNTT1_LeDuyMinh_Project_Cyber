package com.cyber.model;

public class PC {
    private int id;
    private String name;
    private String config;
    private double pricePerHour;
    private String status;
    private String area;

    public PC() {
    }

    public PC(int id, String name, String config, double pricePerHour, String status, String area) {
        this.id = id;
        this.name = name;
        this.config = config;
        this.pricePerHour = pricePerHour;
        this.status = status;
        this.area = area;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    @Override
    public String toString() {
        return "PC{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", area='" + area + '\'' +
                ", pricePerHour=" + pricePerHour +
                ", status='" + status + '\'' +
                ", config='" + config + '\'' +
                '}';
    }
}
