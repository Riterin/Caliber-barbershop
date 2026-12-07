package com.caliber;

import com.caliber.models.Payment;
import com.caliber.services.DataStorage;
import com.caliber.services.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    private ReportService service;

    @BeforeEach
    void setUp() {
        service = ReportService.getInstance();
        DataStorage.getInstance().clearAll(); // Очищаем всё безопасно
    }

    @Test
    void report_FiltersByPeriod() {
        // ИСПОЛЬЗУЕМ addPayment() вместо getPayments().add()
        DataStorage.getInstance().addPayment(new Payment("P1", "A1", 1000, "Карта", "05.04.2026 12:00"));
        DataStorage.getInstance().addPayment(new Payment("P2", "A2", 500,  "Наличные", "15.03.2026 12:00"));
        DataStorage.getInstance().addPayment(new Payment("P3", "A3", 700,  "Карта", "25.04.2026 12:00"));

        ReportService.RevenueReport r = service.buildRevenueReport(
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));

        assertEquals(1700.0, r.total, 0.001);
        assertEquals(1700.0, r.byMethod.get("Карта"), 0.001);
        assertNull(r.byMethod.get("Наличные"));
    }

    @Test
    void report_EmptyWhenNoPayments() {
        ReportService.RevenueReport r = service.buildRevenueReport(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertEquals(0.0, r.total, 0.001);
        assertTrue(r.byBarber.isEmpty());
    }
}