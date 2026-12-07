package com.caliber.services;

import com.caliber.models.Appointment;
import com.caliber.models.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Формирует список реально свободных слотов мастера на дату
 * с учётом длительности услуги.
 */
public class SlotService {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final LocalTime WORK_START = LocalTime.of(10, 0);
    private static final LocalTime WORK_END = LocalTime.of(19, 0);
    private static final int STEP_MINUTES = 30;

    private static SlotService instance;

    private SlotService() {}

    public static synchronized SlotService getInstance() {
        if (instance == null) instance = new SlotService();
        return instance;
    }

    public List<String> getAvailableSlots(String barberId, LocalDate date, int durationMinutes) {
        List<String> result = new ArrayList<>();
        LocalDateTime cursor = LocalDateTime.of(date, WORK_START);
        LocalDateTime endOfWorkday = LocalDateTime.of(date, WORK_END);

        while (!cursor.plusMinutes(durationMinutes).isAfter(endOfWorkday)) {
            String dateStr = cursor.format(DATE_FMT);
            String timeStr = cursor.toLocalTime().toString();
            if (timeStr.length() == 4) timeStr = "0" + timeStr; // 9:00 -> 09:00

            if (AppointmentService.getInstance()
                    .isTimeSlotAvailable(barberId, dateStr, timeStr, durationMinutes)) {
                result.add(timeStr);
            }
            cursor = cursor.plusMinutes(STEP_MINUTES);
        }
        return result;
    }
}