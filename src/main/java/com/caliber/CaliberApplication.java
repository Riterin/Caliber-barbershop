package com.caliber;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.caliber.services.*;
import com.caliber.models.*;

public class CaliberApplication extends Application {
    private Stage primaryStage;
    private Scene loginScene;
    private Scene mainScene;
    private MainController mainController;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Caliber - Барбер-шоп");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);

        DataStorage.getInstance().loadAll();

        loginScene = createLoginScene();
        mainController = new MainController(this);
        mainScene = mainController.getScene();

        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    public void switchToMain() {
        primaryStage.setScene(mainScene);
    }

    public void switchToLogin() {
        primaryStage.setScene(loginScene);
    }

    private Scene createLoginScene() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.getStyleClass().add("panel-main");

        Label title = new Label("CALIBER");
        title.getStyleClass().add("welcome-title");

        Label subtitle = new Label("Барбер-шоп");
        subtitle.getStyleClass().add("welcome-subtitle");

        VBox form = new VBox(12);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(350);

        TextField loginField = new TextField();
        loginField.setPromptText("Логин");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        Button loginBtn = new Button("Войти");
        loginBtn.getStyleClass().add("button-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Button registerBtn = new Button("Регистрация");
        registerBtn.getStyleClass().add("button-secondary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> {
            String login = loginField.getText().trim();
            String password = passwordField.getText().trim();
            User user = AuthService.getInstance().authenticate(login, password);
            if (user != null) {
                mainController.setCurrentUser(user);
                switchToMain();
                loginField.clear();
                passwordField.clear();
                errorLabel.setText("");
            } else {
                errorLabel.setText("Неверный логин или пароль");
            }
        });

        registerBtn.setOnAction(e -> showRegisterDialog());

        form.getChildren().addAll(loginField, passwordField, errorLabel, loginBtn, registerBtn);
        root.getChildren().addAll(title, subtitle, form);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/com/caliber/styles.css").toExternalForm());
        return scene;
    }

    private void showRegisterDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Регистрация");
        dialog.setHeaderText("Создание новой учётной записи");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField loginField = new TextField();
        loginField.setPromptText("Логин");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Пароль");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Подтверждение пароля");
        TextField nameField = new TextField();
        nameField.setPromptText("ФИО");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(loginField, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1);
        grid.add(passField, 1, 1);
        grid.add(new Label("Подтверждение:"), 0, 2);
        grid.add(confirmField, 1, 2);
        grid.add(new Label("ФИО:"), 0, 3);
        grid.add(nameField, 1, 3);
        grid.add(new Label("Телефон:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(emailField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        ButtonType registerButton = new ButtonType("Зарегистрироваться", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButton, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == registerButton) {
                String login = loginField.getText().trim();
                String password = passField.getText().trim();
                String confirm = confirmField.getText().trim();
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();

                if (login.isEmpty() || password.isEmpty() || name.isEmpty()) {
                    showAlert("Ошибка", "Все поля обязательны для заполнения");
                    return null;
                }
                if (!password.equals(confirm)) {
                    showAlert("Ошибка", "Пароли не совпадают");
                    return null;
                }

                User user = new User(login, password, name, phone, email, "client");
                if (AuthService.getInstance().register(user)) {
                    showAlert("Успешно", "Регистрация прошла успешно!");
                    return user;
                } else {
                    showAlert("Ошибка", "Пользователь с таким логином уже существует");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStyleClass().add("dialog-pane");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}