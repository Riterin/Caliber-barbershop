package com.caliber.models;

import java.io.Serializable;

public class Barber implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String fullName;
    private String specialization;
    private String phone;
    private String hireDate;
    private double rating;

    public Barber(String id, String fullName, String specialization, String phone, String hireDate, double rating) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
        this.hireDate = hireDate;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getSpecialization() { return specialization; }
    public String getPhone() { return phone; }
    public String getHireDate() { return hireDate; }
    public double getRating() { return rating; }

    public void setRating(double rating) { this.rating = rating; }

    @Override
    public String toString() {
        return fullName + " (" + specialization + ")";
    }
}