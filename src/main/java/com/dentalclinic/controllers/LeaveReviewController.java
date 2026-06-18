package com.dentalclinic.controllers;

import com.dentalclinic.dao.ClinicDAO;
import com.dentalclinic.models.AppointmentItem;
import com.dentalclinic.utils.UserSession;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class LeaveReviewController {

    @FXML private Label serviceNameLabel;
    @FXML private ComboBox<Integer> ratingComboBox;
    @FXML private TextArea commentTextArea;

    private final ClinicDAO clinicDAO = new ClinicDAO();
    private AppointmentItem currentAppointment;

    @FXML
    public void initialize() {
        ratingComboBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        ratingComboBox.setValue(5); // По умолчанию 5 звезд
    }

    public void setAppointmentData(AppointmentItem appointment) {
        this.currentAppointment = appointment;
        serviceNameLabel.setText("Услуга: " + appointment.getServiceName());
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        int rating = ratingComboBox.getValue();
        String comment = commentTextArea.getText().trim();
        int userId = UserSession.getInstance().getLoggedInUser().getUserID();
        int serviceId = currentAppointment.getServiceID();

        boolean success = clinicDAO.saveReview(userId, serviceId, rating, comment);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (success) {
            alert.setTitle("Успех");
            alert.setHeaderText(null);
            alert.setContentText("Спасибо! Ваш отзыв успешно сохранен.");
            alert.showAndWait();
            handleCancel(event);
        } else {
            alert.setAlertType(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Не удалось сохранить отзыв. Возможно, вы уже оставляли его.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}