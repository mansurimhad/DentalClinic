package com.dentalclinic.controllers;

import com.dentalclinic.dao.ClinicDAO;
import com.dentalclinic.models.ReviewItem;
import com.dentalclinic.models.ServiceItem;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

public class ViewReviewsController {

    @FXML private Label serviceTitleLabel;
    @FXML private Label averageRatingLabel;
    @FXML private ListView<ReviewItem> reviewsListView;

    private final ClinicDAO clinicDAO = new ClinicDAO();

    public void loadReviewsData(ServiceItem service) {
        serviceTitleLabel.setText("Отзывы: " + service.getServiceName());

        double avg = clinicDAO.getAverageRating(service.getServiceID());
        if (avg > 0) {
            averageRatingLabel.setText(String.format("%.1f / 5", avg));
        } else {
            averageRatingLabel.setText("Нет оценок");
        }

        List<ReviewItem> reviews = clinicDAO.getReviewsByService(service.getServiceID());
        reviewsListView.setItems(FXCollections.observableArrayList(reviews));

        if (reviews.isEmpty()) {
            reviewsListView.setPlaceholder(new Label("Об этой услуге пока никто не оставил отзывов."));
        }
    }

    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}