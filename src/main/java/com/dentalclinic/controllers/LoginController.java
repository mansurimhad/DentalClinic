package com.dentalclinic.controllers;

import com.dentalclinic.dao.UserDAO;
import com.dentalclinic.models.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Пожалуйста, заполните все поля.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            messageLabel.setText("Неверный формат Email! Ожидается: пример@домен.ru/.com");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (!"admin@clinic.ru".equals(email) && password.length() < 8) {
            messageLabel.setText("Ошибка: Пароль должен содержать минимум 8 символов!");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if ("admin@clinic.ru".equals(email)) {
            try (java.sql.Connection conn = com.dentalclinic.utils.DatabaseConnection.getConnection();
                 java.sql.PreparedStatement checkStmt = conn.prepareStatement("SELECT COUNT(*) FROM Users WHERE email = 'admin@clinic.ru'")) {

                java.sql.ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    System.out.println(">>> [Генератор] Админ не найден. Создаем через Java...");
                    String perfectHash = org.mindrot.jbcrypt.BCrypt.hashpw("admin123", org.mindrot.jbcrypt.BCrypt.gensalt());

                    try (java.sql.PreparedStatement insertStmt = conn.prepareStatement(
                            "INSERT INTO Users (FullName, Email, PasswordHash, BirthDate, Role, IsBlocked) VALUES (?, ?, ?, ?, ?, ?)")) {
                        insertStmt.setString(1, "Администратор");
                        insertStmt.setString(2, "admin@clinic.ru");
                        insertStmt.setString(3, perfectHash);
                        insertStmt.setDate(4, java.sql.Date.valueOf("1990-01-01"));
                        insertStmt.setString(5, "Admin");
                        insertStmt.setBoolean(6, false);
                        insertStmt.executeUpdate();
                        System.out.println(">>> [Генератор] Идеальный хэш успешно записан в PostgreSQL!");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        User user = userDAO.login(email, password);

        if (user != null) {

            if (user.isBlocked()) {
                messageLabel.setText("Доступ ограничен: ваш аккаунт заблокирован!");
                messageLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
                return;
            }

            com.dentalclinic.utils.UserSession.getInstance().setLoggedInUser(user);
            try {
                String fxmlPath;
                String windowTitle;

                if ("Admin".equalsIgnoreCase(user.getRole())) {
                    fxmlPath = "/AdminView.fxml";
                    windowTitle = "Dental Clinic - Панель администратора";
                } else {
                    fxmlPath = "/UserView.fxml";
                    windowTitle = "Dental Clinic - Каталог услуг";
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                Scene scene = new Scene(loader.load());

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle(windowTitle);
                stage.centerOnScreen();

            } catch (Exception e) {
                e.printStackTrace();
                messageLabel.setText("Ошибка при загрузке главного окна.");
                messageLabel.setStyle("-fx-text-fill: red;");
            }
        } else {
            messageLabel.setText("Неверный email или пароль.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleShowRegister(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/RegisterView.fxml"));
            Scene registerScene = new Scene(loader.load());

            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(registerScene);
            window.setTitle("Dental Clinic - Регистрация");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка при открытии окна регистрации.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
}