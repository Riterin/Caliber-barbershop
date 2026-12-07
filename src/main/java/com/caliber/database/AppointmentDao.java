package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Appointment;
import com.caliber.models.AppointmentStatus;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class AppointmentDao {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final String SELECT =
            "SELECT id, client_id, barber_id, service_id, appointment_date, "
                    + "to_char(end_time, 'HH24:MI') AS end_time, "
                    + "status, cancellation_reason, duration "
                    + "FROM appointments";
    private static final RowMapper<Appointment> MAP = rs -> new Appointment(
            rs.getString("id"),
            rs.getString("client_id"),
            rs.getString("barber_id"),
            rs.getString("service_id"),
            rs.getTimestamp("appointment_date").toLocalDateTime().format(FMT),
            rs.getString("end_time"),
            AppointmentStatus.fromTitle(rs.getString("status")),   // <— enum
            rs.getString("cancellation_reason"),
            rs.getInt("duration"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Appointment> findAll() {
        return db.query(SELECT + " ORDER BY appointment_date", MAP);
    }

    public Optional<Appointment> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", MAP, id);
    }

    public List<Appointment> findByClient(String clientId) {
        return db.query(SELECT + " WHERE client_id = ? ORDER BY appointment_date", MAP, clientId);
    }

    /** date в формате dd.MM.yyyy; null — все даты. */
    public List<Appointment> findByBarber(String barberId, String date) {
        if (date == null) {
            return db.query(SELECT + " WHERE barber_id = ? ORDER BY appointment_date",
                    MAP, barberId);
        }
        LocalDateTime day = parse(date + " 00:00");
        return db.query(SELECT + " WHERE barber_id = ? AND appointment_date >= ? "
                        + "AND appointment_date < ? ORDER BY appointment_date",
                MAP, barberId, Timestamp.valueOf(day), Timestamp.valueOf(day.plusDays(1)));
    }

    public boolean isSlotAvailable(String barberId, String startDateTime, int durationMin) {
        LocalDateTime start = parse(startDateTime);
        LocalDateTime end = start.plusMinutes(durationMin);
        List<Integer> r = db.query(
                "SELECT COUNT(*) AS cnt FROM appointments "
                        + "WHERE barber_id = ? AND status <> 'отменена' "
                        + "AND appointment_date < ? "
                        + "AND appointment_date + (duration * INTERVAL '1 minute') > ?",
                rs -> rs.getInt("cnt"), barberId,
                Timestamp.valueOf(end), Timestamp.valueOf(start));
        return r.get(0) == 0;
    }

    public void insert(Appointment a) {
        db.update(
                "INSERT INTO appointments (id, client_id, barber_id, service_id, " +
                        "appointment_date, end_time, status, cancellation_reason, duration) " +
                        "VALUES (?,?,?,?,?,CAST(? AS TIME),?,?,?)",
                a.getId(),
                a.getClientId(),
                a.getBarberId(),
                a.getServiceId(),
                Timestamp.valueOf(parse(a.getAppointmentDate())),
                a.getEndTime(),
                a.getStatus().getTitle(),
                a.getCancellationReason(),
                a.getDuration());
    }

    public int updateStatus(String id, AppointmentStatus status, String reason) {   // <— enum
        return db.update("UPDATE appointments SET status = ?, "
                        + "cancellation_reason = COALESCE(?, cancellation_reason) WHERE id = ?",
                status.getTitle(), reason, id);
    }

    public int delete(String id) {
        return db.update("DELETE FROM appointments WHERE id = ?", id);
    }

    private static LocalDateTime parse(String s) {
        try {
            return LocalDateTime.parse(s, FMT);
        } catch (DateTimeParseException e) {
            throw new DatabaseException.QueryFailed(
                    "Неверный формат даты (нужен dd.MM.yyyy HH:mm): " + s, null);
        }
    }
}