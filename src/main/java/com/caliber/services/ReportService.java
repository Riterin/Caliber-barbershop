package com.caliber.services;

import com.caliber.models.Appointment;
import com.caliber.models.Barber;
import com.caliber.models.Payment;
import com.caliber.models.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Отчёт по выручке за период с разбивкой по мастерам, услугам и способам оплаты.
 */
public class ReportService {
    private static ReportService instance;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private ReportService() {}

    public static synchronized ReportService getInstance() {
        if (instance == null) instance = new ReportService();
        return instance;
    }

    public RevenueReport buildRevenueReport(LocalDate from, LocalDate to) {
        Map<String, Double> byBarber = new LinkedHashMap<>();
        Map<String, Double> byService = new LinkedHashMap<>();
        Map<String, Double> byMethod = new LinkedHashMap<>();
        double total = 0.0;

        for (Payment p : DataStorage.getInstance().getPayments()) {
            LocalDate payDate = LocalDate.parse(p.getPaymentDate().substring(0, 10), FMT);
            if (payDate.isBefore(from) || payDate.isAfter(to)) continue;

            total += p.getAmount();
            byMethod.merge(p.getPaymentMethod(), p.getAmount(), Double::sum);

            Appointment a = findAppointment(p.getAppointmentId());
            if (a == null) continue;

            Barber barber = DataStorage.getInstance().findBarber(a.getBarberId());
            if (barber != null) {
                byBarber.merge(barber.getFullName(), p.getAmount(), Double::sum);
            }

            Service service = DataStorage.getInstance().findService(a.getServiceId());
            if (service != null) {
                byService.merge(service.getName(), p.getAmount(), Double::sum);
            }
        }

        return new RevenueReport(from, to, total, byBarber, byService, byMethod);
    }

    private Appointment findAppointment(String id) {
        for (Appointment a : DataStorage.getInstance().getAppointments()) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }

    public static class RevenueReport {
        public final LocalDate from;
        public final LocalDate to;
        public final double total;
        public final Map<String, Double> byBarber;
        public final Map<String, Double> byService;
        public final Map<String, Double> byMethod;

        public RevenueReport(LocalDate from, LocalDate to, double total,
                             Map<String, Double> byBarber,
                             Map<String, Double> byService,
                             Map<String, Double> byMethod) {
            this.from = from;
            this.to = to;
            this.total = total;
            this.byBarber = byBarber;
            this.byService = byService;
            this.byMethod = byMethod;
        }
    }
}