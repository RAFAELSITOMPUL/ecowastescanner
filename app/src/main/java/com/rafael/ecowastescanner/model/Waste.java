package com.rafael.ecowastescanner.model;

public class Waste {
    private int id;
    private String name;
    private String category;
    private double weight;
    private String qrCode;
    private byte[] image; // Untuk menyimpan foto sampah dalam bentuk byte array

    public Waste(int id, String name, String category, double weight, String qrCode, byte[] image) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.weight = weight;
        this.qrCode = qrCode;
        this.image = image;
    }

    public Waste(String name, String category, double weight, String qrCode, byte[] image) {
        this.name = name;
        this.category = category;
        this.weight = weight;
        this.qrCode = qrCode;
        this.image = image;
    }

    // Constructor lama agar tidak error
    public Waste(int id, String name, String category, double weight, String qrCode) {
        this(id, name, category, weight, qrCode, null);
    }

    public Waste(String name, String category, double weight, String qrCode) {
        this(name, category, weight, qrCode, null);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }
}