package com.caliber.services;

import com.caliber.models.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AppointmentService {
    private static final Logger LOG = Logger.getLogger(AppointmentService.class.getName());
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static AppointmentService instance;

    private AppointmentService() {}

    public static synchronized AppointmentService getInstance() {
        if (instance == null) instance = new AppointmentService();
        return instance;
    }

    public boolean isTimeSlotAvailable(String barberId, String date, String startTime, int duration) {
        LOG.info(() -> "Проверка слота: barber=" + barberId + ", date=" + date
                + ", time=" + startTime + ", duration=" + duration);
        LocalDateTime newStart;
        try {
            newStart = LocalDateTime.parse(date + " " + startTime, FMT);
        } catch (DateTimeParseException e) {
            LOG.log(Level.SEVERE, "Ошибка разбора даты/времени: '" + date + " " + startTime + "'", e);
            throw e;
        }
        LocalDateTime newEnd = newStart.plusMinutes(duration);

        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getStatus() == AppointmentStatus.ОТМЕНЕНА) continue;
            if (!a.getBarberId().equals(barberId)) continue;
            if (!a.getAppointmentDate().substring(0, 10).equals(date)) continue;

            LocalDateTime existingStart = LocalDateTime.parse(a.getAppointmentDate(), FMT);
            LocalDateTime existingEnd = existingStart.plusMinutes(a.getDuration());

            if (newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart)) {
                return false;
            }
        }
        return true;
    }

    public Appointment createAppointment(String clientId, String barberId, String serviceId,
                                         String appointmentDate, int duration) {
        String id = "A" + UUID.randomUUID();
        String endTime = LocalDateTime.parse(appointmentDate, FMT)
                .plusMinutes(duration)
                .format(DateTimeFormatter.ofPattern("HH:mm"));
        Appointment a = new Appointment(id, clientId, barberId, serviceId,
                appointmentDate, endTime, AppointmentStatus.ОЖИДАЕТ, null, duration);
        DataStorage.getInstance().addAppointment(a);
        return a;
    }

    public boolean updateStatus(String appointmentId, AppointmentStatus newStatus, String reason) {
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getId().equals(appointmentId)) {
                a.setStatus(newStatus);
                if (reason != null) a.setCancellationReason(reason);
                DataStorage.getInstance().saveAll();
                return true;
            }
        }
        return false;
    }

    /** Отмена записи клиентом. Отменять можно только записи в статусе «ожидает». */
    public boolean cancelByClient(String appointmentId, String clientId, String reason) {
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getId().equals(appointmentId) && a.getClientId().equals(clientId)) {
                if (a.getStatus() != AppointmentStatus.ОЖИДАЕТ) return false;
                a.setStatus(AppointmentStatus.ОТМЕНЕНА);
                a.setCancellationReason(reason);
                DataStorage.getInstance().saveAll();
                return true;
            }
        }
        return false;
    }

    public Appointment getAppointmentByClient(String appointmentId, String clientId) {
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getId().equals(appointmentId) && a.getClientId().equals(clientId)) return a;
        }
        return null;
    }

    public List<Appointment> getAppointmentsByBarber(String barberId, String date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getBarberId().equals(barberId)) {
                if (date == null || a.getAppointmentDate().startsWith(date)) result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> getAppointmentsByClient(String clientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getClientId().equals(clientId)) result.add(a);
        }
        return result;
    }

    public List<Appointment> getAllAppointments() {
        return DataStorage.getInstance().getAppointments();
    }

    public double getRating(String barberId) {
        double total = 0;
        int count = 0;
        for (Review r : DataStorage.getInstance().getReviews()) {
            if (r.getBarberId().equals(barberId)) {
                total += r.getRating();
                count++;
            }
        }
        return count == 0 ? 0.0 : Math.round((total / count) * 10) / 10.0;
    }

    public boolean updateStatus(String appointmentId, String newStatus, String reason) {
        return updateStatus(appointmentId, AppointmentStatus.fromTitle(newStatus), reason);
    }
}