package com.dentalclinic.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PaymentDialogController {

    @FXML private Label lblServicePrice;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;

    private boolean paymentSuccessful = false;

    public void setPrice(double price) {
        lblServicePrice.setText(String.format("Сумма к оплате: %.0f ₽", price));
    }
    @FXML
    public void initialize() {
        // 1. Форматтер для expiryField (ММ/ГГ)
        expiryField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {

            if (change.isDeleted()) {
                return change;
            }

            String newText = change.getControlNewText();

            if (newText.length() > 5) {
                return null;
            }

            if (change.getControlText().length() == 1 && change.getAnchor() == 2 && !newText.contains("/")) {
                change.setText(change.getText() + "/");
                change.setCaretPosition(change.getAnchor() + 1);
            }

            return change;
        }));

        cardNumberField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            if (change.isDeleted()) return change;
            if (change.getControlNewText().matches("\\d{0,16}")) {
                return change;
            }
            return null;
        }));
    }
    @FXML
    private void handlePay() {
        String card = cardNumberField.getText().trim().replaceAll("\\s+", "");
        String expiry = expiryField.getText().trim();
        String cvv = cvvField.getText().trim();

        if (card.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
            showError("Ошибка оплаты", "Заполните все поля карты!");
            return;
        }

        if (card.length() < 16 || !card.matches("\\d+")) {
            showError("Ошибка оплаты", "Неверный формат номера карты (должно быть 16 цифр)!");
            return;
        }

        if (cvv.length() != 3 || !cvv.matches("\\d+")) {
            showError("Ошибка оплаты", "Неверный код CVC/CVV (должно быть 3 цифры)!");
            return;
        }

        paymentSuccessful = true;
        closeWindow();
    }

    @FXML
    private void handleCancel() {
        paymentSuccessful = false;
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cardNumberField.getScene().getWindow();
        stage.close();
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}