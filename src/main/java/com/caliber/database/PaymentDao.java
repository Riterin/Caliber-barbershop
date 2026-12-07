package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Payment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PaymentDao {
    // payment_date хранится как TIMESTAMP, в модели — строка "yyyy-MM-dd HH:mm"
    private static final String SELECT =
            "SELECT id, appointment_id, amount::float8 AS amount, payment_method, "
          + "to_char(payment_date, 'YYYY-MM-DD HH24:MI') AS payment_date FROM payments";
    private static final RowMapper<Payment> MAP = rs -> new Payment(
            rs.getString("id"), rs.getString("appointment_id"), rs.getDouble("amount"),
            rs.getString("payment_method"), rs.getString("payment_date"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Payment> findAll() { return db.query(SELECT + " ORDER BY payment_date", MAP); }

    public void insert(Payment p) {
        db.update("INSERT INTO payments (id, appointment_id, amount, payment_method, payment_date) "
                + "VALUES (?,?,?,?,CAST(? AS TIMESTAMP))",
                p.getId(), p.getAppointmentId(), p.getAmount(), p.getPaymentMethod(), p.getPaymentDate());
    }

    public double totalRevenue() {
        return db.query("SELECT COALESCE(SUM(amount), 0)::float8 AS total FROM payments",
                rs -> rs.getDouble("total")).get(0);
    }

    /** Выручка по мастерам (JOIN + GROUP BY) — для отчётов и анализа EXPLAIN. */
    public Map<String, Double> revenueByBarber() {
        Map<String, Double> result = new LinkedHashMap<>();
        db.query("SELECT b.full_name, SUM(p.amount)::float8 AS revenue "
               + "FROM payments p "
               + "JOIN appointments a ON a.id = p.appointment_id "
               + "JOIN barbers b ON b.id = a.barber_id "
               + "GROUP BY b.full_name ORDER BY revenue DESC",
                rs -> { result.put(rs.getString("full_name"), rs.getDouble("revenue")); return null; });
        return result;
    }
}
