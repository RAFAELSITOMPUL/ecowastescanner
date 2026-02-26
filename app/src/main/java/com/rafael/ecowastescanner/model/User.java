package com.rafael.ecowastescanner.model;

public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private int points;
    private String badge;

    public User(int id, String name, String email, String password, int points, String badge) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.points = points;
        this.badge = badge;
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.points = 0;
        this.badge = "Beginner";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
}