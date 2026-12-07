package com.caliber.services;

import com.caliber.models.Appointment;
import com.caliber.models.AppointmentStatus;
import com.caliber.models.Barber;
import com.caliber.models.Review;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Добавление отзыва и пересчёт рейтинга мастера.
 */
public class ReviewService {
    private static ReviewService instance;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private ReviewService() {}

    public static synchronized ReviewService getInstance() {
        if (instance == null) instance = new ReviewService();
        return instance;
    }

    public Review addReview(String clientId, String barberId, String appointmentId,
                            int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Комментарий обязателен");
        }

        Appointment appointment = findAppointment(appointmentId);
        if (appointment == null || appointment.getStatus() != AppointmentStatus.ОПЛАЧЕНА) {
            throw new IllegalStateException("Отзыв можно оставить только после оплаты услуги");
        }

        Review review = new Review(
                "R" + UUID.randomUUID(),
                clientId,
                barberId,
                appointmentId,
                rating,
                comment.trim(),
                LocalDateTime.now().format(FMT)
        );
        DataStorage.getInstance().addReview(review);
        recalcBarberRating(barberId);
        return review;
    }

    public void recalcBarberRating(String barberId) {
        double rating = AppointmentService.getInstance().getRating(barberId);
        Barber barber = DataStorage.getInstance().findBarber(barberId);
        if (barber != null) {
            barber.setRating(rating);
            DataStorage.getInstance().saveAll();
        }
    }

    private Appointment findAppointment(String id) {
        List<Appointment> all = DataStorage.getInstance().getAppointments();
        for (Appointment a : all) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }
}