package com.wondrousframe6.convalescent_center_client.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import com.wondrousframe6.convalescent_center_client.controller.LoginController;

public class LoginApp extends Application {
    public static Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws Exception {
        LoginApp.primaryStage = primaryStage;
        LoginApp.primaryStage.setTitle("Реабилитационный центр - Вход"); // Устанавливаем заголовок

        showLoginView();
    }

    // Метод для открытия окна авторизации
    public static void showLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // Убедитесь, что путь к FXML-файлу правильный
            loader.setLocation(LoginApp.class.getResource("/fxml/login-view.fxml"));
            BorderPane loginPage = loader.load();

            Scene scene = new Scene(loginPage);
            primaryStage.setScene(scene); // Устанавливаем сцену с окном входа
            primaryStage.show(); // Показываем окно

            // (Опционально) Передаём Stage в LoginController
             LoginController controller = loader.getController();
             controller.setLoginStage(primaryStage); // Если LoginController имеет такой метод

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    // Метод для открытия главного окна (после авторизации)
    public static void showMainApp() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(LoginApp.class.getResource("/fxml/main-view.fxml"));
            BorderPane mainPage = loader.load();

            Scene scene = new Scene(mainPage);
            primaryStage.setScene(scene); // Заменяем сцену на главное окно
            primaryStage.setTitle("Реабилитационный центр - Главная"); // Меняем заголовок
            primaryStage.show(); // Показываем (окно уже открыто, но сцену поменяли)

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}