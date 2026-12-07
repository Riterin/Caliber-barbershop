package com.caliber.services;

import com.caliber.models.*;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataStorage {
    private static final Logger LOG = Logger.getLogger(DataStorage.class.getName());
    private static volatile DataStorage instance;

    private List<User> users;
    private List<Client> clients;
    private List<Barber> barbers;
    private List<Service> services;
    private List<Appointment> appointments;
    private List<Payment> payments;
    private List<Review> reviews;

    private final String DATA_FILE = "data.dat";

    private DataStorage() {
        users = new ArrayList<>();
        clients = new ArrayList<>();
        barbers = new ArrayList<>();
        services = new ArrayList<>();
        appointments = new ArrayList<>();
        payments = new ArrayList<>();
        reviews = new ArrayList<>();
    }

    public static DataStorage getInstance() {
        if (instance == null) {
            synchronized (DataStorage.class) {
                if (instance == null) instance = new DataStorage();
            }
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    public void loadAll() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            Object[] data = (Object[]) ois.readObject();
            users        = (List<User>) data[0];
            clients      = (List<Client>) data[1];
            barbers      = (List<Barber>) data[2];
            services     = (List<Service>) data[3];
            appointments = (List<Appointment>) data[4];
            payments     = (List<Payment>) data[5];
            reviews      = (List<Review>) data[6];
            LOG.info("Загружено: users=" + users.size() + ", appointments=" + appointments.size());
        } catch (FileNotFoundException e) {
            LOG.info("Файл data.dat не найден, создаются тестовые данные");
            createDefaultData();
            saveAll();
        } catch (IOException | ClassNotFoundException e) {
            LOG.log(Level.SEVERE, "Ошибка загрузки data.dat, используются тестовые данные", e);
            createDefaultData();
            saveAll();
        }
    }

    public void saveAll() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            Object[] data = {users, clients, barbers, services, appointments, payments, reviews};
            oos.writeObject(data);
            LOG.fine("Сохранено: users=" + users.size() + ", appointments=" + appointments.size());
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Ошибка сохранения data.dat", e);
        }
    }

    private void createDefaultData() {
        users.add(new User("owner",  "123", "Иван Владелец", "+79991234567", "owner@caliber.ru", "owner"));
        users.add(new User("barber", "123", "Петр Мастер",   "+79992345678", "barber@caliber.ru", "barber"));
        users.add(new User("client", "123", "Анна Клиент",   "+79993456789", "client@mail.ru",   "client"));

        barbers.add(new Barber("B001", "Алексей Стрижков", "Стрижка",   "+79991111111", "2023-01-15", 4.8));
        barbers.add(new Barber("B002", "Дмитрий Бородов",  "Борода",    "+79992222222", "2023-03-20", 4.6));
        barbers.add(new Barber("B003", "Сергей Комплекс",  "Комплекс",  "+79993333333", "2023-06-01", 4.9));

        services.add(new Service("S001", "Классическая стрижка", "Стрижка ножницами", 800, 40, "Стрижка"));
        services.add(new Service("S002", "Стрижка машинкой", "Стрижка машинкой с переходом", 700, 30, "Стрижка"));
        services.add(new Service("S003", "Оформление бороды", "Моделирование формы бороды", 600, 30, "Борода"));
        services.add(new Service("S004", "Горячее бритьё", "Бритьё опасной бритвой", 800, 40, "Борода"));
        services.add(new Service("S005", "Стрижка + борода", "Комплексная услуга", 1500, 70, "Комплекс"));
        services.add(new Service("S006", "Полный груминг", "Комплексный уход", 2200, 90, "Комплекс"));
        services.add(new Service("S007", "Восстановление волос", "Маска для волос", 500, 25, "Уход"));
        services.add(new Service("S008", "Масло для бороды", "Аромамасло для бороды", 400, 15, "Уход"));

        clients.add(new Client("CL001", "Иван Петров", "+79994445555", "ivan@mail.ru", "1990-05-10"));
        clients.add(new Client("CL002", "Михаил Сидоров", "+79995556666", "misha@mail.ru", "1985-08-20"));

        reviews.add(new Review("R001", "CL001", "B001", "A001", 5, "Отличная стрижка!", "2024-01-10 12:00"));
        reviews.add(new Review("R002", "CL002", "B003", "A002", 5, "Лучший мастер!", "2024-01-15 14:00"));
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }
    public List<Client> getClients() {
        return Collections.unmodifiableList(clients);
    }
    public List<Barber> getBarbers() {
        return Collections.unmodifiableList(barbers);
    }
    public List<Service> getServices() {
        return Collections.unmodifiableList(services);
    }
    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }
    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    // Мутирующие геттеры только для внутреннего использования
    List<User> usersInternal() { return users; }
    List<Client> clientsInternal() { return clients; }
    List<Barber> barbersInternal() { return barbers; }
    List<Service> servicesInternal() { return services; }
    List<Appointment> appointmentsInternal() { return appointments; }
    List<Payment> paymentsInternal() { return payments; }
    List<Review> reviewsInternal() { return reviews; }

    public void addClient(Client client) { clients.add(client); saveAll(); }
    public void addBarber(Barber barber) { barbers.add(barber); saveAll(); }
    public void addService(Service service) { services.add(service); saveAll(); }
    public void addAppointment(Appointment appointment) { appointments.add(appointment); saveAll(); }
    public void addPayment(Payment payment) { payments.add(payment); saveAll(); }
    public void addReview(Review review) { reviews.add(review); saveAll(); }

    public void removeService(Service service) { services.remove(service); saveAll(); }
    public void removeBarber(Barber barber) { barbers.remove(barber); saveAll(); }

    public Service findService(String id) {
        for (Service s : services) if (s.getId().equals(id)) return s;
        return null;
    }

    public Barber findBarber(String id) {
        for (Barber b : barbers) if (b.getId().equals(id)) return b;
        return null;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Payment p : payments) total += p.getAmount();
        return total;
    }

    public void clearAll() {
        users.clear();
        clients.clear();
        barbers.clear();
        services.clear();
        appointments.clear();
        payments.clear();
        reviews.clear();
    }
}