package com.wondrousframe6.convalescent_center_client.controller;

import com.wondrousframe6.convalescent_center_client.service.AuthService;
import com.wondrousframe6.convalescent_center_client.view.LoginApp;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;

    private Stage loginStage;
    private final AuthService authService = new AuthService();

    public void setLoginStage(Stage stage) {
        this.loginStage = stage;
    }

    @FXML
    private void handleLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();

        if (login == null || login.trim().isEmpty()) {
            showAlert("Ошибка", "Введите логин.");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            showAlert("Ошибка", "Введите пароль.");
            return;
        }

        try {
            AuthService.LoginResponse loginResp = authService.login(login, password);

            if (loginResp != null) { // Успешная аутентификация
                // Token и Role уже сохранены в AuthState в authService.login
                String role = loginResp.getRole();
                System.out.println("Logged in as: " + login + " with role: " + role);

                // Закрываем окно входа
                loginStage.close();

                // Открываем главное окно
                LoginApp.showMainApp();
            } else {
                // Сервер вернул 401 или токен null
                showAlert("Ошибка", "Неверный логин или пароль.");
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось подключиться к серверу: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}