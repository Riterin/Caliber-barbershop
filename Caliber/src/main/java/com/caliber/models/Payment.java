package com.caliber.models;

import java.io.Serializable;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String appointmentId;
    private double amount;
    private String paymentMethod;
    private String paymentDate;

    public Payment(String id, String appointmentId, double amount, String paymentMethod, String paymentDate) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public String getAppointmentId() { return appointmentId; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentDate() { return paymentDate; }
}