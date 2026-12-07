package com.caliber.models;

import java.io.Serializable;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String clientId;
    private String barberId;
    private String appointmentId;
    private int rating;
    private String comment;
    private String reviewDate;

    public Review(String id, String clientId, String barberId, String appointmentId,
                  int rating, String comment, String reviewDate) {
        this.id = id;
        this.clientId = clientId;
        this.barberId = barberId;
        this.appointmentId = appointmentId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = reviewDate;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public String getClientId() { return clientId; }
    public String getBarberId() { return barberId; }
    public String getAppointmentId() { return appointmentId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getReviewDate() { return reviewDate; }
}