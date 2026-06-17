package com.caliber;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import com.caliber.models.*;
import com.caliber.services.*;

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

        HBox topBar = createTopBar();
        mainLayout.setTop(topBar);

        contentArea = new VBox(15);
        contentArea.setPadding(new Insets(20));
        contentArea.getStyleClass().add("panel-content");
        mainLayout.setCenter(contentArea);

        VBox navPanel = createNavPanel();
        mainLayout.setLeft(navPanel);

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
            Button btn = new Button(item);
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c2c2c; -fx-alignment: CENTER_LEFT; -fx-padding: 10 15;");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> handleMenuClick(item));
            nav.getChildren().add(btn);
        }

        if (currentUser != null && (currentUser.getRole().equals("barber") || currentUser.getRole().equals("owner"))) {
            String[] barberItems = {"Мои записи", "Клиенты", "Оплаты"};
            for (String item : barberItems) {
                Button btn = new Button("  " + item);
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #5a5a5a; -fx-alignment: CENTER_LEFT; -fx-padding: 8 15 8 30;");
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.setOnAction(e -> handleMenuClick(item));
                nav.getChildren().add(btn);
            }
        }

        if (currentUser != null && currentUser.getRole().equals("owner")) {
            String[] ownerItems = {"Управление услугами", "Управление мастерами", "Управление пользователями", "Статистика"};
            for (String item : ownerItems) {
                Button btn = new Button("  " + item);
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #c49a6c; -fx-alignment: CENTER_LEFT; -fx-padding: 8 15 8 30;");
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.setOnAction(e -> handleMenuClick(item));
                nav.getChildren().add(btn);
            }
        }

        return nav;
    }

    private void handleMenuClick(String item) {
        contentArea.getChildren().clear();

        switch (item) {
            case "Главная": showWelcome(); break;
            case "Услуги": showCatalog(); break;
            case "Запись": showBooking(); break;
            case "Мастера": showBarbers(); break;
            case "Отзывы": showReviews(); break;
            case "Личный кабинет": showProfile(); break;
            case "Мои записи": showMyAppointments(); break;
            case "Клиенты": showClients(); break;
            case "Оплаты": showPayments(); break;
            case "Управление услугами": showServiceManagement(); break;
            case "Управление мастерами": showBarberManagement(); break;
            case "Управление пользователями": showUserManagement(); break;
            case "Статистика": showStatistics(); break;
            default: showWelcome();
        }
    }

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

        // Фильтры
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
        timeCombo.setPromptText("Выберите время");
        String[] times = {"10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00",
                "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30",
                "17:00", "17:30", "18:00", "18:30", "19:00"};
        timeCombo.getItems().addAll(times);

        Button bookBtn = new Button("Записаться");
        bookBtn.getStyleClass().add("button-primary");
        bookBtn.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");

        bookBtn.setOnAction(e -> {
            Barber barber = barberCombo.getValue();
            Service service = serviceCombo.getValue();
            String date = datePicker.getValue() != null ? datePicker.getValue().toString() : null;
            String time = timeCombo.getValue();

            if (barber == null || service == null || date == null || time == null) {
                showAlert("Ошибка", "Заполните все поля");
                return;
            }

            String dateFormatted = date.replace("-", ".");
            boolean available = AppointmentService.getInstance().isTimeSlotAvailable(
                    barber.getId(), dateFormatted, time, service.getDuration());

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
        grid.add(new Label("Мастер:"), 0, 0);
        grid.add(barberCombo, 1, 0);
        grid.add(new Label("Услуга:"), 0, 1);
        grid.add(serviceCombo, 1, 1);
        grid.add(new Label("Дата:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Время:"), 0, 3);
        grid.add(timeCombo, 1, 3);

        booking.getChildren().addAll(title, grid, bookBtn);
        contentArea.getChildren().add(booking);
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
            comment.setStyle("-fx-text-fill: #2c2c2c;");
            comment.setWrapText(true);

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

        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(new Label(currentUser.getFullName()), 1, 0);
        grid.add(new Label("Телефон:"), 0, 1);
        grid.add(new Label(currentUser.getPhone()), 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(new Label(currentUser.getEmail()), 1, 2);
        grid.add(new Label("Роль:"), 0, 3);
        grid.add(new Label(currentUser.getRoleDisplayName()), 1, 3);

        profile.getChildren().addAll(title, grid);
        contentArea.getChildren().add(profile);
    }

    private void showMyAppointments() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));

        Label title = new Label("Мои записи");
        title.getStyleClass().add("label-title");

        ListView<VBox> list = new ListView<>();

        for (Appointment a : AppointmentService.getInstance().getAppointmentsByBarber(currentUser.getId(), null)) {
            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label client = new Label("Клиент: " + a.getClientId());
            client.setStyle("-fx-font-size: 14px; -fx-text-fill: #2c2c2c;");

            Label date = new Label("Дата: " + a.getAppointmentDate());
            date.setStyle("-fx-text-fill: #5a5a5a;");

            Label status = new Label("Статус: " + a.getStatus());
            String statusClass = a.getStatus().equals("ожидает") ? "status-waiting" :
                    a.getStatus().equals("завершена") ? "status-completed" :
                    a.getStatus().equals("отменена") ? "status-cancelled" : "status-paid";
            status.getStyleClass().add(statusClass);

            if (a.getStatus().equals("ожидает")) {
                HBox actions = new HBox(10);

                Button completeBtn = new Button("Завершить");
                completeBtn.getStyleClass().add("button-success");
                completeBtn.setOnAction(e -> {
                    AppointmentService.getInstance().updateStatus(a.getId(), "завершена", null);
                    showAlert("Успешно", "Запись завершена");
                    contentArea.getChildren().clear();
                    showMyAppointments();
                });

                Button cancelBtn = new Button("Отменить");
                cancelBtn.getStyleClass().add("button-danger");
                cancelBtn.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Отмена записи");
                    dialog.setHeaderText("Укажите причину отмены");
                    dialog.showAndWait().ifPresent(reason -> {
                        AppointmentService.getInstance().updateStatus(a.getId(), "отменена", reason);
                        showAlert("Отменено", "Запись отменена");
                        contentArea.getChildren().clear();
                        showMyAppointments();
                    });
                });

                actions.getChildren().addAll(completeBtn, cancelBtn);
                card.getChildren().add(actions);
            }

            card.getChildren().addAll(client, date, status);
            list.getItems().add(card);
        }

        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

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

        ListView<VBox> list = new ListView<>();

        for (Appointment a : AppointmentService.getInstance().getAppointmentsByBarber(currentUser.getId(), null)) {
            if (!a.getStatus().equals("завершена")) continue;

            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.getStyleClass().add("card");

            Label client = new Label("Клиент: " + a.getClientId());
            client.setStyle("-fx-text-fill: #2c2c2c;");

            Service service = DataStorage.getInstance().findService(a.getServiceId());
            Label amount = new Label("Сумма: " + (service != null ? service.getPrice() : 0) + " руб.");
            amount.getStyleClass().add("price-large");

            ComboBox<String> methodCombo = new ComboBox<>();
            methodCombo.getItems().addAll("Наличные", "Карта", "QR-код");
            methodCombo.setValue("Наличные");

            Button payBtn = new Button("Оплатить");
            payBtn.getStyleClass().add("button-primary");
            payBtn.setOnAction(e -> {
                double amount2 = service != null ? service.getPrice() : 0;
                Payment payment = new Payment(
                        "P" + System.currentTimeMillis(),
                        a.getId(),
                        amount2,
                        methodCombo.getValue(),
                        java.time.LocalDateTime.now().format(
                                java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                );
                DataStorage.getInstance().addPayment(payment);
                AppointmentService.getInstance().updateStatus(a.getId(), "оплачена", null);
                showAlert("Успешно!", "Оплата принята");
                contentArea.getChildren().clear();
                showPayments();
            });

            card.getChildren().addAll(client, amount, methodCombo, payBtn);
            list.getItems().add(card);
        }

        view.getChildren().addAll(title, list);
        contentArea.getChildren().add(view);
    }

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

            Button deleteBtn = new Button("Удалить");
            deleteBtn.getStyleClass().add("button-danger");
            deleteBtn.setOnAction(e -> {
                DataStorage.getInstance().removeService(s);
                showAlert("Удалено", "Услуга удалена");
                contentArea.getChildren().clear();
                showServiceManagement();
            });

            card.getChildren().addAll(name, info, deleteBtn);
            list.getItems().add(card);
        }

        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addServiceDialog() {
        Dialog<Service> dialog = new Dialog<>();
        dialog.setTitle("Добавление услуги");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField descField = new TextField();
        TextField priceField = new TextField();
        TextField durationField = new TextField();
        ComboBox<String> catCombo = new ComboBox<>();
        catCombo.getItems().addAll("Стрижка", "Борода", "Комплекс", "Уход");

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Описание:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Цена:"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Длительность (мин):"), 0, 3);
        grid.add(durationField, 1, 3);
        grid.add(new Label("Категория:"), 0, 4);
        grid.add(catCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Service service = new Service(
                            "S" + System.currentTimeMillis(),
                            nameField.getText().trim(),
                            descField.getText().trim(),
                            Double.parseDouble(priceField.getText().trim()),
                            Integer.parseInt(durationField.getText().trim()),
                            catCombo.getValue()
                    );
                    DataStorage.getInstance().addService(service);
                    return service;
                } catch (NumberFormatException ex) {
                    showAlert("Ошибка", "Цена и длительность должны быть числами");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait();
        contentArea.getChildren().clear();
        showServiceManagement();
    }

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

            Button deleteBtn = new Button("Удалить");
            deleteBtn.getStyleClass().add("button-danger");
            deleteBtn.setOnAction(e -> {
                DataStorage.getInstance().removeBarber(b);
                showAlert("Удалено", "Мастер удалён");
                contentArea.getChildren().clear();
                showBarberManagement();
            });

            card.getChildren().addAll(name, info, rating, deleteBtn);
            list.getItems().add(card);
        }

        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addBarberDialog() {
        Dialog<Barber> dialog = new Dialog<>();
        dialog.setTitle("Добавление мастера");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField specField = new TextField();
        TextField phoneField = new TextField();

        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Специализация:"), 0, 1);
        grid.add(specField, 1, 1);
        grid.add(new Label("Телефон:"), 0, 2);
        grid.add(phoneField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Barber barber = new Barber(
                        "B" + System.currentTimeMillis(),
                        nameField.getText().trim(),
                        specField.getText().trim(),
                        phoneField.getText().trim(),
                        java.time.LocalDate.now().toString(),
                        0.0
                );
                DataStorage.getInstance().addBarber(barber);
                return barber;
            }
            return null;
        });

        dialog.showAndWait();
        contentArea.getChildren().clear();
        showBarberManagement();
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

            if (!u.getLogin().equals(currentUser.getLogin())) {
                Button deleteBtn = new Button("Удалить");
                deleteBtn.getStyleClass().add("button-danger");
                deleteBtn.setOnAction(e -> {
                    AuthService.getInstance().deleteUser(u.getLogin());
                    showAlert("Удалено", "Пользователь удалён");
                    contentArea.getChildren().clear();
                    showUserManagement();
                });
                card.getChildren().add(deleteBtn);
            }

            card.getChildren().addAll(name, info);
            list.getItems().add(card);
        }

        view.getChildren().addAll(title, addBtn, list);
        contentArea.getChildren().add(view);
    }

    private void addUserDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Добавление пользователя");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField loginField = new TextField();
        PasswordField passField = new PasswordField();
        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("client", "barber", "owner");
        roleCombo.setValue("client");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(loginField, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1);
        grid.add(passField, 1, 1);
        grid.add(new Label("ФИО:"), 0, 2);
        grid.add(nameField, 1, 2);
        grid.add(new Label("Телефон:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Email:"), 0, 4);
        grid.add(emailField, 1, 4);
        grid.add(new Label("Роль:"), 0, 5);
        grid.add(roleCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                User user = new User(
                        loginField.getText().trim(),
                        passField.getText().trim(),
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        roleCombo.getValue()
                );
                AuthService.getInstance().register(user);
                return user;
            }
            return null;
        });

        dialog.showAndWait();
        contentArea.getChildren().clear();
        showUserManagement();
    }

    private void showStatistics() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));

        Label title = new Label("Статистика");
        title.getStyleClass().add("label-title");

        double revenue = DataStorage.getInstance().getTotalRevenue();
        Label revenueLabel = new Label("Общая выручка: " + revenue + " руб.");
        revenueLabel.getStyleClass().add("price-large");

        int appointmentsCount = AppointmentService.getInstance().getAllAppointments().size();
        Label appointmentsLabel = new Label("Всего записей: " + appointmentsCount);
        appointmentsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c2c2c;");

        int clientsCount = DataStorage.getInstance().getClients().size();
        Label clientsLabel = new Label("Всего клиентов: " + clientsCount);
        clientsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c2c2c;");

        view.getChildren().addAll(title, revenueLabel, appointmentsLabel, clientsLabel);
        contentArea.getChildren().add(view);
    }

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