package com.caliber;

import com.caliber.models.*;
import com.caliber.services.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import com.caliber.models.AppointmentStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainController {
    private CaliberApplication app;
    private User currentUser;
    private BorderPane mainLayout;
    private VBox contentArea;
    private Label userLabel;

    public MainController(CaliberApplication app) {
        this.app = app;
        initMainLayout();
    }

    private void initMainLayout() {
        mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("panel-main");

        mainLayout.setTop(createTopBar());

        contentArea = new VBox(15);
        contentArea.setPadding(new Insets(20));
        contentArea.getStyleClass().add("panel-content");
        mainLayout.setCenter(contentArea);

        mainLayout.setLeft(createNavPanel());
        showWelcome();
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.getStyleClass().add("panel-topbar");

        Label title = new Label("Caliber");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #c49a6c;");
        HBox.setHgrow(title, Priority.ALWAYS);

        userLabel = new Label();
        userLabel.setStyle("-fx-text-fill: #2c2c2c;");

        Button logoutBtn = new Button("Выйти");
        logoutBtn.getStyleClass().add("button-logout");
        logoutBtn.setOnAction(e -> {
            currentUser = null;
            app.switchToLogin();
        });

        topBar.getChildren().addAll(title, userLabel, logoutBtn);
        return topBar;
    }

    private VBox createNavPanel() {
        VBox nav = new VBox(5);
        nav.setPadding(new Insets(20, 10, 20, 10));
        nav.setMinWidth(180);
        nav.getStyleClass().add("panel-sidebar");

        String[] menuItems = {"Главная", "Услуги", "Запись", "Мастера", "Отзывы", "Личный кабинет"};
        for (String item : menuItems) {
            nav.getChildren().add(createNavButton(item, false));
        }

        if (currentUser != null &&
                (currentUser.getRole().equals("barber") || currentUser.getRole().equals("owner"))) {
            nav.getChildren().add(createNavButton("Мои записи (мастер)", false));
            nav.getChildren().add(createNavButton("Клиенты", false));
            nav.getChildren().add(createNavButton("Оплаты", false));
        }

        if (currentUser != null && currentUser.getRole().equals("client")) {
            nav.getChildren().add(createNavButton("Мои записи", false));
        }

        if (currentUser != null && currentUser.getRole().equals("owner")) {
            nav.getChildren().add(createNavButton("Управление услугами", true));
            nav.getChildren().add(createNavButton("Управление мастерами", true));
            nav.getChildren().add(createNavButton("Управление пользователями", true));
            nav.getChildren().add(createNavButton("Статистика", true));
        }

        return nav;
    }

    private Button createNavButton(String title, boolean highlight) {
        Button btn = new Button(title);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: "
                + (highlight ? "#c49a6c" : "#2c2c2c")
                + "; -fx-alignment: CENTER_LEFT; -fx-padding: 10 15;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> handleMenuClick(title));
        return btn;
    }

    private void handleMenuClick(String item) {
        contentArea.getChildren().clear();
        switch (item) {
            case "Главная":              showWelcome(); break;
            case "Услуги":               showCatalog(); break;
            case "Запись":               showBooking(); break;
            case "Мастера":              showBarbers(); break;
            case "Отзывы":               showReviews(); break;
            case "Личный кабинет":       showProfile(); break;
            case "Мои записи":           showClientAppointments(); break;
            case "Мои записи (мастер)":  showMyAppointmentsBarber(); break;
            case "Клиенты":              showClients(); break;
            case "Оплаты":               showPayments(); break;
            case "Управление услугами":  showServiceManagement(); break;
            case "Управление мастерами": showBarberManagement(); break;
            case "Управление пользователями": showUserManagement(); break;
            case "Статистика":           showStatistics(); break;
            default:                     showWelcome();
        }
    }

    // ---------- Главная, каталог, мастера, отзывы ----------

    private void showWelcome() {
        VBox welcome = new VBox(15);
        welcome.setAlignment(Pos.CENTER);
        welcome.setPadding(new Insets(40));

        Label title = new Label("Добро пожаловать в Caliber!");
        title.getStyleClass().add("welcome-title");
        Label desc = new Label("Барбер-шоп для настоящих мужчин");
        desc.getStyleClass().add("welcome-subtitle");
        Text info = new Text("Стрижка | Борода | Комплекс | Уход");
        info.getStyleClass().add("welcome-highlight");

        welcome.getChildren().addAll(title, desc, info);
        contentArea.getChildren().add(welcome);
    }

    private void showCatalog() {
        VBox catalog = new VBox(15);
        catalog.setPadding(new Insets(10));
        Label title = new Label("Каталог услуг");
        title.getStyleClass().add("label-title");

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("Все категории", "Стрижка", "Борода", "Комплекс", "Уход");
        categoryFilter.setValue("Все категории");

        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по названию...");
        searchField.setPrefWidth(200);

        Button searchBtn = new Button("Найти");
        searchBtn.getStyleClass().add("button-primary");
        filterBox.getChildren().addAll(new Label("Категория:"), categoryFilter, searchField, searchBtn);

        ListView<VBox> serviceList = new ListView<>();
        Runnable updateList = () -> {
            serviceList.getItems().clear();
            String searchText = searchField.getText().toLowerCase();
            String category = categoryFilter.getValue();

            for (Service s : DataStorage.getInstance().getServices()) {
                if (!category.equals("Все категории") && !s.getCategory().equals(category)) continue;
                if (!searchText.isEmpty() && !s.getName().toLowerCase().contains(searchText)) continue;

                VBox card = new VBox(5);
                card.setPadding(new Insets(10));
                card.getStyleClass().add("card");

                Label name = new Label(s.getName());
                name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
                Label desc = new Label(s.getDescription());
                desc.setStyle("-fx-text-fill: #5a5a5a;");

                HBox bottom = new HBox(15);
                Label price = new Label(String.format("%.0f руб.", s.getPrice()));
                price.getStyleClass().add("price");
                Label duration = new Label(s.getDuration() + " мин.");
                duration.setStyle("-fx-text-fill: #888888;");
                bottom.getChildren().addAll(price, duration);

                card.getChildren().addAll(name, desc, bottom);
                serviceList.getItems().add(card);
            }
        };

        searchBtn.setOnAction(e -> updateList.run());
        searchField.setOnKeyReleased(e -> updateList.run());
        categoryFilter.setOnAction(e -> updateList.run());
        updateList.run();

        catalog.getChildren().addAll(title, filterBox, serviceList);
        contentArea.getChildren().add(catalog);
    }

    private void showBarbers() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Наши мастера");
        title.getStyleClass().add("label-title");

        ListView<VBox> list = new ListView<>();
        for (Barber b : DataStorage.getInstance().getBarbers()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label name = new Label(b.getFullName());
            name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
            Label spec = new Label("Специализация: " + b.getSpecialization());
            spec.setStyle("-fx-text-fill: #5a5a5a;");
            Label rating = new Label("Рейтинг: " + AppointmentService.getInstance().getRating(b.getId()));
            rating.getStyleClass().add("price");

            card.getChildren().addAll(name, spec, rating);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    private void showReviews() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Отзывы");
        title.getStyleClass().add("label-title");

        ListView<VBox> list = new ListView<>();
        for (Review r : DataStorage.getInstance().getReviews()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label client = new Label("Клиент: " + r.getClientId());
            client.setStyle("-fx-text-fill: #5a5a5a;");
            String stars = "★".repeat(Math.min(r.getRating(), 5)) + "☆".repeat(Math.max(0, 5 - r.getRating()));
            Label rating = new Label("Оценка: " + stars);
            rating.getStyleClass().add("price");
            Label comment = new Label(r.getComment());
            comment.setWrapText(true);
            comment.setStyle("-fx-text-fill: #2c2c2c;");

            card.getChildren().addAll(client, rating, comment);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    private void showProfile() {
        VBox profile = new VBox(15);
        profile.setPadding(new Insets(10));
        Label title = new Label("Личный кабинет");
        title.getStyleClass().add("label-title");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.add(new Label("ФИО:"),     0, 0);
        grid.add(new Label(currentUser.getFullName()), 1, 0);
        grid.add(new Label("Телефон:"), 0, 1);
        grid.add(new Label(currentUser.getPhone()), 1, 1);
        grid.add(new Label("Email:"),   0, 2);
        grid.add(new Label(currentUser.getEmail()), 1, 2);
        grid.add(new Label("Роль:"),    0, 3);
        grid.add(new Label(currentUser.getRoleDisplayName()), 1, 3);

        profile.getChildren().addAll(title, grid);
        contentArea.getChildren().add(profile);
    }

    // ---------- Запись с реальными слотами ----------

    private void showBooking() {
        VBox booking = new VBox(15);
        booking.setPadding(new Insets(10));
        Label title = new Label("Запись к мастеру");
        title.getStyleClass().add("label-title");

        ComboBox<Barber> barberCombo = new ComboBox<>();
        barberCombo.getItems().addAll(DataStorage.getInstance().getBarbers());

        ComboBox<Service> serviceCombo = new ComboBox<>();
        serviceCombo.getItems().addAll(DataStorage.getInstance().getServices());

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Выберите дату");

        ComboBox<String> timeCombo = new ComboBox<>();
        timeCombo.setPromptText("Сначала выберите мастера, услугу и дату");

        // Обновление списка свободных слотов при изменении выбора
        Runnable refreshSlots = () -> {
            timeCombo.getItems().clear();
            Barber barber = barberCombo.getValue();
            Service service = serviceCombo.getValue();
            LocalDate date = datePicker.getValue();
            if (barber == null || service == null || date == null) {
                timeCombo.setPromptText("Сначала выберите мастера, услугу и дату");
                return;
            }
            timeCombo.getItems().addAll(
                    SlotService.getInstance().getAvailableSlots(barber.getId(), date, service.getDuration()));
            timeCombo.setPromptText(timeCombo.getItems().isEmpty()
                    ? "Нет свободных слотов" : "Выберите время");
        };
        barberCombo.setOnAction(e -> refreshSlots.run());
        serviceCombo.setOnAction(e -> refreshSlots.run());
        datePicker.setOnAction(e -> refreshSlots.run());

        Button bookBtn = new Button("Записаться");
        bookBtn.getStyleClass().add("button-primary");
        bookBtn.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");

        bookBtn.setOnAction(e -> {
            Barber barber = barberCombo.getValue();
            Service service = serviceCombo.getValue();
            LocalDate date = datePicker.getValue();
            String time = timeCombo.getValue();

            if (barber == null || service == null || date == null || time == null) {
                showAlert("Ошибка", "Заполните все поля");
                return;
            }

            String dateFormatted = date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

            boolean available = AppointmentService.getInstance()
                    .isTimeSlotAvailable(barber.getId(), dateFormatted, time, service.getDuration());
            if (!available) {
                showAlert("Занято", "Это время уже занято. Выберите другое.");
                return;
            }

            Appointment appointment = AppointmentService.getInstance().createAppointment(
                    currentUser.getId(), barber.getId(), service.getId(),
                    dateFormatted + " " + time, service.getDuration());

            if (appointment != null) {
                showAlert("Успешно!", "Вы записаны на " + dateFormatted + " в " + time);
                contentArea.getChildren().clear();
                showWelcome();
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.add(new Label("Мастер:"),  0, 0); grid.add(barberCombo, 1, 0);
        grid.add(new Label("Услуга:"),  0, 1); grid.add(serviceCombo, 1, 1);
        grid.add(new Label("Дата:"),    0, 2); grid.add(datePicker, 1, 2);
        grid.add(new Label("Время:"),   0, 3); grid.add(timeCombo, 1, 3);

        booking.getChildren().addAll(title, grid, bookBtn);
        contentArea.getChildren().add(booking);
    }

    // ---------- Мои записи клиента ----------

    private void showClientAppointments() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Мои записи");
        title.getStyleClass().add("label-title");

        ListView<VBox> list = new ListView<>();
        for (Appointment a : AppointmentService.getInstance()
                .getAppointmentsByClient(currentUser.getId())) {

            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label date = new Label("Дата: " + a.getAppointmentDate()
                    + " — " + a.getEndTime());
            date.setStyle("-fx-font-size: 14px; -fx-text-fill: #2c2c2c;");

            Label status = new Label("Статус: " + a.getStatusTitle());
            status.setStyle("-fx-text-fill: #5a5a5a;");

            card.getChildren().addAll(date, status);

            if (a.getStatus() == AppointmentStatus.ОЖИДАЕТ) {
                Button cancel = new Button("Отменить");
                cancel.getStyleClass().add("button-danger");
                cancel.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Отмена записи");
                    dialog.setHeaderText("Укажите причину отмены");
                    dialog.showAndWait().ifPresent(reason -> {
                        boolean ok = AppointmentService.getInstance()
                                .cancelByClient(a.getId(), currentUser.getId(), reason);
                        if (ok) {
                            showAlert("Отменено", "Запись отменена");
                            contentArea.getChildren().clear();
                            showClientAppointments();
                        }
                    });
                });
                card.getChildren().add(cancel);
            } else if (a.getStatus() == AppointmentStatus.ОПЛАЧЕНА) {
                Button review = new Button("Оставить отзыв");
                review.getStyleClass().add("button-primary");
                review.setOnAction(e -> showReviewDialog(a));
                card.getChildren().add(review);
            }

            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    private void showReviewDialog(Appointment appointment) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Отзыв о мастере");
        dialog.setHeaderText("Оцените услугу");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        ComboBox<Integer> rating = new ComboBox<>();
        rating.getItems().addAll(1, 2, 3, 4, 5);
        rating.setValue(5);

        TextArea comment = new TextArea();
        comment.setPromptText("Комментарий");
        comment.setPrefRowCount(4);

        box.getChildren().addAll(new Label("Оценка:"), rating,
                new Label("Комментарий:"), comment);

        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            try {
                ReviewService.getInstance().addReview(
                        currentUser.getId(),
                        appointment.getBarberId(),
                        appointment.getId(),
                        rating.getValue(),
                        comment.getText()
                );
                showAlert("Спасибо!", "Отзыв сохранён, рейтинг мастера обновлён");
                contentArea.getChildren().clear();
                showClientAppointments();
            } catch (RuntimeException ex) {
                showAlert("Ошибка", ex.getMessage());
            }
        });
    }

    // ---------- Мои записи мастера ----------

    private void showMyAppointmentsBarber() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Мои записи");
        title.getStyleClass().add("label-title");

        // Ищем barberId по текущему пользователю
        String barberId = currentUser.getBarberId();
        if (barberId == null) {
            String fullName = currentUser.getFullName();
            for (Barber b : DataStorage.getInstance().getBarbers()) {
                if (b.getFullName().equals(fullName)) { barberId = b.getId(); break; }
            }
        }
        if (barberId == null) {
            Label error = new Label("Для пользователя не найден профиль мастера");
            error.setStyle("-fx-text-fill: #c0392b;");
            view.getChildren().addAll(title, error);
            contentArea.getChildren().add(view);
            return;
        }

        ListView<VBox> list = new ListView<>();
        for (Appointment a : AppointmentService.getInstance().getAppointmentsByBarber(barberId, null)) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label client = new Label("Клиент: " + a.getClientId());
            client.setStyle("-fx-text-fill: #2c2c2c;");
            Label date = new Label("Дата: " + a.getAppointmentDate());
            date.setStyle("-fx-text-fill: #5a5a5a;");
            Label status = new Label("Статус: " + a.getStatusTitle());
            status.setStyle("-fx-text-fill: #5a5a5a;");

            card.getChildren().addAll(client, date, status);

            if (a.getStatus() == AppointmentStatus.ОЖИДАЕТ) {
                HBox actions = new HBox(10);
                Button complete = new Button("Завершить");
                complete.getStyleClass().add("button-success");
                complete.setOnAction(e -> {
                    AppointmentService.getInstance().updateStatus(a.getId(), AppointmentStatus.ЗАВЕРШЕНА, null);
                    contentArea.getChildren().clear();
                    showMyAppointmentsBarber();
                });
                Button cancel = new Button("Отменить");
                cancel.getStyleClass().add("button-danger");
                cancel.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Отмена записи");
                    dialog.setHeaderText("Укажите причину отмены");
                    dialog.showAndWait().ifPresent(reason -> {
                        AppointmentService.getInstance().updateStatus(
                                a.getId(), AppointmentStatus.ОТМЕНЕНА, reason);
                        contentArea.getChildren().clear();
                        showMyAppointmentsBarber();
                    });
                });
                actions.getChildren().addAll(complete, cancel);
                card.getChildren().add(actions);
            }
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    // ---------- Клиенты, оплаты ----------

    private void showClients() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Клиенты");
        title.getStyleClass().add("label-title");

        ListView<VBox> list = new ListView<>();
        for (Client c : DataStorage.getInstance().getClients()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");
            Label name = new Label(c.getFullName());
            name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
            Label phone = new Label("Телефон: " + c.getPhone());
            phone.setStyle("-fx-text-fill: #5a5a5a;");
            Label email = new Label("Email: " + c.getEmail());
            email.setStyle("-fx-text-fill: #5a5a5a;");
            card.getChildren().addAll(name, phone, email);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    private void showPayments() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Оплаты");
        title.getStyleClass().add("label-title");

        String barberId = currentUser.getBarberId();
        if (barberId == null) {
            for (Barber b : DataStorage.getInstance().getBarbers()) {
                if (b.getFullName().equals(currentUser.getFullName())) {
                    barberId = b.getId(); break;
                }
            }
        }
        if (barberId == null) {
            Label error = new Label("Профиль мастера не найден");
            view.getChildren().addAll(title, error);
            contentArea.getChildren().add(view);
            return;
        }

        ListView<VBox> list = new ListView<>();
        for (Appointment a : AppointmentService.getInstance().getAppointmentsByBarber(barberId, null)) {
            if (a.getStatus() != AppointmentStatus.ЗАВЕРШЕНА) continue;

            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label client = new Label("Клиент: " + a.getClientId());
            Service service = DataStorage.getInstance().findService(a.getServiceId());
            double amount = service != null ? service.getPrice() : 0;
            Label amountLabel = new Label("Сумма: " + amount + " руб.");
            amountLabel.getStyleClass().add("price-large");

            ComboBox<String> method = new ComboBox<>();
            method.getItems().addAll("Наличные", "Карта", "QR-код");
            method.setValue("Наличные");

            Button pay = new Button("Оплатить");
            pay.getStyleClass().add("button-primary");
            pay.setOnAction(e -> {
                Payment payment = new Payment(
                        "P" + java.util.UUID.randomUUID(),
                        a.getId(),
                        amount,
                        method.getValue(),
                        java.time.LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                );
                DataStorage.getInstance().addPayment(payment);
                AppointmentService.getInstance().updateStatus(a.getId(), AppointmentStatus.ОПЛАЧЕНА, null);
                showAlert("Успешно!", "Оплата принята");
                contentArea.getChildren().clear();
                showPayments();
            });

            card.getChildren().addAll(client, amountLabel, method, pay);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

    // ---------- Управление услугами ----------

    private void showServiceManagement() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Управление услугами");
        title.getStyleClass().add("label-title");

        Button addBtn = new Button("+ Добавить услугу");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> addServiceDialog());

        ListView<VBox> list = new ListView<>();
        for (Service s : DataStorage.getInstance().getServices()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");
            Label name = new Label(s.getName());
            name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
            Label info = new Label(s.getCategory() + " | " + s.getDuration() + " мин. | " + s.getPrice() + " руб.");
            info.setStyle("-fx-text-fill: #5a5a5a;");
            Button del = new Button("Удалить");
            del.getStyleClass().add("button-danger");
            del.setOnAction(e -> {
                DataStorage.getInstance().removeService(s);
                contentArea.getChildren().clear();
                showServiceManagement();
            });
            card.getChildren().addAll(name, info, del);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addServiceDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Добавление услуги");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField descField = new TextField();
        TextField priceField = new TextField();
        TextField durationField = new TextField();
        ComboBox<String> catCombo = new ComboBox<>();
        catCombo.getItems().addAll("Стрижка", "Борода", "Комплекс", "Уход");

        grid.add(new Label("Название:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Описание:"), 0, 1); grid.add(descField, 1, 1);
        grid.add(new Label("Цена:"),     0, 2); grid.add(priceField, 1, 2);
        grid.add(new Label("Длительность (мин):"), 0, 3); grid.add(durationField, 1, 3);
        grid.add(new Label("Категория:"), 0, 4); grid.add(catCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            try {
                Service service = new Service(
                        "S" + java.util.UUID.randomUUID(),
                        nameField.getText().trim(),
                        descField.getText().trim(),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(durationField.getText().trim()),
                        catCombo.getValue()
                );
                DataStorage.getInstance().addService(service);
                contentArea.getChildren().clear();
                showServiceManagement();
            } catch (NumberFormatException ex) {
                showAlert("Ошибка", "Цена и длительность должны быть числами");
            }
        });
    }

    // ---------- Управление мастерами и пользователями ----------

    private void showBarberManagement() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Управление мастерами");
        title.getStyleClass().add("label-title");

        Button addBtn = new Button("+ Добавить мастера");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> addBarberDialog());

        ListView<VBox> list = new ListView<>();
        for (Barber b : DataStorage.getInstance().getBarbers()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");
            Label name = new Label(b.getFullName());
            name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
            Label info = new Label(b.getSpecialization() + " | " + b.getPhone());
            info.setStyle("-fx-text-fill: #5a5a5a;");
            Label rating = new Label("Рейтинг: " + AppointmentService.getInstance().getRating(b.getId()));
            rating.getStyleClass().add("price");
            Button del = new Button("Удалить");
            del.getStyleClass().add("button-danger");
            del.setOnAction(e -> {
                DataStorage.getInstance().removeBarber(b);
                contentArea.getChildren().clear();
                showBarberManagement();
            });
            card.getChildren().addAll(name, info, rating, del);
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addBarberDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Добавление мастера");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField name = new TextField();
        TextField spec = new TextField();
        TextField phone = new TextField();

        grid.add(new Label("ФИО:"), 0, 0); grid.add(name, 1, 0);
        grid.add(new Label("Специализация:"), 0, 1); grid.add(spec, 1, 1);
        grid.add(new Label("Телефон:"), 0, 2); grid.add(phone, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            Barber barber = new Barber(
                    "B" + java.util.UUID.randomUUID(),
                    name.getText().trim(),
                    spec.getText().trim(),
                    phone.getText().trim(),
                    LocalDate.now().toString(),
                    0.0
            );
            DataStorage.getInstance().addBarber(barber);
            contentArea.getChildren().clear();
            showBarberManagement();
        });
    }

    private void showUserManagement() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        Label title = new Label("Управление пользователями");
        title.getStyleClass().add("label-title");

        Button addBtn = new Button("+ Добавить пользователя");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> addUserDialog());

        ListView<VBox> list = new ListView<>();
        for (User u : AuthService.getInstance().getAllUsers()) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");
            Label name = new Label(u.getFullName());
            name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
            Label info = new Label(u.getLogin() + " | " + u.getRoleDisplayName() + " | " + u.getPhone());
            info.setStyle("-fx-text-fill: #5a5a5a;");
            card.getChildren().addAll(name, info);

            if (!u.getLogin().equals(currentUser.getLogin())) {
                Button del = new Button("Удалить");
                del.getStyleClass().add("button-danger");
                del.setOnAction(e -> {
                    AuthService.getInstance().deleteUser(u.getLogin());
                    contentArea.getChildren().clear();
                    showUserManagement();
                });
                card.getChildren().add(del);
            }
            list.getItems().add(card);
        }
        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addUserDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Добавление пользователя");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField login = new TextField();
        PasswordField password = new PasswordField();
        TextField name = new TextField();
        TextField phone = new TextField();
        TextField email = new TextField();
        ComboBox<String> role = new ComboBox<>();
        role.getItems().addAll("client", "barber", "owner");
        role.setValue("client");

        grid.add(new Label("Логин:"), 0, 0); grid.add(login, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1); grid.add(password, 1, 1);
        grid.add(new Label("ФИО:"), 0, 2); grid.add(name, 1, 2);
        grid.add(new Label("Телефон:"), 0, 3); grid.add(phone, 1, 3);
        grid.add(new Label("Email:"), 0, 4); grid.add(email, 1, 4);
        grid.add(new Label("Роль:"), 0, 5); grid.add(role, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            User user = new User(
                    login.getText().trim(),
                    password.getText().trim(),
                    name.getText().trim(),
                    phone.getText().trim(),
                    email.getText().trim(),
                    role.getValue()
            );
            AuthService.getInstance().register(user);
            contentArea.getChildren().clear();
            showUserManagement();
        });
    }

    // ---------- Статистика с периодом ----------

    private void showStatistics() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(10));
        Label title = new Label("Отчёт по выручке за период");
        title.getStyleClass().add("label-title");

        DatePicker from = new DatePicker(LocalDate.now().withDayOfMonth(1));
        DatePicker to = new DatePicker(LocalDate.now());

        Button build = new Button("Построить отчёт");
        build.getStyleClass().add("button-primary");

        VBox result = new VBox(8);

        build.setOnAction(e -> {
            result.getChildren().clear();
            if (from.getValue() == null || to.getValue() == null) {
                result.getChildren().add(new Label("Укажите период"));
                return;
            }
            ReportService.RevenueReport r = ReportService.getInstance()
                    .buildRevenueReport(from.getValue(), to.getValue());

            Label total = new Label(String.format("Итого за период: %.2f руб.", r.total));
            total.getStyleClass().add("price-large");

            result.getChildren().add(total);
            result.getChildren().add(buildSection("По мастерам", r.byBarber));
            result.getChildren().add(buildSection("По услугам", r.byService));
            result.getChildren().add(buildSection("По способам оплаты", r.byMethod));
        });

        HBox controls = new HBox(10,
                new Label("С:"), from, new Label("По:"), to, build);

        view.getChildren().addAll(title, controls, result);
        contentArea.getChildren().add(view);
    }

    private VBox buildSection(String header, java.util.Map<String, Double> data) {
        VBox section = new VBox(3);
        Label h = new Label(header + ":");
        h.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c2c2c;");
        section.getChildren().add(h);
        if (data.isEmpty()) {
            section.getChildren().add(new Label("  — нет данных"));
        } else {
            data.forEach((k, v) -> section.getChildren().add(
                    new Label("  " + k + " — " + String.format("%.2f", v) + " руб.")));
        }
        return section;
    }

    // ---------- Служебное ----------

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStyleClass().add("dialog-pane");
        alert.showAndWait();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        userLabel.setText(user.getFullName() + " (" + user.getRoleDisplayName() + ")");
        mainLayout.setLeft(createNavPanel());
    }

    public Scene getScene() {
        Scene scene = new Scene(mainLayout, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/com/caliber/styles.css").toExternalForm());
        return scene;
    }
}