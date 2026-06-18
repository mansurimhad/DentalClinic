package com.dentalclinic.controllers;

import com.dentalclinic.service.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML private TextField birthDateField;

    @FXML private Label messageLabel;

    private final UserService userService = new UserService();

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private void handleRegister(ActionEvent event) {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String birthDateStr = birthDateField.getText().trim();
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || birthDateStr.isEmpty()) {
            messageLabel.setText("Ошибка: Заполните все поля формы!");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        LocalDate birthDate = null;
        try {
            birthDate = LocalDate.parse(birthDateStr, dateFormatter);
        } catch (DateTimeParseException e) {
            messageLabel.setText("Ошибка: Неверный формат даты! Используйте ДД.ММ.ГГГГ");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (password.length() < 8) {
            messageLabel.setText("Ошибка: Пароль должен быть не менее 8 символов!");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }


        boolean success = userService.register(fullName, email, password, birthDate.toString());

        if (success) {
            messageLabel.setText("Регистрация успешна! Теперь можно войти.");
            messageLabel.setStyle("-fx-text-fill: green;");

            fullNameField.clear();
            emailField.clear();
            passwordField.clear();
            birthDateField.clear();
        } else {
            messageLabel.setText("Ошибка: Аккаунт с таким Email уже существует.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            Scene loginScene = new Scene(loader.load());
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(loginScene);
            window.setTitle("Dental Clinic - Авторизация");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}