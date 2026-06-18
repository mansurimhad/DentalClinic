package com.dentalclinic.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class BookingDialogController {

    @FXML private RadioButton todayRadio;
    @FXML private RadioButton planRadio;

    private boolean confirmed = false;
    private LocalDateTime selectedDateTime;
    private LocalDate generatedPlanDate;

    @FXML
    public void initialize() {

        int randomDays = ThreadLocalRandom.current().nextInt(3, 15);
        generatedPlanDate = LocalDate.now().plusDays(randomDays);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String formattedDate = generatedPlanDate.format(formatter);

        planRadio.setText("Плановая запись (Доступно: " + formattedDate + ")");
    }

    @FXML
    private void handleBook() {
        confirmed = true;

        if (todayRadio.isSelected()) {

            selectedDateTime = LocalDateTime.now();
        } else if (planRadio.isSelected()) {

            selectedDateTime = generatedPlanDate.atTime(LocalTime.now().withSecond(0).withNano(0));
        }

        closeWindow();
    }

    @FXML
    private void handleCancel() {
        confirmed = false;
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) todayRadio.getScene().getWindow();
        stage.close();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public LocalDateTime getSelectedDateTime() {
        return selectedDateTime;
    }
}