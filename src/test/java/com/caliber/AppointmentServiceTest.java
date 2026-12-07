package com.caliber;

import com.caliber.models.Appointment;
import com.caliber.models.AppointmentStatus;
import com.caliber.models.Review;
import com.caliber.services.AppointmentService;
import com.caliber.services.DataStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        service = AppointmentService.getInstance();
        DataStorage.getInstance().clearAll(); // Очищаем всё безопасно
    }

    @Test
    void slotIsAvailable_WhenNoAppointments() {
        assertTrue(service.isTimeSlotAvailable("B001", "22.04.2026", "10:00", 40));
    }

    @Test
    void slotIsBusy_WhenOverlapsExisting() {
        service.createAppointment("CL001", "B001", "S001", "22.04.2026 10:00", 40);
        assertFalse(service.isTimeSlotAvailable("B001", "22.04.2026", "10:20", 30));
    }

    @Test
    void slotIsAvailable_AfterCancellation() {
        Appointment a = service.createAppointment("CL001", "B001", "S001", "22.04.2026 10:00", 40);
        service.updateStatus(a.getId(), AppointmentStatus.ОТМЕНЕНА, "тест");
        assertTrue(service.isTimeSlotAvailable("B001", "22.04.2026", "10:00", 40));
    }

    @Test
    void ratingIsAverageOfReviews() {
        // ИСПОЛЬЗУЕМ addReview() вместо getReviews().add()
        DataStorage.getInstance().addReview(new Review("R1", "CL1", "B001", "A1", 5, "", ""));
        DataStorage.getInstance().addReview(new Review("R2", "CL2", "B001", "A2", 4, "", ""));

        assertEquals(4.5, service.getRating("B001"), 0.001);
    }
}