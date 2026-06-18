package com.dentalclinic.controllers;
import javafx.geometry.Insets;
import com.dentalclinic.dao.ClinicDAO;
import com.dentalclinic.models.Category;
import com.dentalclinic.models.DoctorRatingItem;
import com.dentalclinic.models.ServiceItem;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class UserController {

    @FXML private TabPane mainTabPane;
    @FXML private Tab servicesTab;
    @FXML private Tab doctorsTab;
    @FXML private Button btnDoctorsNav;

    @FXML private TextField searchField;
    @FXML private ComboBox<Category> categoryComboBox;

    @FXML private TilePane servicesTilePane; // Плитки услуг
    @FXML private TilePane doctorsTilePane;  // Плитки врачей

    private final ClinicDAO clinicDAO = new ClinicDAO();
    private List<ServiceItem> allServices = new ArrayList<>();

    @FXML
    public void initialize() {

        categoryComboBox.setItems(FXCollections.observableArrayList(clinicDAO.getAllCategories()));

        allServices = clinicDAO.getAllServices();

        renderServices(allServices);

        loadDoctorsCards();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        categoryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> filterData());

    }

    private void loadDoctorsCards() {
        doctorsTilePane.getChildren().clear();
        for (DoctorRatingItem doc : clinicDAO.getDoctorRatingsFromView()) {
            doctorsTilePane.getChildren().add(createDoctorCard(doc));
        }
    }

    private VBox createDoctorCard(DoctorRatingItem doctor) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; " +
                "-fx-padding: 15px; " +
                "-fx-background-radius: 8px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4); " +
                "-fx-pref-width: 260px; " +
                "-fx-alignment: center; " +
                "-fx-cursor: hand;");

        Label tagLabel = new Label("СПЕЦИАЛИСТ КЛИНИКИ");
        tagLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #3B82F6; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Label nameLabel = new Label(doctor.getFullName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-wrap-text: true; -fx-text-alignment: center;");

        Label ratingLabel = new Label("⭐ " + doctor.getRating());
        ratingLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D97706; " +
                "-fx-background-color: #FEF3C7; -fx-padding: 3px 8px; -fx-background-radius: 5px;");

        card.getChildren().addAll(tagLabel, nameLabel, ratingLabel);

        card.setOnMouseClicked(event -> showDoctorDetails(doctor));

        return card;
    }

    private void showDoctorDetails(DoctorRatingItem doctor) {

        StringBuilder профильВрача = new StringBuilder();
        StringBuilder отзывыВрача = new StringBuilder();

        int отзывыКоличество = 0;

        for (ServiceItem service : allServices) {
            if (service.getDoctorName().equalsIgnoreCase(doctor.getFullName())) {

                if (профильВрача.indexOf(service.getServiceName()) == -1) {
                    профильВрача.append("• ").append(service.getServiceName()).append("\n");
                }

                if (service.getReviewsCount() > 0) {
                    отзывыКоличество += service.getReviewsCount();
                }
            }
        }

        if (профильВрача.length() == 0) {
            профильВрача.append("Консультации, общая диагностика и составление планов лечения.");
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Информация о специалисте");
        dialog.setHeaderText(doctor.getFullName());

        ButtonType closeButton = new ButtonType("Закрыть", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        VBox content = new VBox(12);
        content.setPrefWidth(450);
        content.setStyle("-fx-padding: 10px;");

        Label lblSpecializationTitle = new Label("С какими направлениями и болезнями работает:");
        lblSpecializationTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        TextArea txtSpecialization = new TextArea(профильВрача.toString());
        txtSpecialization.setEditable(false);
        txtSpecialization.setWrapText(true);
        txtSpecialization.setPrefHeight(100);

        Label lblReviewsTitle = new Label("Статистика отзывов пациентов:");
        lblReviewsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        String infoReviews = "Общий рейтинг доктора: ⭐ " + doctor.getRating() + "\n" +
                "Всего успешно оцененных услуг: " + отзывыКоличество + " шт.\n\n" +
                "Чтобы прочитать текстовые отзывы по конкретным процедурам данного врача, " +
                "нажмите на золотую звездочку нужной услуги в главном каталоге.";

        Label lblReviewsInfo = new Label(infoReviews);
        lblReviewsInfo.setWrapText(true);
        lblReviewsInfo.setStyle("-fx-text-fill: #475569; -fx-background-color: #F8FAFC; -fx-padding: 10px; -fx-background-radius: 5px;");

        content.getChildren().addAll(lblSpecializationTitle, txtSpecialization, lblReviewsTitle, lblReviewsInfo);
        dialog.getDialogPane().setContent(content);

        dialog.showAndWait();
    }

    private void renderServices(List<ServiceItem> services) {
        servicesTilePane.getChildren().clear();

        for (ServiceItem item : services) {
            VBox card = new VBox(8);
            card.getStyleClass().add("service-card");

            card.setPrefWidth(280);

            javafx.scene.image.ImageView serviceImageView = new javafx.scene.image.ImageView();
            try {
                String imagePath = "/images/" + item.getImageName();
                javafx.scene.image.Image img = new javafx.scene.image.Image(getClass().getResourceAsStream(imagePath));
                serviceImageView.setImage(img);
            } catch (Exception e) {

                try {
                    javafx.scene.image.Image defaultImg = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/default.png"));
                    serviceImageView.setImage(defaultImg);
                } catch (Exception ex) {
                    System.out.println("Дефолтная картинка /images/default.png тоже не найдена!");
                }
            }

            serviceImageView.setFitWidth(264);
            serviceImageView.setFitHeight(140);
            serviceImageView.setPreserveRatio(true);
            serviceImageView.setSmooth(true);

            HBox headerRow = new HBox();
            headerRow.setAlignment(Pos.CENTER_LEFT);

            Label lblCategory = new Label(item.getCategoryName().toUpperCase());
            lblCategory.getStyleClass().add("card-category");

            Region headerSpacer = new Region();
            HBox.setHgrow(headerSpacer, Priority.ALWAYS);

            String ratingText = "★ 0.0 (0)";
            if (item.getReviewsCount() > 0) {
                ratingText = String.format("★ %.1f (%d)", item.getAverageRating(), item.getReviewsCount());
            }

            Label lblRating = new Label(ratingText);
            lblRating.setStyle("-fx-text-fill: #F59E0B; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13px;");

            lblRating.setOnMouseClicked(event -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ViewReviewsView.fxml"));
                    javafx.scene.Parent root = loader.load();

                    ViewReviewsController controller = loader.getController();
                    controller.loadReviewsData(item);

                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Отзывы пациентов");
                    stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                    stage.show();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            headerRow.getChildren().addAll(lblCategory, headerSpacer, lblRating);

            Label lblName = new Label(item.getServiceName());
            lblName.getStyleClass().add("card-title");
            lblName.setWrapText(true);

            Label lblDoctor = new Label("Врач: " + item.getDoctorName());
            lblDoctor.getStyleClass().add("card-doctor");
            lblDoctor.setWrapText(true);

            Label lblDesc = new Label(item.getDescription());
            lblDesc.getStyleClass().add("card-description");
            lblDesc.setWrapText(true);
            VBox.setVgrow(lblDesc, Priority.ALWAYS);

            HBox footer = new HBox();
            footer.setAlignment(Pos.CENTER_LEFT);

            Label lblPrice = new Label(String.format("%.0f ₽", item.getPrice()));
            lblPrice.getStyleClass().add("card-price");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnBook = new Button("Запись");
            btnBook.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

            btnBook.setOnAction(e -> {
                com.dentalclinic.models.User currentUser = com.dentalclinic.utils.UserSession.getInstance().getLoggedInUser();
                if (currentUser == null) return;

                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/BookingDialogView.fxml"));
                    javafx.scene.Parent root = loader.load();

                    BookingDialogController dialogController = loader.getController();
                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Дата приема");
                    stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                    stage.showAndWait();

                    if (dialogController.isConfirmed()) {

                        java.time.LocalDateTime chosenDate = dialogController.getSelectedDateTime();

                        boolean success = clinicDAO.bookAppointment(currentUser.getUserID(), item.getServiceID(), chosenDate);

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Запись на прием");

                        if (success) {
                            alert.setAlertType(Alert.AlertType.INFORMATION);
                            alert.setHeaderText("Успешная запись!");
                            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy в HH:mm");
                            alert.setContentText("Вы успешно записаны на: \"" + item.getServiceName() + "\"\nДата: " + chosenDate.format(formatter));
                        } else {

                            alert.setAlertType(Alert.AlertType.WARNING);
                            alert.setHeaderText("Запись невозможна");
                            alert.setContentText("Вы уже забронированы на услугу \"" + item.getServiceName() + "\" и ожидаете приема.\n\nПовторная запись на одну и ту же процедуру до завершения текущей запрещена.");
                        }

                        alert.showAndWait();

                        allServices = clinicDAO.getAllServices();
                        filterData();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                renderServices(clinicDAO.getAllServices());
            });

            footer.getChildren().addAll(lblPrice, spacer, btnBook);

            card.getChildren().addAll(serviceImageView, headerRow, lblName, lblDoctor, lblDesc, footer);
            servicesTilePane.getChildren().add(card);
        }
    }

    private void filterData() {
        String searchText = searchField.getText().toLowerCase().trim();
        Category selectedCategory = categoryComboBox.getValue();

        List<ServiceItem> filteredList = new ArrayList<>();

        for (ServiceItem item : allServices) {
            boolean matchesSearch = searchText.isEmpty() || item.getServiceName().toLowerCase().contains(searchText);
            boolean matchesCategory = selectedCategory == null || item.getCategoryName().equals(selectedCategory.getCategoryName());

            if (matchesSearch && matchesCategory) {
                filteredList.add(item);
            }
        }
        renderServices(filteredList);
    }

    @FXML
    private void handleResetFilter(ActionEvent event) {
        searchField.clear();
        categoryComboBox.setValue(null);
    }

    @FXML
    private void handleOpenProfile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProfileView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.setTitle("Dental Clinic - Личный кабинет");
            window.centerOnScreen();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            com.dentalclinic.utils.UserSession.getInstance().cleanUserSession();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.setTitle("Dental Clinic - Авторизация");
            window.centerOnScreen();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleShowDoctorsTab(ActionEvent event) {
        mainTabPane.getSelectionModel().select(doctorsTab);
        loadDoctorsCards();
    }

    @FXML
    private void handleShowServicesTab(ActionEvent event) {
        mainTabPane.getSelectionModel().select(servicesTab);
    }
}