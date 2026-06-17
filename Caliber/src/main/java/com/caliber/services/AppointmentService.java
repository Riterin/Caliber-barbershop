package com.caliber.services;

import com.caliber.*;
import com.caliber.models.Appointment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.caliber.models.*;

public class AppointmentService {
    private static AppointmentService instance;

    private AppointmentService() {}

    public static AppointmentService getInstance() {
        if (instance == null) {
            instance = new AppointmentService();
        }
        return instance;
    }

    public boolean isTimeSlotAvailable(String barberId, String date, String startTime, int duration) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        LocalDateTime newStart = LocalDateTime.parse(date + " " + startTime, formatter);
        LocalDateTime newEnd = newStart.plusMinutes(duration);

        List<Appointment> appointments = DataStorage.getInstance().getAppointments();

        for (Appointment a : appointments) {
            if (a.getStatus().equals("отменена")) continue;
            if (!a.getBarberId().equals(barberId)) continue;
            if (!a.getAppointmentDate().substring(0, 10).equals(date)) continue;

            LocalDateTime existingStart = LocalDateTime.parse(a.getAppointmentDate(), formatter);
            LocalDateTime existingEnd = existingStart.plusMinutes(a.getDuration());

            if (newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart)) {
                return false;
            }
        }
        return true;
    }

    public Appointment createAppointment(String clientId, String barberId, String serviceId,
                                         String appointmentDate, int duration) {
        String id = "A" + System.currentTimeMillis();
        String endTime = LocalDateTime.parse(appointmentDate,
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                .plusMinutes(duration)
                .format(DateTimeFormatter.ofPattern("HH:mm"));

        Appointment appointment = new Appointment(id, clientId, barberId, serviceId,
                appointmentDate, endTime, "ожидает", null, duration);

        DataStorage.getInstance().addAppointment(appointment);
        return appointment;
    }

    public boolean updateStatus(String appointmentId, String newStatus, String reason) {
        List<Appointment> appointments = DataStorage.getInstance().getAppointments();
        for (Appointment a : appointments) {
            if (a.getId().equals(appointmentId)) {
                a.setStatus(newStatus);
                if (reason != null) {
                    a.setCancellationReason(reason);
                }
                DataStorage.getInstance().saveAll();
                return true;
            }
        }
        return false;
    }

    public List<Appointment> getAppointmentsByBarber(String barberId, String date) {
        List<Appointment> result = new java.util.ArrayList<>();
        List<Appointment> all = DataStorage.getInstance().getAppointments();
        for (Appointment a : all) {
            if (a.getBarberId().equals(barberId)) {
                if (date == null || a.getAppointmentDate().startsWith(date)) {
                    result.add(a);
                }
            }
        }
        return result;
    }

    public List<Appointment> getAppointmentsByClient(String clientId) {
        List<Appointment> result = new java.util.ArrayList<>();
        List<Appointment> all = DataStorage.getInstance().getAppointments();
        for (Appointment a : all) {
            if (a.getClientId().equals(clientId)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> getAllAppointments() {
        return DataStorage.getInstance().getAppointments();
    }

    public double getRating(String barberId) {
        List<Review> reviews = DataStorage.getInstance().getReviews();
        double total = 0;
        int count = 0;
        for (Review r : reviews) {
            if (r.getBarberId().equals(barberId)) {
                total += r.getRating();
                count++;
            }
        }
        if (count == 0) return 0.0;
        return Math.round((total / count) * 10) / 10.0;
    }
}