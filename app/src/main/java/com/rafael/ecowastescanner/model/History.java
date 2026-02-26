package com.rafael.ecowastescanner.model;

public class History {
    private int id;
    private int wasteId;
    private String scanDate;
    private double latitude;
    private double longitude;

    public History(int id, int wasteId, String scanDate, double latitude, double longitude) {
        this.id = id;
        this.wasteId = wasteId;
        this.scanDate = scanDate;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public History(int wasteId, String scanDate, double latitude, double longitude) {
        this.wasteId = wasteId;
        this.scanDate = scanDate;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public History(int wasteId, String scanDate) {
        this.wasteId = wasteId;
        this.scanDate = scanDate;
        this.latitude = 0.0;
        this.longitude = 0.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getWasteId() { return wasteId; }
    public void setWasteId(int wasteId) { this.wasteId = wasteId; }

    public String getScanDate() { return scanDate; }
    public void setScanDate(String scanDate) { this.scanDate = scanDate; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}