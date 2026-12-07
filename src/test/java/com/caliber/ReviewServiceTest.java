package com.caliber;

import com.caliber.models.Appointment;
import com.caliber.models.AppointmentStatus;
import com.caliber.models.Barber;
import com.caliber.services.AppointmentService;
import com.caliber.services.DataStorage;
import com.caliber.services.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReviewServiceTest {
    private ReviewService service;

    @BeforeEach
    void setUp() {
        service = ReviewService.getInstance();
        DataStorage ds = DataStorage.getInstance();

        ds.clearAll(); // Очищаем списки

        // ИСПОЛЬЗУЕМ addBarber() вместо getBarbers().add()
        ds.addBarber(new Barber("B001", "Тест Мастер", "Стрижка", "", "2024-01-01", 0.0));
    }

    private Appointment paidAppointment() {
        Appointment a = AppointmentService.getInstance()
                .createAppointment("CL001", "B001", "S001", "22.04.2026 10:00", 40);
        AppointmentService.getInstance()
                .updateStatus(a.getId(), AppointmentStatus.ОПЛАЧЕНА, null);
        return a;
    }

    @Test
    void addReview_UpdatesRating() {
        Appointment a = paidAppointment();
        service.addReview("CL001", "B001", a.getId(), 5, "Отлично");
        assertEquals(5.0, DataStorage.getInstance().findBarber("B001").getRating(), 0.001);
    }

    @Test
    void addReview_ThrowsWhenNotPaid() {
        Appointment a = AppointmentService.getInstance()
                .createAppointment("CL001", "B001", "S001", "22.04.2026 10:00", 40);
        assertThrows(IllegalStateException.class,
                () -> service.addReview("CL001", "B001", a.getId(), 5, "Отлично"));
    }

    @Test
    void addReview_RejectsInvalidRating() {
        Appointment a = paidAppointment();
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("CL001", "B001", a.getId(), 6, "Ошибка"));
    }

    @Test
    void addReview_RejectsEmptyComment() {
        Appointment a = paidAppointment();
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("CL001", "B001", a.getId(), 5, "   "));
    }
}