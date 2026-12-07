package com.example.caliber;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ╔══════════════════════════════════════════════════════════╗
 *  CaliperApp — Информационная система барбер-шопа «Caliber»
 *  JavaFX 17, хранение в JSON-файле (без SQL)
 *
 *  VM options (IntelliJ IDEA):
 *    --module-path <путь-до-javafx/lib>
 *    --add-modules javafx.controls,javafx.fxml
 *
 *  Файл БД: caliper_data.json (рядом с jar/классами)
 * ╚══════════════════════════════════════════════════════════╝
 */
public class CaliperApp extends Application {

    // ═══════════════════════════ ПУТЬ К ФАЙЛУ БД ══════════════
    private static final String DB_FILE = "caliper_data.json";

    // ═══════════════════════════ СЧЁТЧИКИ ID ══════════════════
    private final AtomicInteger clientIdSeq      = new AtomicInteger(100);
    private final AtomicInteger barberIdSeq      = new AtomicInteger(10);
    private final AtomicInteger serviceIdSeq     = new AtomicInteger(20);
    private final AtomicInteger appointmentIdSeq = new AtomicInteger(50);

    // ═══════════════════════════ МОДЕЛИ ═══════════════════════

    public static class Client {
        private final IntegerProperty id        = new SimpleIntegerProperty();
        private final StringProperty  fullName  = new SimpleStringProperty();
        private final StringProperty  phone     = new SimpleStringProperty();
        private final StringProperty  email     = new SimpleStringProperty();
        private final StringProperty  birthDate = new SimpleStringProperty();

        public Client(int id, String name, String phone, String email, String birth) {
            this.id.set(id); fullName.set(name); this.phone.set(phone);
            this.email.set(email); birthDate.set(birth);
        }
        public int    getId()        { return id.get(); }
        public String getFullName()  { return fullName.get(); }
        public String getPhone()     { return phone.get(); }
        public String getEmail()     { return email.get(); }
        public String getBirthDate() { return birthDate.get(); }
        public IntegerProperty idProperty()        { return id; }
        public StringProperty  fullNameProperty()  { return fullName; }
        public StringProperty  phoneProperty()     { return phone; }
        public StringProperty  emailProperty()     { return email; }
        public StringProperty  birthDateProperty() { return birthDate; }
        @Override public String toString() { return fullName.get() + " | " + phone.get(); }
    }

    public static class Barber {
        private final IntegerProperty id             = new SimpleIntegerProperty();
        private final StringProperty  fullName       = new SimpleStringProperty();
        private final StringProperty  specialization = new SimpleStringProperty();
        private final StringProperty  phone          = new SimpleStringProperty();
        private final DoubleProperty  rating         = new SimpleDoubleProperty();

        public Barber(int id, String name, String spec, String phone, double rating) {
            this.id.set(id); fullName.set(name); specialization.set(spec);
            this.phone.set(phone); this.rating.set(rating);
        }
        public int    getId()             { return id.get(); }
        public String getFullName()       { return fullName.get(); }
        public String getSpecialization() { return specialization.get(); }
        public String getPhone()          { return phone.get(); }
        public double getRating()         { return rating.get(); }
        public IntegerProperty idProperty()             { return id; }
        public StringProperty  fullNameProperty()       { return fullName; }
        public StringProperty  specializationProperty() { return specialization; }
        public StringProperty  phoneProperty()          { return phone; }
        public DoubleProperty  ratingProperty()         { return rating; }
        public String getRatingStars() {
            int r = (int) Math.round(rating.get());
            r = Math.max(0, Math.min(5, r));
            return "★".repeat(r) + "☆".repeat(5 - r);
        }
        @Override public String toString() { return fullName.get(); }
    }

    public static class Service {
        private final IntegerProperty id          = new SimpleIntegerProperty();
        private final StringProperty  name        = new SimpleStringProperty();
        private final DoubleProperty  price       = new SimpleDoubleProperty();
        private final IntegerProperty durationMin = new SimpleIntegerProperty();
        private final StringProperty  category    = new SimpleStringProperty();

        public Service(int id, String name, double price, int dur, String cat) {
            this.id.set(id); this.name.set(name); this.price.set(price);
            durationMin.set(dur); category.set(cat);
        }
        public int    getId()          { return id.get(); }
        public String getName()        { return name.get(); }
        public double getPrice()       { return price.get(); }
        public int    getDurationMin() { return durationMin.get(); }
        public String getCategory()    { return category.get(); }
        public IntegerProperty idProperty()          { return id; }
        public StringProperty  nameProperty()        { return name; }
        public DoubleProperty  priceProperty()       { return price; }
        public IntegerProperty durationMinProperty() { return durationMin; }
        public StringProperty  categoryProperty()    { return category; }
        @Override public String toString() { return name.get() + "  —  " + (int) price.get() + " ₽"; }
    }

    public static class Appointment {
        private final IntegerProperty id          = new SimpleIntegerProperty();
        private final StringProperty  clientName  = new SimpleStringProperty();
        private final StringProperty  barberName  = new SimpleStringProperty();
        private final StringProperty  serviceName = new SimpleStringProperty();
        private final StringProperty  dateTime    = new SimpleStringProperty();
        private final StringProperty  status      = new SimpleStringProperty();
        private final DoubleProperty  price       = new SimpleDoubleProperty();

        public Appointment(int id, String client, String barber,
                           String service, String dt, String status, double price) {
            this.id.set(id); clientName.set(client); barberName.set(barber);
            serviceName.set(service); dateTime.set(dt); this.status.set(status);
            this.price.set(price);
        }
        public int    getId()          { return id.get(); }
        public String getClientName()  { return clientName.get(); }
        public String getBarberName()  { return barberName.get(); }
        public String getServiceName() { return serviceName.get(); }
        public String getDateTime()    { return dateTime.get(); }
        public String getStatus()      { return status.get(); }
        public double getPrice()       { return price.get(); }
        public IntegerProperty idProperty()          { return id; }
        public StringProperty  clientNameProperty()  { return clientName; }
        public StringProperty  barberNameProperty()  { return barberName; }
        public StringProperty  serviceNameProperty() { return serviceName; }
        public StringProperty  dateTimeProperty()    { return dateTime; }
        public StringProperty  statusProperty()      { return status; }
        public DoubleProperty  priceProperty()       { return price; }
    }

    // ═══════════════════════════ БАЗА ДАННЫХ В ПАМЯТИ ═════════
    private final ObservableList<Client>      clients      = FXCollections.observableArrayList();
    private final ObservableList<Barber>      barbers      = FXCollections.observableArrayList();
    private final ObservableList<Service>     services     = FXCollections.observableArrayList();
    private final ObservableList<Appointment> appointments = FXCollections.observableArrayList();

    // ══════════════════════════════════════════════════════════
    // JSON-хранилище (без внешних библиотек, только стандартный Java)
    // ══════════════════════════════════════════════════════════

    /** Сохранить все данные в JSON-файл */
    private void saveToFile() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("{\n");

            // Счётчики
            sb.append("  \"sequences\": {\n");
            sb.append("    \"client\": ").append(clientIdSeq.get()).append(",\n");
            sb.append("    \"barber\": ").append(barberIdSeq.get()).append(",\n");
            sb.append("    \"service\": ").append(serviceIdSeq.get()).append(",\n");
            sb.append("    \"appointment\": ").append(appointmentIdSeq.get()).append("\n");
            sb.append("  },\n");

            // Клиенты
            sb.append("  \"clients\": [\n");
            for (int i = 0; i < clients.size(); i++) {
                Client c = clients.get(i);
                sb.append("    {\"id\":").append(c.getId())
                  .append(",\"fullName\":").append(jsonStr(c.getFullName()))
                  .append(",\"phone\":").append(jsonStr(c.getPhone()))
                  .append(",\"email\":").append(jsonStr(c.getEmail()))
                  .append(",\"birthDate\":").append(jsonStr(c.getBirthDate()))
                  .append("}");
                if (i < clients.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ],\n");

            // Мастера
            sb.append("  \"barbers\": [\n");
            for (int i = 0; i < barbers.size(); i++) {
                Barber b = barbers.get(i);
                sb.append("    {\"id\":").append(b.getId())
                  .append(",\"fullName\":").append(jsonStr(b.getFullName()))
                  .append(",\"specialization\":").append(jsonStr(b.getSpecialization()))
                  .append(",\"phone\":").append(jsonStr(b.getPhone()))
                  .append(",\"rating\":").append(b.getRating())
                  .append("}");
                if (i < barbers.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ],\n");

            // Услуги
            sb.append("  \"services\": [\n");
            for (int i = 0; i < services.size(); i++) {
                Service s = services.get(i);
                sb.append("    {\"id\":").append(s.getId())
                  .append(",\"name\":").append(jsonStr(s.getName()))
                  .append(",\"price\":").append(s.getPrice())
                  .append(",\"durationMin\":").append(s.getDurationMin())
                  .append(",\"category\":").append(jsonStr(s.getCategory()))
                  .append("}");
                if (i < services.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ],\n");

            // Записи
            sb.append("  \"appointments\": [\n");
            for (int i = 0; i < appointments.size(); i++) {
                Appointment a = appointments.get(i);
                sb.append("    {\"id\":").append(a.getId())
                  .append(",\"clientName\":").append(jsonStr(a.getClientName()))
                  .append(",\"barberName\":").append(jsonStr(a.getBarberName()))
                  .append(",\"serviceName\":").append(jsonStr(a.getServiceName()))
                  .append(",\"dateTime\":").append(jsonStr(a.getDateTime()))
                  .append(",\"status\":").append(jsonStr(a.getStatus()))
                  .append(",\"price\":").append(a.getPrice())
                  .append("}");
                if (i < appointments.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ]\n");

            sb.append("}\n");

            Files.writeString(Path.of(DB_FILE), sb.toString(), StandardCharsets.UTF_8);
            status("✅ БД сохранена → " + DB_FILE + "  (" + countRecords() + " записей)");
        } catch (IOException ex) {
            status("❌ Ошибка сохранения: " + ex.getMessage());
        }
    }

    /** Загрузить данные из JSON-файла */
    private boolean loadFromFile() {
        Path p = Path.of(DB_FILE);
        if (!Files.exists(p)) return false;
        try {
            String json = Files.readString(p, StandardCharsets.UTF_8);

            // Сброс
            clients.clear(); barbers.clear(); services.clear(); appointments.clear();

            // Счётчики
            clientIdSeq.set(     jsonIntVal(json, "\"client\""));
            barberIdSeq.set(     jsonIntVal(json, "\"barber\""));
            serviceIdSeq.set(    jsonIntVal(json, "\"service\""));
            appointmentIdSeq.set(jsonIntVal(json, "\"appointment\""));

            // Парсим каждый массив
            String clientArr = jsonArray(json, "clients");
            for (String obj : splitObjects(clientArr)) {
                clients.add(new Client(
                    jsonInt(obj,"id"), jsonVal(obj,"fullName"), jsonVal(obj,"phone"),
                    jsonVal(obj,"email"), jsonVal(obj,"birthDate")));
            }

            String barberArr = jsonArray(json, "barbers");
            for (String obj : splitObjects(barberArr)) {
                barbers.add(new Barber(
                    jsonInt(obj,"id"), jsonVal(obj,"fullName"), jsonVal(obj,"specialization"),
                    jsonVal(obj,"phone"), jsonDouble(obj,"rating")));
            }

            String serviceArr = jsonArray(json, "services");
            for (String obj : splitObjects(serviceArr)) {
                services.add(new Service(
                    jsonInt(obj,"id"), jsonVal(obj,"name"), jsonDouble(obj,"price"),
                    jsonInt(obj,"durationMin"), jsonVal(obj,"category")));
            }

            String apptArr = jsonArray(json, "appointments");
            for (String obj : splitObjects(apptArr)) {
                appointments.add(new Appointment(
                    jsonInt(obj,"id"), jsonVal(obj,"clientName"), jsonVal(obj,"barberName"),
                    jsonVal(obj,"serviceName"), jsonVal(obj,"dateTime"),
                    jsonVal(obj,"status"), jsonDouble(obj,"price")));
            }

            return true;
        } catch (Exception ex) {
            System.err.println("Ошибка загрузки БД: " + ex.getMessage());
            return false;
        }
    }

    // ── Минимальный JSON-парсер (без внешних зависимостей) ────

    private String jsonStr(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\\","\\\\").replace("\"","\\\"")
                        .replace("\n","\\n").replace("\r","") + "\"";
    }
    private String jsonArray(String json, String key) {
        String marker = "\"" + key + "\"";
        int start = json.indexOf(marker);
        if (start < 0) return "";
        start = json.indexOf('[', start);
        if (start < 0) return "";
        int depth = 0, i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') { depth--; if (depth == 0) return json.substring(start + 1, i); }
            i++;
        }
        return "";
    }
    private List<String> splitObjects(String arr) {
        List<String> result = new ArrayList<>();
        int depth = 0, start = -1;
        for (int i = 0; i < arr.length(); i++) {
            char c = arr.charAt(i);
            if (c == '{') { if (depth == 0) start = i; depth++; }
            else if (c == '}') { depth--; if (depth == 0 && start >= 0) result.add(arr.substring(start, i+1)); }
        }
        return result;
    }
    private String jsonVal(String obj, String key) {
        String k = "\"" + key + "\":\"";
        int i = obj.indexOf(k);
        if (i < 0) return "";
        i += k.length();
        StringBuilder sb = new StringBuilder();
        while (i < obj.length()) {
            char c = obj.charAt(i);
            if (c == '\\' && i + 1 < obj.length()) { sb.append(obj.charAt(i+1)); i += 2; continue; }
            if (c == '"') break;
            sb.append(c); i++;
        }
        return sb.toString();
    }
    private int jsonInt(String obj, String key) {
        try { return Integer.parseInt(jsonNumRaw(obj, key)); } catch (Exception e) { return 0; }
    }
    private double jsonDouble(String obj, String key) {
        try { return Double.parseDouble(jsonNumRaw(obj, key)); } catch (Exception e) { return 0; }
    }
    private int jsonIntVal(String json, String key) {
        try { return Integer.parseInt(jsonNumRaw(json, key)); } catch (Exception e) { return 1; }
    }
    private String jsonNumRaw(String obj, String key) {
        String k = "\"" + key + "\":";
        int i = obj.indexOf(k);
        if (i < 0) return "0";
        i += k.length();
        while (i < obj.length() && obj.charAt(i) == ' ') i++;
        StringBuilder sb = new StringBuilder();
        while (i < obj.length() && "-0123456789.eE".indexOf(obj.charAt(i)) >= 0) sb.append(obj.charAt(i++));
        return sb.length() > 0 ? sb.toString() : "0";
    }

    private int countRecords() { return clients.size() + barbers.size() + services.size() + appointments.size(); }

    // ══════════════════════════════════════════════════════════

    /** Загружаем начальные данные — только если файла нет */
    private void loadInitialData() {
        boolean loaded = loadFromFile();
        if (loaded) {
            System.out.println("Загружена БД из файла: " + DB_FILE);
            return;
        }
        // Демо-данные при первом запуске
        clients.addAll(
            new Client(clientIdSeq.getAndIncrement(), "Иванов Алексей Петрович",   "+7-917-001-01-01", "ivanov@mail.ru",   "15.03.1995"),
            new Client(clientIdSeq.getAndIncrement(), "Смирнов Олег Игоревич",     "+7-917-002-02-02", "smirnov@mail.ru",  "22.07.1990"),
            new Client(clientIdSeq.getAndIncrement(), "Козлов Виктор Андреевич",   "+7-917-003-03-03", "kozlov@mail.ru",   "05.11.2000"),
            new Client(clientIdSeq.getAndIncrement(), "Волков Николай Сергеевич",  "+7-917-004-04-04", "",                 "30.01.1988"),
            new Client(clientIdSeq.getAndIncrement(), "Попов Артём Дмитриевич",    "+7-917-005-05-05", "popov@gmail.com",  "14.06.1997")
        );
        barbers.addAll(
            new Barber(barberIdSeq.getAndIncrement(), "Алексей Морозов",  "Стрижки, борода, фейд",    "+7-917-100-10-01", 4.9),
            new Barber(barberIdSeq.getAndIncrement(), "Дмитрий Захаров",  "Фейд, андеркат, тейп",     "+7-917-200-20-02", 4.7),
            new Barber(barberIdSeq.getAndIncrement(), "Сергей Новиков",   "Классика, горячее бритьё",  "+7-917-300-30-03", 4.5)
        );
        services.addAll(
            new Service(serviceIdSeq.getAndIncrement(), "Классическая стрижка",   700,  45, "Стрижка"),
            new Service(serviceIdSeq.getAndIncrement(), "Фейд",                   900,  60, "Стрижка"),
            new Service(serviceIdSeq.getAndIncrement(), "Андеркат",               850,  55, "Стрижка"),
            new Service(serviceIdSeq.getAndIncrement(), "Оформление бороды",      500,  30, "Борода"),
            new Service(serviceIdSeq.getAndIncrement(), "Горячее бритьё",         600,  40, "Борода"),
            new Service(serviceIdSeq.getAndIncrement(), "Стрижка + борода",      1200,  80, "Комплекс"),
            new Service(serviceIdSeq.getAndIncrement(), "Полный груминг",         1800, 120, "Комплекс"),
            new Service(serviceIdSeq.getAndIncrement(), "Маска для волос",         400,  20, "Уход"),
            new Service(serviceIdSeq.getAndIncrement(), "Масло для бороды",        350,  15, "Уход")
        );
        appointments.addAll(
            new Appointment(appointmentIdSeq.getAndIncrement(), "Иванов Алексей Петрович", "Алексей Морозов",  "Фейд",                "20.06.2026 10:00", "ожидает",  900),
            new Appointment(appointmentIdSeq.getAndIncrement(), "Смирнов Олег Игоревич",   "Дмитрий Захаров", "Стрижка + борода",    "20.06.2026 11:30", "ожидает",  1200),
            new Appointment(appointmentIdSeq.getAndIncrement(), "Козлов Виктор Андреевич", "Сергей Новиков",  "Горячее бритьё",      "19.06.2026 14:00", "завершена", 600),
            new Appointment(appointmentIdSeq.getAndIncrement(), "Волков Николай Сергеевич","Алексей Морозов", "Классическая стрижка","18.06.2026 16:00", "завершена", 700),
            new Appointment(appointmentIdSeq.getAndIncrement(), "Попов Артём Дмитриевич",  "Дмитрий Захаров", "Оформление бороды",   "21.06.2026 09:00", "ожидает",  500)
        );
        // Сохраняем демо-данные сразу
        saveToFile();
    }

    // ═══════════════════════════ UI ═══════════════════════════
    private Stage      primaryStage;
    private BorderPane root;
    private Label      statusBar;
    private VBox       navMenu;
    private Button     activeNavBtn;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        loadInitialData();

        root = new BorderPane();
        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(buildCSS());

        root.setTop(buildTopBar());
        root.setLeft(buildNavMenu());
        root.setBottom(buildStatusBar());

        stage.setTitle("Caliber — Барбер-шоп");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();

        showDashboard();
    }

    // ═══════════════════════════ ТОП-БАР ══════════════════════
    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));

        Label icon  = new Label("✂");   icon.getStyleClass().add("logo-icon");
        Label title = new Label("CALIBER"); title.getStyleClass().add("logo-title");
        Label sub   = new Label("Барбер-шоп"); sub.getStyleClass().add("logo-sub");
        VBox logoTxt = new VBox(0, title, sub); logoTxt.setAlignment(Pos.CENTER_LEFT);
        HBox brand = new HBox(10, icon, logoTxt); brand.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        // Кнопки БД в топ-баре
        Button saveBtn = new Button("💾 Сохранить БД");
        saveBtn.getStyleClass().add("db-save-btn");
        saveBtn.setOnAction(e -> saveToFile());

        Button loadBtn = new Button("📂 Загрузить БД");
        loadBtn.getStyleClass().add("db-load-btn");
        loadBtn.setOnAction(e -> {
            if (confirm("Загрузить данные из файла?\nТекущие несохранённые изменения будут потеряны.")) {
                if (loadFromFile()) {
                    status("✅ БД загружена из файла " + DB_FILE);
                    showDashboard();
                } else {
                    alert("Файл " + DB_FILE + " не найден.");
                }
            }
        });

        Label dbFile = new Label("📄 " + DB_FILE);
        dbFile.getStyleClass().add("top-date");

        Label dateLabel = new Label(
            LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("ru")))
        );
        dateLabel.getStyleClass().add("top-date");

        bar.getChildren().addAll(brand, spacer, dbFile, saveBtn, loadBtn, dateLabel);
        return bar;
    }

    // ═══════════════════════════ НАВ-МЕНЮ ═════════════════════
    private VBox buildNavMenu() {
        navMenu = new VBox(4);
        navMenu.getStyleClass().add("nav-menu");
        navMenu.setPadding(new Insets(14, 8, 14, 8));
        navMenu.setPrefWidth(195);

        navMenu.getChildren().addAll(
            navBtn("🏠", "Главная",      () -> showDashboard()),
            navBtn("👤", "Клиенты",     () -> showClients()),
            navBtn("💈", "Мастера",     () -> showBarbers()),
            navBtn("✂",  "Услуги",      () -> showServices()),
            navBtn("📅", "Расписание",  () -> showSchedule()),
            navBtn("🗄",  "База данных", () -> showDatabase())
        );
        return navMenu;
    }

    private Button navBtn(String icon, String label, Runnable action) {
        Button btn = new Button(icon + "   " + label);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            if (activeNavBtn != null) activeNavBtn.getStyleClass().remove("nav-btn-active");
            btn.getStyleClass().add("nav-btn-active");
            activeNavBtn = btn;
            action.run();
        });
        return btn;
    }

    // ═══════════════════════════ СТАТУС-БАР ═══════════════════
    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("status-bar");
        bar.setPadding(new Insets(5, 16, 5, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        statusBar = new Label("Файл БД: " + DB_FILE);
        statusBar.getStyleClass().add("status-label");
        bar.getChildren().add(statusBar);
        return bar;
    }

    private void status(String msg) { if (statusBar != null) statusBar.setText(msg); }
    private void setContent(Node node) { root.setCenter(node); }

    // ═══════════════════════════ ДАШБОРД ══════════════════════
    private void showDashboard() {
        VBox page = page();
        Label header = new Label("Главная панель");
        header.getStyleClass().add("page-title");

        long waiting  = appointments.stream().filter(a -> "ожидает".equals(a.getStatus())).count();
        long done     = appointments.stream().filter(a -> "завершена".equals(a.getStatus())).count();
        double revenue = appointments.stream()
                .filter(a -> "завершена".equals(a.getStatus()))
                .mapToDouble(Appointment::getPrice).sum();

        HBox cards = new HBox(14);
        cards.getChildren().addAll(
            statCard("👤 Клиентов",    String.valueOf(clients.size()),     "#4f8ef7"),
            statCard("💈 Мастеров",    String.valueOf(barbers.size()),     "#a78bfa"),
            statCard("✂  Услуг",       String.valueOf(services.size()),    "#34d399"),
            statCard("⏳ Ожидает",     String.valueOf(waiting),            "#f59e0b"),
            statCard("✓ Завершено",    String.valueOf(done),               "#34d399"),
            statCard("💰 Выручка, ₽", String.format("%,.0f", revenue),    "#4f8ef7")
        );

        Label upcoming = new Label("Ближайшие записи (статус: ожидает)");
        upcoming.getStyleClass().add("section-title");

        TableView<Appointment> tbl = appointmentTable();
        FilteredList<Appointment> fl = new FilteredList<>(appointments, a -> "ожидает".equals(a.getStatus()));
        tbl.setItems(fl);
        tbl.setPrefHeight(260);

        page.getChildren().addAll(header, cards, upcoming, tbl);
        setContent(scroll(page));
        status("Главная  •  клиентов: " + clients.size() + "  •  записей: " + appointments.size() + "  •  файл: " + DB_FILE);
    }

    private VBox statCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(16, 20, 16, 20));
        card.setMinWidth(140);
        card.setStyle("-fx-border-color:" + color + ";-fx-border-width:0 0 0 4;");
        Label val = new Label(value); val.getStyleClass().add("stat-value");
        val.setStyle("-fx-text-fill:" + color + ";");
        Label lbl = new Label(label); lbl.getStyleClass().add("stat-label");
        card.getChildren().addAll(val, lbl);
        return card;
    }

    // ═══════════════════════════ КЛИЕНТЫ ══════════════════════
    private void showClients() {
        VBox page = page();
        Label header = new Label("Клиенты"); header.getStyleClass().add("page-title");

        TextField search = searchField("🔍  Поиск по имени или телефону...");
        FilteredList<Client> fl = new FilteredList<>(clients, c -> true);
        search.textProperty().addListener((o, old, q) ->
            fl.setPredicate(c -> q.isBlank()
                || c.getFullName().toLowerCase().contains(q.toLowerCase())
                || c.getPhone().contains(q))
        );

        TableView<Client> tbl = new TableView<>(fl);
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tbl.getColumns().addAll(
            col("ID",         "id",        55),
            col("ФИО",        "fullName",  280),
            col("Телефон",    "phone",     170),
            col("Email",      "email",     200),
            col("Дата рожд.", "birthDate", 110)
        );

        Button addBtn  = accentBtn("+ Добавить");
        Button editBtn = secBtn("✏  Изменить");
        Button delBtn  = dangerBtn("🗑  Удалить");

        addBtn.setOnAction(e -> { clientDialog(null, tbl); autoSave(); });
        editBtn.setOnAction(e -> {
            Client sel = tbl.getSelectionModel().getSelectedItem();
            if (sel != null) { clientDialog(sel, tbl); autoSave(); }
            else alert("Выберите клиента для редактирования.");
        });
        delBtn.setOnAction(e -> {
            Client sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите клиента."); return; }
            if (confirm("Удалить клиента «" + sel.getFullName() + "»?")) {
                clients.remove(sel);
                status("Удалён клиент: " + sel.getFullName());
                autoSave();
            }
        });

        HBox toolbar = new HBox(10, addBtn, editBtn, delBtn);
        page.getChildren().addAll(header, search, toolbar, tbl);
        setContent(scroll(page));
        status("Клиенты  •  " + clients.size() + " записей");
    }

    private void clientDialog(Client existing, TableView<Client> tbl) {
        Dialog<Client> dlg = dialog(existing == null ? "Новый клиент" : "Редактирование клиента");

        TextField nameF  = field("Иванов Иван Иванович");
        TextField phoneF = field("+7-9XX-XXX-XX-XX");
        TextField emailF = field("email@example.com");
        TextField birthF = field("ДД.ММ.ГГГГ");

        if (existing != null) {
            nameF.setText(existing.getFullName()); phoneF.setText(existing.getPhone());
            emailF.setText(existing.getEmail()); birthF.setText(existing.getBirthDate());
        }

        GridPane g = formGrid();
        g.addRow(0, lbl("ФИО *"),          nameF);
        g.addRow(1, lbl("Телефон *"),       phoneF);
        g.addRow(2, lbl("Email"),           emailF);
        g.addRow(3, lbl("Дата рождения"),   birthF);
        dlg.getDialogPane().setContent(g);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt != saveBtn) return null;
            if (nameF.getText().isBlank() || phoneF.getText().isBlank()) {
                alert("Заполните ФИО и телефон."); return null;
            }
            int id = existing == null ? clientIdSeq.getAndIncrement() : existing.getId();
            return new Client(id, nameF.getText().trim(), phoneF.getText().trim(),
                emailF.getText().trim(), birthF.getText().trim());
        });

        dlg.showAndWait().ifPresent(c -> {
            if (existing != null) clients.set(clients.indexOf(existing), c);
            else clients.add(c);
            tbl.refresh();
            status((existing == null ? "Добавлен" : "Обновлён") + " клиент: " + c.getFullName());
        });
    }

    // ═══════════════════════════ МАСТЕРА ══════════════════════
    private void showBarbers() {
        VBox page = page();
        Label header = new Label("Мастера"); header.getStyleClass().add("page-title");

        FlowPane flow = new FlowPane(16, 16);
        flow.setPrefWrapLength(980);
        rebuildBarberCards(flow);

        Button addBtn = accentBtn("+ Добавить мастера");
        addBtn.setOnAction(e -> { barberDialog(null, flow); autoSave(); });

        page.getChildren().addAll(header, addBtn, flow);
        setContent(scroll(page));
        status("Мастера  •  " + barbers.size() + " барберов");
    }

    private void rebuildBarberCards(FlowPane flow) {
        flow.getChildren().clear();
        for (Barber b : barbers) {
            long cnt = appointments.stream().filter(a -> a.getBarberName().equals(b.getFullName())).count();
            VBox card = new VBox(8);
            card.getStyleClass().add("barber-card");
            card.setPadding(new Insets(18, 22, 18, 22));
            card.setMinWidth(210); card.setPrefWidth(230);

            Circle circle = new Circle(34);
            circle.setFill(Color.web("#4f8ef7", 0.15));
            circle.setStroke(Color.web("#4f8ef7")); circle.setStrokeWidth(2);
            Label ini = new Label(initials(b.getFullName())); ini.getStyleClass().add("avatar-initials");
            StackPane avatar = new StackPane(circle, ini);

            Label name  = new Label(b.getFullName());       name.getStyleClass().add("barber-name");
            Label spec  = new Label(b.getSpecialization());  spec.getStyleClass().add("barber-spec");
            Label stars = new Label(b.getRatingStars());     stars.getStyleClass().add("barber-stars");
            Label phone = new Label("📞 " + b.getPhone());   phone.getStyleClass().add("barber-phone");
            Label stat  = new Label("Записей: " + cnt);      stat.getStyleClass().add("barber-stat");

            Button editBtn = new Button("✏"); editBtn.getStyleClass().add("card-btn");
            Button delBtn  = new Button("🗑"); delBtn.getStyleClass().add("card-btn-danger");
            editBtn.setOnAction(e -> { barberDialog(b, flow); autoSave(); });
            delBtn.setOnAction(e -> {
                if (confirm("Удалить мастера «" + b.getFullName() + "»?")) {
                    barbers.remove(b); rebuildBarberCards(flow);
                    status("Удалён мастер: " + b.getFullName()); autoSave();
                }
            });
            HBox btns = new HBox(6, editBtn, delBtn); btns.setAlignment(Pos.CENTER_RIGHT);
            card.getChildren().addAll(avatar, name, spec, stars, phone, stat, btns);
            flow.getChildren().add(card);
        }
    }

    private void barberDialog(Barber existing, FlowPane flow) {
        Dialog<Barber> dlg = dialog(existing == null ? "Новый мастер" : "Редактирование мастера");
        TextField nameF  = field("Иван Иванов");
        TextField specF  = field("Стрижки, борода");
        TextField phoneF = field("+7-9XX-XXX-XX-XX");
        TextField ratingF = field("4.5");

        if (existing != null) {
            nameF.setText(existing.getFullName()); specF.setText(existing.getSpecialization());
            phoneF.setText(existing.getPhone()); ratingF.setText(String.valueOf(existing.getRating()));
        }

        GridPane g = formGrid();
        g.addRow(0, lbl("ФИО *"),          nameF);
        g.addRow(1, lbl("Специализация"),   specF);
        g.addRow(2, lbl("Телефон"),         phoneF);
        g.addRow(3, lbl("Рейтинг (0–5)"),  ratingF);
        dlg.getDialogPane().setContent(g);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt != saveBtn) return null;
            if (nameF.getText().isBlank()) { alert("Введите ФИО мастера."); return null; }
            double r = 0;
            try { r = Double.parseDouble(ratingF.getText().trim()); } catch (Exception ignored) {}
            r = Math.max(0, Math.min(5, r));
            int id = existing == null ? barberIdSeq.getAndIncrement() : existing.getId();
            return new Barber(id, nameF.getText().trim(), specF.getText().trim(), phoneF.getText().trim(), r);
        });

        dlg.showAndWait().ifPresent(b -> {
            if (existing != null) barbers.set(barbers.indexOf(existing), b);
            else barbers.add(b);
            rebuildBarberCards(flow);
            status((existing == null ? "Добавлен" : "Обновлён") + " мастер: " + b.getFullName());
        });
    }

    // ═══════════════════════════ УСЛУГИ ═══════════════════════
    private void showServices() {
        VBox page = page();
        Label header = new Label("Услуги"); header.getStyleClass().add("page-title");

        ComboBox<String> catFilter = combo();
        catFilter.getItems().add("Все категории");
        services.stream().map(Service::getCategory).distinct().sorted().forEach(catFilter.getItems()::add);
        catFilter.setValue("Все категории");

        FilteredList<Service> fl = new FilteredList<>(services, s -> true);
        catFilter.valueProperty().addListener((o, old, cat) ->
            fl.setPredicate(s -> "Все категории".equals(cat) || cat.equals(s.getCategory()))
        );

        TableView<Service> tbl = new TableView<>(fl);
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tbl.getColumns().addAll(
            col("ID", "id", 55), col("Услуга", "name", 260),
            col("Категория", "category", 130), col("Длит., мин", "durationMin", 110)
        );
        TableColumn<Service, Double> priceCol = new TableColumn<>("Цена, ₽");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(110);
        priceCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f ₽", v));
            }
        });
        tbl.getColumns().add(priceCol);

        Button addBtn  = accentBtn("+ Добавить услугу");
        Button editBtn = secBtn("✏  Изменить");
        Button delBtn  = dangerBtn("🗑  Удалить");

        addBtn.setOnAction(e -> { serviceDialog(null, tbl); autoSave(); });
        editBtn.setOnAction(e -> {
            Service sel = tbl.getSelectionModel().getSelectedItem();
            if (sel != null) { serviceDialog(sel, tbl); autoSave(); }
            else alert("Выберите услугу для редактирования.");
        });
        delBtn.setOnAction(e -> {
            Service sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите услугу."); return; }
            if (confirm("Удалить услугу «" + sel.getName() + "»?")) {
                services.remove(sel); status("Удалена услуга: " + sel.getName()); autoSave();
            }
        });

        HBox filterRow = new HBox(10, lbl("Категория:"), catFilter); filterRow.setAlignment(Pos.CENTER_LEFT);
        HBox toolbar = new HBox(10, addBtn, editBtn, delBtn);
        page.getChildren().addAll(header, filterRow, toolbar, tbl);
        setContent(scroll(page));
        status("Услуги  •  " + services.size() + " позиций");
    }

    private void serviceDialog(Service existing, TableView<Service> tbl) {
        Dialog<Service> dlg = dialog(existing == null ? "Новая услуга" : "Редактирование услуги");
        TextField nameF  = field("Название услуги");
        TextField priceF = field("0");
        TextField durF   = field("30");
        ComboBox<String> catBox = combo();
        catBox.getItems().addAll("Стрижка", "Борода", "Комплекс", "Уход");
        catBox.setValue("Стрижка");

        if (existing != null) {
            nameF.setText(existing.getName()); priceF.setText(String.valueOf((int)existing.getPrice()));
            durF.setText(String.valueOf(existing.getDurationMin())); catBox.setValue(existing.getCategory());
        }

        GridPane g = formGrid();
        g.addRow(0, lbl("Название *"),    nameF);
        g.addRow(1, lbl("Категория"),     catBox);
        g.addRow(2, lbl("Цена, ₽ *"),    priceF);
        g.addRow(3, lbl("Длит., мин *"), durF);
        dlg.getDialogPane().setContent(g);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt != saveBtn) return null;
            if (nameF.getText().isBlank()) { alert("Введите название услуги."); return null; }
            try {
                int id = existing == null ? serviceIdSeq.getAndIncrement() : existing.getId();
                return new Service(id, nameF.getText().trim(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(durF.getText().trim()), catBox.getValue());
            } catch (NumberFormatException ex) { alert("Цена и длительность должны быть числами."); return null; }
        });

        dlg.showAndWait().ifPresent(s -> {
            if (existing != null) services.set(services.indexOf(existing), s);
            else services.add(s);
            tbl.refresh();
            status((existing == null ? "Добавлена" : "Обновлена") + " услуга: " + s.getName());
        });
    }

    // ═══════════════════════════ РАСПИСАНИЕ ═══════════════════
    private void showSchedule() {
        VBox page = page();
        Label header = new Label("Расписание"); header.getStyleClass().add("page-title");

        ComboBox<String> barberFilter = combo();
        barberFilter.getItems().add("Все мастера");
        barbers.forEach(b -> barberFilter.getItems().add(b.getFullName()));
        barberFilter.setValue("Все мастера");

        ComboBox<String> statusFilter = combo();
        statusFilter.getItems().addAll("Все статусы", "ожидает", "завершена", "отменена");
        statusFilter.setValue("Все статусы");

        FilteredList<Appointment> fl = new FilteredList<>(appointments, a -> true);
        Runnable applyFilter = () -> fl.setPredicate(a -> {
            String bf = barberFilter.getValue(), sf = statusFilter.getValue();
            return ("Все мастера".equals(bf) || bf.equals(a.getBarberName()))
                && ("Все статусы".equals(sf) || sf.equals(a.getStatus()));
        });
        barberFilter.valueProperty().addListener((o, old, v) -> applyFilter.run());
        statusFilter.valueProperty().addListener((o, old, v) -> applyFilter.run());

        TableView<Appointment> tbl = appointmentTable();
        TableColumn<Appointment, Double> priceCol = new TableColumn<>("Цена, ₽");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);
        priceCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f ₽", v));
            }
        });
        tbl.getColumns().add(priceCol);
        tbl.setItems(fl);
        VBox.setVgrow(tbl, Priority.ALWAYS);

        Button addBtn    = accentBtn("+ Новая запись");
        Button doneBtn   = secBtn("✓ Завершить");
        Button cancelBtn = dangerBtn("✗ Отменить");
        Button deleteBtn = dangerBtn("🗑 Удалить");

        addBtn.setOnAction(e -> { appointmentDialog(tbl); autoSave(); });

        doneBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (!"ожидает".equals(sel.getStatus())) { alert("Завершить можно только запись «ожидает»."); return; }
            sel.statusProperty().set("завершена"); tbl.refresh();
            status("Запись #" + sel.getId() + " завершена."); autoSave();
        });

        cancelBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (!"ожидает".equals(sel.getStatus())) { alert("Отменить можно только запись «ожидает»."); return; }
            if (confirm("Отменить запись?")) {
                sel.statusProperty().set("отменена"); tbl.refresh();
                status("Запись #" + sel.getId() + " отменена."); autoSave();
            }
        });

        deleteBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (confirm("Удалить запись #" + sel.getId() + "?")) {
                appointments.remove(sel); status("Запись #" + sel.getId() + " удалена."); autoSave();
            }
        });

        HBox filterRow = new HBox(12, lbl("Мастер:"), barberFilter, lbl("Статус:"), statusFilter);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        HBox toolbar = new HBox(10, addBtn, doneBtn, cancelBtn, deleteBtn);
        page.getChildren().addAll(header, filterRow, toolbar, tbl);
        setContent(scroll(page));
        status("Расписание  •  " + appointments.size() + " записей");
    }

    private void appointmentDialog(TableView<Appointment> tbl) {
        Dialog<Appointment> dlg = dialog("Новая запись на приём");

        ComboBox<Client>  clientBox  = new ComboBox<>(clients);
        ComboBox<Barber>  barberBox  = new ComboBox<>(barbers);
        ComboBox<Service> serviceBox = new ComboBox<>(services);
        DatePicker dp = new DatePicker(LocalDate.now().plusDays(1));
        dp.getStyleClass().add("caliper-combo");

        ComboBox<String> timeBox = combo();
        for (int h = 9; h <= 19; h++)
            for (int m : new int[]{0, 30})
                timeBox.getItems().add(String.format("%02d:%02d", h, m));
        timeBox.setValue("10:00");

        for (ComboBox<?> cb : new ComboBox[]{clientBox, barberBox, serviceBox})
            cb.getStyleClass().add("caliper-combo");

        GridPane g = formGrid();
        g.addRow(0, lbl("Клиент *"),  clientBox);
        g.addRow(1, lbl("Мастер *"),  barberBox);
        g.addRow(2, lbl("Услуга *"),  serviceBox);
        g.addRow(3, lbl("Дата *"),    dp);
        g.addRow(4, lbl("Время *"),   timeBox);
        dlg.getDialogPane().setContent(g);

        ButtonType saveBtn = new ButtonType("Записать", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt != saveBtn) return null;
            if (clientBox.getValue() == null || barberBox.getValue() == null
                    || serviceBox.getValue() == null || dp.getValue() == null) {
                alert("Заполните все поля."); return null;
            }
            Client c = clientBox.getValue(); Barber b = barberBox.getValue(); Service s = serviceBox.getValue();
            String dt = dp.getValue().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " " + timeBox.getValue();
            return new Appointment(appointmentIdSeq.getAndIncrement(),
                c.getFullName(), b.getFullName(), s.getName(), dt, "ожидает", s.getPrice());
        });

        dlg.showAndWait().ifPresent(a -> {
            appointments.add(0, a); tbl.refresh();
            status("Новая запись: " + a.getClientName() + " → " + a.getBarberName() + " | " + a.getServiceName());
        });
    }

    // ═══════════════════════════ 🗄 БАЗА ДАННЫХ ════════════════
    /**
     * Раздел "База данных" — все 4 таблицы на вкладках, редактирование прямо в ячейках,
     * кнопки сохранить/загрузить/экспорт + информация о файле.
     */
    private void showDatabase() {
        VBox page = page();
        Label header = new Label("База данных"); header.getStyleClass().add("page-title");

        // Информация о файле
        Path dbPath = Path.of(DB_FILE).toAbsolutePath();
        String fileInfo = Files.exists(dbPath)
            ? "📄 Файл: " + dbPath + "  (" + fileSize(dbPath) + ")"
            : "⚠️ Файл не создан. Нажмите «Сохранить».";
        Label fileLabel = new Label(fileInfo);
        fileLabel.getStyleClass().add("db-file-label");
        fileLabel.setWrapText(true);

        // Кнопки управления БД
        Button saveBtn    = accentBtn("💾 Сохранить БД");
        Button loadBtn    = secBtn("📂 Загрузить из файла");
        Button exportBtn  = secBtn("📋 Экспорт в TXT");
        Button clearBtn   = dangerBtn("🗑 Очистить всё");

        saveBtn.setOnAction(e -> {
            saveToFile();
            // Обновить label
            String info = Files.exists(dbPath)
                ? "📄 Файл: " + dbPath + "  (" + fileSize(dbPath) + ")"
                : "⚠️ Ошибка сохранения";
            fileLabel.setText(info);
        });

        loadBtn.setOnAction(e -> {
            if (confirm("Загрузить данные из файла?\nТекущие изменения будут потеряны.")) {
                if (loadFromFile()) {
                    status("✅ БД загружена из файла");
                    showDatabase(); // перерисовать
                } else alert("Файл не найден: " + DB_FILE);
            }
        });

        exportBtn.setOnAction(e -> exportToTxt());

        clearBtn.setOnAction(e -> {
            if (confirm("ОЧИСТИТЬ ВСЮ БАЗУ ДАННЫХ?\nВсе клиенты, мастера, услуги и записи будут удалены!")) {
                clients.clear(); barbers.clear(); services.clear(); appointments.clear();
                status("⚠️ База данных очищена"); autoSave(); showDatabase();
            }
        });

        HBox dbToolbar = new HBox(10, saveBtn, loadBtn, exportBtn, clearBtn);

        // Статистика
        HBox statsBox = new HBox(20);
        statsBox.getStyleClass().add("db-stats-row");
        statsBox.setPadding(new Insets(10, 0, 10, 0));
        statsBox.getChildren().addAll(
            dbStat("Клиентов",  clients.size(),      "#4f8ef7"),
            dbStat("Мастеров",  barbers.size(),      "#a78bfa"),
            dbStat("Услуг",     services.size(),     "#34d399"),
            dbStat("Записей",   appointments.size(), "#f59e0b"),
            dbStat("Всего строк", countRecords(),    "#e2e8f0")
        );

        // Вкладки с таблицами
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getStyleClass().add("db-tabs");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        tabs.getTabs().addAll(
            buildClientTab(),
            buildBarberTab(),
            buildServiceTab(),
            buildAppointmentTab()
        );

        page.getChildren().addAll(header, fileLabel, dbToolbar, statsBox, tabs);
        setContent(scroll(page));
        status("База данных  •  файл: " + DB_FILE + "  •  " + countRecords() + " строк");
    }

    private Label dbStat(String label, int count, String color) {
        Label l = new Label(count + " " + label);
        l.setStyle("-fx-text-fill:" + color + "; -fx-font-size:13px; -fx-font-weight:bold;"
                 + " -fx-background-color:#1a1d2e; -fx-padding:6 12; -fx-background-radius:6;");
        return l;
    }

    private String fileSize(Path p) {
        try { return Files.size(p) + " байт"; } catch (Exception e) { return "?"; }
    }

    // ── Вкладка: Клиенты ──────────────────────────────────────
    private Tab buildClientTab() {
        Tab tab = new Tab("👤 Клиенты (" + clients.size() + ")");

        TableView<Client> tbl = new TableView<>(clients);
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tbl.getColumns().addAll(
            col("ID", "id", 55),
            col("ФИО", "fullName", 260),
            col("Телефон", "phone", 160),
            col("Email", "email", 190),
            col("Дата рожд.", "birthDate", 110)
        );

        Button addBtn  = accentBtn("+ Добавить");
        Button editBtn = secBtn("✏ Изменить");
        Button delBtn  = dangerBtn("🗑 Удалить");

        addBtn.setOnAction(e -> { clientDialog(null, tbl); autoSave(); tab.setText("👤 Клиенты (" + clients.size() + ")"); });
        editBtn.setOnAction(e -> {
            Client sel = tbl.getSelectionModel().getSelectedItem();
            if (sel != null) { clientDialog(sel, tbl); autoSave(); }
            else alert("Выберите строку.");
        });
        delBtn.setOnAction(e -> {
            Client sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите строку."); return; }
            if (confirm("Удалить клиента?")) { clients.remove(sel); autoSave(); tab.setText("👤 Клиенты (" + clients.size() + ")"); }
        });

        HBox toolbar = new HBox(8, addBtn, editBtn, delBtn);
        VBox box = new VBox(10, toolbar, tbl);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tab.setContent(box);
        return tab;
    }

    // ── Вкладка: Мастера ──────────────────────────────────────
    private Tab buildBarberTab() {
        Tab tab = new Tab("💈 Мастера (" + barbers.size() + ")");

        TableView<Barber> tbl = new TableView<>(barbers);
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tbl.getColumns().addAll(
            col("ID", "id", 50),
            col("ФИО", "fullName", 200),
            col("Специализация", "specialization", 200),
            col("Телефон", "phone", 160)
        );
        TableColumn<Barber, Double> ratingCol = new TableColumn<>("Рейтинг");
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        ratingCol.setPrefWidth(90);
        ratingCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                int r = (int) Math.round(v); r = Math.max(0, Math.min(5, r));
                setText("★".repeat(r) + "☆".repeat(5-r) + " " + v);
                setStyle("-fx-text-fill:#f59e0b;");
            }
        });
        tbl.getColumns().add(ratingCol);

        // Фиктивный FlowPane для barberDialog
        FlowPane dummyFlow = new FlowPane();

        Button addBtn  = accentBtn("+ Добавить");
        Button editBtn = secBtn("✏ Изменить");
        Button delBtn  = dangerBtn("🗑 Удалить");

        addBtn.setOnAction(e -> { barberDialog(null, dummyFlow); tbl.refresh(); autoSave(); tab.setText("💈 Мастера (" + barbers.size() + ")"); });
        editBtn.setOnAction(e -> {
            Barber sel = tbl.getSelectionModel().getSelectedItem();
            if (sel != null) { barberDialog(sel, dummyFlow); tbl.refresh(); autoSave(); }
            else alert("Выберите строку.");
        });
        delBtn.setOnAction(e -> {
            Barber sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите строку."); return; }
            if (confirm("Удалить мастера?")) { barbers.remove(sel); autoSave(); tab.setText("💈 Мастера (" + barbers.size() + ")"); }
        });

        HBox toolbar = new HBox(8, addBtn, editBtn, delBtn);
        VBox box = new VBox(10, toolbar, tbl);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tab.setContent(box);
        return tab;
    }

    // ── Вкладка: Услуги ───────────────────────────────────────
    private Tab buildServiceTab() {
        Tab tab = new Tab("✂ Услуги (" + services.size() + ")");

        TableView<Service> tbl = new TableView<>(services);
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tbl.getColumns().addAll(
            col("ID", "id", 50),
            col("Услуга", "name", 230),
            col("Категория", "category", 120),
            col("Длит., мин", "durationMin", 110)
        );
        TableColumn<Service, Double> priceCol = new TableColumn<>("Цена, ₽");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(110);
        priceCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f ₽", v));
            }
        });
        tbl.getColumns().add(priceCol);

        Button addBtn  = accentBtn("+ Добавить");
        Button editBtn = secBtn("✏ Изменить");
        Button delBtn  = dangerBtn("🗑 Удалить");

        addBtn.setOnAction(e -> { serviceDialog(null, tbl); autoSave(); tab.setText("✂ Услуги (" + services.size() + ")"); });
        editBtn.setOnAction(e -> {
            Service sel = tbl.getSelectionModel().getSelectedItem();
            if (sel != null) { serviceDialog(sel, tbl); autoSave(); }
            else alert("Выберите строку.");
        });
        delBtn.setOnAction(e -> {
            Service sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите строку."); return; }
            if (confirm("Удалить услугу?")) { services.remove(sel); autoSave(); tab.setText("✂ Услуги (" + services.size() + ")"); }
        });

        HBox toolbar = new HBox(8, addBtn, editBtn, delBtn);
        VBox box = new VBox(10, toolbar, tbl);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tab.setContent(box);
        return tab;
    }

    // ── Вкладка: Записи ───────────────────────────────────────
    private Tab buildAppointmentTab() {
        Tab tab = new Tab("📅 Записи (" + appointments.size() + ")");

        TableView<Appointment> tbl = appointmentTable();
        tbl.setItems(appointments);
        VBox.setVgrow(tbl, Priority.ALWAYS);

        TableColumn<Appointment, Double> priceCol = new TableColumn<>("Цена, ₽");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);
        priceCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f ₽", v));
            }
        });
        tbl.getColumns().add(priceCol);

        Button addBtn    = accentBtn("+ Новая запись");
        Button doneBtn   = secBtn("✓ Завершить");
        Button cancelBtn = dangerBtn("✗ Отменить");
        Button delBtn    = dangerBtn("🗑 Удалить");

        addBtn.setOnAction(e -> { appointmentDialog(tbl); autoSave(); tab.setText("📅 Записи (" + appointments.size() + ")"); });
        doneBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (!"ожидает".equals(sel.getStatus())) { alert("Можно завершить только «ожидает»."); return; }
            sel.statusProperty().set("завершена"); tbl.refresh(); autoSave();
            status("Запись #" + sel.getId() + " завершена.");
        });
        cancelBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (!"ожидает".equals(sel.getStatus())) { alert("Можно отменить только «ожидает»."); return; }
            if (confirm("Отменить запись?")) { sel.statusProperty().set("отменена"); tbl.refresh(); autoSave(); }
        });
        delBtn.setOnAction(e -> {
            Appointment sel = tbl.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Выберите запись."); return; }
            if (confirm("Удалить запись?")) {
                appointments.remove(sel); autoSave();
                tab.setText("📅 Записи (" + appointments.size() + ")");
            }
        });

        HBox toolbar = new HBox(8, addBtn, doneBtn, cancelBtn, delBtn);
        VBox box = new VBox(10, toolbar, tbl);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tbl, Priority.ALWAYS);
        tab.setContent(box);
        return tab;
    }

    /** Экспорт всей БД в читаемый TXT-файл */
    private void exportToTxt() {
        String fileName = "caliper_export.txt";
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════\n");
            sb.append("  CALIBER — Экспорт базы данных\n");
            sb.append("  " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + "\n");
            sb.append("═══════════════════════════════════════════════\n\n");

            sb.append("▌ КЛИЕНТЫ (" + clients.size() + ")\n");
            sb.append("─────────────────────────────────────────────\n");
            for (Client c : clients)
                sb.append(String.format("  #%-4d %-30s %-18s %s\n",
                    c.getId(), c.getFullName(), c.getPhone(), c.getEmail()));

            sb.append("\n▌ МАСТЕРА (" + barbers.size() + ")\n");
            sb.append("─────────────────────────────────────────────\n");
            for (Barber b : barbers)
                sb.append(String.format("  #%-4d %-22s %-22s %.1f★\n",
                    b.getId(), b.getFullName(), b.getSpecialization(), b.getRating()));

            sb.append("\n▌ УСЛУГИ (" + services.size() + ")\n");
            sb.append("─────────────────────────────────────────────\n");
            for (Service s : services)
                sb.append(String.format("  #%-4d %-28s %-12s %5.0f ₽  %d мин\n",
                    s.getId(), s.getName(), s.getCategory(), s.getPrice(), s.getDurationMin()));

            sb.append("\n▌ ЗАПИСИ (" + appointments.size() + ")\n");
            sb.append("─────────────────────────────────────────────\n");
            for (Appointment a : appointments)
                sb.append(String.format("  #%-4d %-28s → %-18s %-18s %-16s %s  %.0f ₽\n",
                    a.getId(), a.getClientName(), a.getBarberName(),
                    a.getServiceName(), a.getDateTime(), a.getStatus(), a.getPrice()));

            sb.append("\n═══════════════════════════════════════════════\n");
            sb.append("  Итого: " + countRecords() + " строк\n");
            sb.append("═══════════════════════════════════════════════\n");

            Files.writeString(Path.of(fileName), sb.toString(), StandardCharsets.UTF_8);
            status("✅ Экспорт сохранён → " + Path.of(fileName).toAbsolutePath());
            alert("Файл экспорта создан:\n" + Path.of(fileName).toAbsolutePath());
        } catch (IOException ex) {
            alert("Ошибка экспорта: " + ex.getMessage());
        }
    }

    /** Автосохранение после любого изменения данных */
    private void autoSave() {
        saveToFile();
    }

    // ═══════════════════════════ ТАБЛИЦА ЗАПИСЕЙ ══════════════
    private TableView<Appointment> appointmentTable() {
        TableView<Appointment> tbl = new TableView<>();
        tbl.getStyleClass().add("caliper-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbl.getColumns().addAll(
            col("ID",         "id",          50),
            col("Клиент",     "clientName",  200),
            col("Мастер",     "barberName",  165),
            col("Услуга",     "serviceName", 185),
            col("Дата/Время", "dateTime",    140)
        );
        TableColumn<Appointment, String> stCol = new TableColumn<>("Статус");
        stCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        stCol.setPrefWidth(100);
        stCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(switch (v) {
                    case "завершена" -> "-fx-text-fill:#34d399;-fx-font-weight:bold;";
                    case "отменена"  -> "-fx-text-fill:#f87171;-fx-font-weight:bold;";
                    default          -> "-fx-text-fill:#f59e0b;-fx-font-weight:bold;";
                });
            }
        });
        tbl.getColumns().add(stCol);
        return tbl;
    }

    // ═══════════════════════════ ВСПОМОГАЛКИ UI ═══════════════
    @SuppressWarnings("unchecked")
    private <T> TableColumn<T, ?> col(String title, String prop, double w) {
        TableColumn<T, Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
    private VBox page() {
        VBox p = new VBox(16); p.setPadding(new Insets(24)); p.getStyleClass().add("content-area"); return p;
    }
    private ScrollPane scroll(Node n) {
        ScrollPane sp = new ScrollPane(n); sp.setFitToWidth(true); sp.getStyleClass().add("scroll"); return sp;
    }
    private TextField searchField(String prompt) {
        TextField tf = new TextField(); tf.setPromptText(prompt);
        tf.getStyleClass().add("search-field"); tf.setMaxWidth(380); return tf;
    }
    private TextField field(String prompt) {
        TextField tf = new TextField(); tf.setPromptText(prompt); tf.getStyleClass().add("caliper-field"); return tf;
    }
    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("form-label"); return l; }
    private Button accentBtn(String t) { Button b = new Button(t); b.getStyleClass().add("accent-btn"); return b; }
    private Button secBtn(String t)    { Button b = new Button(t); b.getStyleClass().add("sec-btn"); return b; }
    private Button dangerBtn(String t) { Button b = new Button(t); b.getStyleClass().add("danger-btn"); return b; }
    private ComboBox<String> combo()   { ComboBox<String> cb = new ComboBox<>(); cb.getStyleClass().add("caliper-combo"); return cb; }
    private GridPane formGrid() {
        GridPane g = new GridPane(); g.setHgap(14); g.setVgap(12); g.setPadding(new Insets(20, 24, 10, 24));
        ColumnConstraints c0 = new ColumnConstraints(130);
        ColumnConstraints c1 = new ColumnConstraints(); c1.setHgrow(Priority.ALWAYS); c1.setMinWidth(270);
        g.getColumnConstraints().addAll(c0, c1); return g;
    }
    @SuppressWarnings("unchecked")
    private <T> Dialog<T> dialog(String title) {
        Dialog<T> dlg = new Dialog<>();
        dlg.setTitle(title); dlg.initOwner(primaryStage);
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getStylesheets().add(buildCSS());
        return dlg;
    }
    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.initOwner(primaryStage); a.setHeaderText(null); a.showAndWait();
    }
    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.initOwner(primaryStage); a.setHeaderText(null);
        return a.showAndWait().map(r -> r == ButtonType.YES).orElse(false);
    }
    private String initials(String name) {
        String[] p = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, p.length); i++) if (!p[i].isEmpty()) sb.append(p[i].charAt(0));
        return sb.toString().toUpperCase();
    }

    // ═══════════════════════════ CSS ══════════════════════════
    private String buildCSS() {
        String css =
          "* { -fx-font-family:'Segoe UI',Arial,sans-serif; }"
          + ".root { -fx-background-color:#0f1117; }"
          + ".scroll>.viewport { -fx-background-color:transparent; }"
          + ".scroll { -fx-background-color:transparent; -fx-border-color:transparent; }"

          // Top-bar
          + ".top-bar { -fx-background-color:#1a1d2e;"
          +  " -fx-border-color:#2d3148; -fx-border-width:0 0 1 0; }"
          + ".logo-icon  { -fx-font-size:28px; -fx-text-fill:#4f8ef7; }"
          + ".logo-title { -fx-font-size:20px; -fx-font-weight:bold;"
          +  " -fx-text-fill:#e2e8f0; -fx-letter-spacing:3; }"
          + ".logo-sub   { -fx-font-size:11px; -fx-text-fill:#7c8db5; }"
          + ".top-date   { -fx-text-fill:#7c8db5; -fx-font-size:12px; }"

          // DB buttons in top bar
          + ".db-save-btn { -fx-background-color:#22543d; -fx-text-fill:#68d391;"
          +  " -fx-font-weight:bold; -fx-background-radius:6; -fx-padding:6 14; -fx-cursor:hand; -fx-font-size:12px; }"
          + ".db-save-btn:hover { -fx-background-color:#276749; }"
          + ".db-load-btn { -fx-background-color:#1a365d; -fx-text-fill:#63b3ed;"
          +  " -fx-background-radius:6; -fx-padding:6 14; -fx-cursor:hand; -fx-font-size:12px; }"
          + ".db-load-btn:hover { -fx-background-color:#2a4a7f; }"

          // Nav
          + ".nav-menu { -fx-background-color:#1a1d2e;"
          +  " -fx-border-color:#2d3148; -fx-border-width:0 1 0 0; }"
          + ".nav-btn { -fx-background-color:transparent; -fx-text-fill:#7c8db5;"
          +  " -fx-font-size:14px; -fx-padding:10 14 10 14; -fx-background-radius:8;"
          +  " -fx-cursor:hand; -fx-alignment:center-left; }"
          + ".nav-btn:hover { -fx-background-color:#1d2035; -fx-text-fill:#c5cae9; }"
          + ".nav-btn-active { -fx-background-color:#1e3a5f; -fx-text-fill:#4f8ef7;"
          +  " -fx-font-weight:bold; }"

          // Content
          + ".content-area { -fx-background-color:#0f1117; }"
          + ".page-title    { -fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#e2e8f0; }"
          + ".section-title { -fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#7c8db5; }"

          // DB page
          + ".db-file-label { -fx-text-fill:#7c8db5; -fx-font-size:12px;"
          +  " -fx-background-color:#141726; -fx-padding:8 12; -fx-background-radius:6; }"
          + ".db-stats-row  { -fx-background-color:transparent; }"

          // DB Tabs
          + ".db-tabs { -fx-background-color:#0f1117; }"
          + ".db-tabs .tab-header-area { -fx-background-color:#141726; }"
          + ".db-tabs .tab { -fx-background-color:#1a1d2e; -fx-text-fill:#7c8db5; -fx-padding:6 14; }"
          + ".db-tabs .tab:selected { -fx-background-color:#1e3a5f; -fx-text-fill:#4f8ef7; }"
          + ".db-tabs .tab-label { -fx-font-size:13px; }"

          // Stat cards
          + ".stat-card  { -fx-background-color:#1a1d2e; -fx-background-radius:12;"
          +  " -fx-border-radius:12; -fx-effect:dropshadow(gaussian,#00000044,10,0,0,4); }"
          + ".stat-value { -fx-font-size:30px; -fx-font-weight:bold; }"
          + ".stat-label { -fx-font-size:12px; -fx-text-fill:#7c8db5; }"

          // Barber cards
          + ".barber-card { -fx-background-color:#1a1d2e; -fx-background-radius:14;"
          +  " -fx-border-color:#2d3148; -fx-border-radius:14;"
          +  " -fx-effect:dropshadow(gaussian,#00000055,12,0,0,4); }"
          + ".barber-card:hover { -fx-border-color:#4f8ef7; }"
          + ".barber-name  { -fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#e2e8f0; }"
          + ".barber-spec  { -fx-font-size:12px; -fx-text-fill:#7c8db5; }"
          + ".barber-stars { -fx-font-size:15px; -fx-text-fill:#f59e0b; }"
          + ".barber-phone { -fx-font-size:11px; -fx-text-fill:#a0aec0; }"
          + ".barber-stat  { -fx-font-size:11px; -fx-text-fill:#4a5568; }"
          + ".avatar-initials { -fx-font-size:17px; -fx-font-weight:bold; -fx-text-fill:#4f8ef7; }"

          // Card btns
          + ".card-btn { -fx-background-color:#252840; -fx-text-fill:#a0aec0;"
          +  " -fx-background-radius:6; -fx-cursor:hand; -fx-padding:4 10; }"
          + ".card-btn:hover { -fx-background-color:#2d3154; }"
          + ".card-btn-danger { -fx-background-color:#f8717122; -fx-text-fill:#f87171;"
          +  " -fx-border-color:#f87171; -fx-border-radius:6; -fx-background-radius:6;"
          +  " -fx-cursor:hand; -fx-padding:3 9; }"
          + ".card-btn-danger:hover { -fx-background-color:#f8717133; }"

          // Table
          + ".caliper-table { -fx-background-color:#1a1d2e;"
          +  " -fx-border-color:#2d3148; -fx-border-radius:10; -fx-background-radius:10; }"
          + ".caliper-table .column-header-background { -fx-background-color:#141726; }"
          + ".caliper-table .column-header .label {"
          +  " -fx-text-fill:#7c8db5; -fx-font-weight:bold; -fx-font-size:12px; }"
          + ".caliper-table .table-cell { -fx-text-fill:#c5cae9; -fx-font-size:13px;"
          +  " -fx-border-color:#1e2235; -fx-border-width:0 0 1 0; }"
          + ".caliper-table .table-row-cell:selected .table-cell { -fx-background-color:#1e3a5f; }"
          + ".caliper-table .table-row-cell:hover .table-cell    { -fx-background-color:#1d2035; }"
          + ".caliper-table .table-row-cell:odd .table-cell      { -fx-background-color:#161929; }"

          // Fields
          + ".caliper-field { -fx-background-color:#141726; -fx-text-fill:#e2e8f0;"
          +  " -fx-border-color:#2d3148; -fx-border-radius:6; -fx-background-radius:6;"
          +  " -fx-padding:7 10; }"
          + ".caliper-field:focused { -fx-border-color:#4f8ef7; }"
          + ".search-field { -fx-background-color:#1a1d2e; -fx-text-fill:#e2e8f0;"
          +  " -fx-border-color:#2d3148; -fx-border-radius:20; -fx-background-radius:20;"
          +  " -fx-padding:8 14; -fx-font-size:13px; }"
          + ".search-field:focused { -fx-border-color:#4f8ef7; }"
          + ".form-label { -fx-text-fill:#7c8db5; -fx-font-size:13px; }"

          // ComboBox
          + ".caliper-combo { -fx-background-color:#1a1d2e; -fx-text-fill:#e2e8f0;"
          +  " -fx-border-color:#2d3148; -fx-border-radius:6; -fx-background-radius:6;"
          +  " -fx-pref-width:200; }"
          + ".caliper-combo .arrow-button { -fx-background-color:transparent; }"
          + ".caliper-combo .arrow { -fx-background-color:#7c8db5; }"
          + ".caliper-combo .list-cell { -fx-background-color:#1a1d2e; -fx-text-fill:#e2e8f0; }"
          + ".caliper-combo .list-view { -fx-background-color:#1a1d2e; }"

          // Buttons
          + ".accent-btn { -fx-background-color:#4f8ef7; -fx-text-fill:white;"
          +  " -fx-font-weight:bold; -fx-background-radius:8; -fx-padding:8 18; -fx-cursor:hand; }"
          + ".accent-btn:hover { -fx-background-color:#3b7de8; }"
          + ".sec-btn { -fx-background-color:#252840; -fx-text-fill:#c5cae9;"
          +  " -fx-background-radius:8; -fx-padding:8 18; -fx-cursor:hand; }"
          + ".sec-btn:hover { -fx-background-color:#2d3154; }"
          + ".danger-btn { -fx-background-color:#f8717122; -fx-text-fill:#f87171;"
          +  " -fx-border-color:#f87171; -fx-border-radius:8; -fx-background-radius:8;"
          +  " -fx-padding:7 17; -fx-cursor:hand; }"
          + ".danger-btn:hover { -fx-background-color:#f8717133; }"

          // Status bar
          + ".status-bar { -fx-background-color:#141726;"
          +  " -fx-border-color:#2d3148; -fx-border-width:1 0 0 0; }"
          + ".status-label { -fx-text-fill:#4a5568; -fx-font-size:12px; }"

          // Scrollbar
          + ".scroll-bar { -fx-background-color:#0f1117; }"
          + ".scroll-bar .thumb { -fx-background-color:#2d3148; -fx-background-radius:4; }"
          + ".scroll-bar .track { -fx-background-color:#141726; }"

          // Dialog
          + ".dialog-pane { -fx-background-color:#1a1d2e; }"
          + ".dialog-pane .header-panel { -fx-background-color:#141726; }"
          + ".dialog-pane .label { -fx-text-fill:#e2e8f0; }"
          + ".dialog-pane .button-bar .button { -fx-background-color:#252840;"
          +  " -fx-text-fill:#c5cae9; -fx-background-radius:6; }"
          + ".dialog-pane .button-bar .button:hover { -fx-background-color:#2d3154; }";

        return "data:text/css;base64,"
             + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
    }
}
