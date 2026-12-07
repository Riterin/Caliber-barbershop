package com.caliber.database;

import com.caliber.models.*;
import com.caliber.models.AppointmentStatus;

public class DbCheck {
    public static void main(String[] args) {
        DatabaseManager db = DatabaseManager.getInstance();
        System.out.println("Соединение: " + (db.testConnection() ? "OK" : "ОШИБКА"));
        db.initSchema();

        UserDao users = new UserDao();
        BarberDao barbers = new BarberDao();
        ServiceDao services = new ServiceDao();
        AppointmentDao appointments = new AppointmentDao();

        // 1. Пользователь-клиент (id будет UUID)
        User client = new User("test_client", "123", "Тест Клиент",
                "+70000000001", "client@test.ru", "client");
        users.insert(client);

        // 2. Мастер
        barbers.insert(new Barber("T_B1", "Тест Мастер", "Стрижка",
                "+70000000000", "2024-01-01", 4.5));

        // 3. Услуга
        services.insert(new Service("T_S1", "Тест услуга", "описание", 500, 30, "Стрижка"));

        // 4. Запись: clientId = User.id, barberId = B...
        appointments.insert(new Appointment("T_A1", client.getId(), "T_B1", "T_S1",
                "10.10.2026 12:00", "12:30", AppointmentStatus.ОЖИДАЕТ, null, 30));

        System.out.println("Слот 12:15 свободен? "
                + appointments.isSlotAvailable("T_B1", "10.10.2026 12:15", 30));
        System.out.println("Записи мастера: "
                + appointments.findByBarber("T_B1", "10.10.2026").size());

        try {
            barbers.delete("T_B1"); // FK RESTRICT
        } catch (DatabaseException.IntegrityViolation e) {
            System.out.println("Ожидаемая ошибка целостности: " + e.getSqlState());
        }

        // Чистка в правильном порядке
        appointments.delete("T_A1");
        services.delete("T_S1");
        barbers.delete("T_B1");
        users.deleteByLogin("test_client");
        System.out.println("Готово");
    }
}