package com.caliber.models;

import java.io.Serializable;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String clientId;
    private String barberId;
    private String serviceId;
    private String appointmentDate;
    private String endTime;
    private String status;
    private String cancellationReason;
    private int duration;

    public Appointment(String id, String clientId, String barberId, String serviceId,
                       String appointmentDate, String endTime, String status,
                       String cancellationReason, int duration) {
        this.id = id;
        this.clientId = clientId;
        this.barberId = barberId;
        this.serviceId = serviceId;
        this.appointmentDate = appointmentDate;
        this.endTime = endTime;
        this.status = status;
        this.cancellationReason = cancellationReason;
        this.duration = duration;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public String getClientId() { return clientId; }
    public String getBarberId() { return barberId; }
    public String getServiceId() { return serviceId; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public String getCancellationReason() { return cancellationReason; }
    public int getDuration() { return duration; }

    public void setStatus(String status) { this.status = status; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
}