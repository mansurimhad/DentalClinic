package com.dentalclinic.controllers;

import com.dentalclinic.dao.ClinicDAO;
import com.dentalclinic.models.AdminAppointmentItem;
import com.dentalclinic.models.DoctorRatingItem;
import com.dentalclinic.models.ServiceItem;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class AdminController {
    @FXML private TableView<com.dentalclinic.models.Doctor> doctorsCrudTable;
    @FXML private TableColumn<com.dentalclinic.models.Doctor, Integer> colDocId;
    @FXML private TableColumn<com.dentalclinic.models.Doctor, String> colDocName;
    @FXML private TableColumn<com.dentalclinic.models.Doctor, String> colDocSpecialization;
    @FXML private TableColumn<com.dentalclinic.models.Doctor, Integer> colDocExperience;

    @FXML private TableView<com.dentalclinic.models.Category> categoriesCrudTable;
    @FXML private TableColumn<com.dentalclinic.models.Category, Integer> colCatId;
    @FXML private TableColumn<com.dentalclinic.models.Category, String> colCatName;

    @FXML private TableView<com.dentalclinic.models.User> usersTableView;
    @FXML private TableColumn<com.dentalclinic.models.User, Integer> colUserId;
    @FXML private TableColumn<com.dentalclinic.models.User, String> colUserFullName;
    @FXML private TableColumn<com.dentalclinic.models.User, String> colUserEmail;
    @FXML private TableColumn<com.dentalclinic.models.User, java.time.LocalDate> colUserBirthDate;
    @FXML private TableColumn<com.dentalclinic.models.User, String> colUserStatus;
    @FXML private Button btnToggleBlock;

    @FXML private TextField txtCategoryName;
    @FXML private TextField txtDocName;
    @FXML private TextField txtDocSpecialization;
    @FXML private TextField txtDocExperience;
    @FXML private Button cancelButton;
    @FXML private Button btnOpenAddDoctorMode;
    @FXML private VBox vboxDoctorCard;
    @FXML private Label lblDocCardTitle;
    @FXML private ComboBox<String> comboDocSpecialization;
    @FXML private ComboBox<String> comboDocService;
    @FXML private Button btnSaveNewDoctor;
    @FXML private Button btnDeleteDoctor;
    @FXML private TableView<ServiceItem> servicesCrudTable;
    @FXML private TableColumn<ServiceItem, Integer> colCrudId;
    @FXML private TableColumn<ServiceItem, String> colCrudName;
    @FXML private TableColumn<ServiceItem, Double> colCrudPrice;
    @FXML private TableColumn<ServiceItem, String> colCrudCategory;
    @FXML private TableColumn<ServiceItem, String> colCrudDoctor;

    @FXML private TextField txtServiceName;
    @FXML private TextArea txtServiceDesc;
    @FXML private TextField txtServicePrice;
    @FXML private ComboBox<com.dentalclinic.models.Category> comboCategory;
    @FXML private ComboBox<com.dentalclinic.models.Doctor> comboDoctor;

    @FXML private ListView<AdminAppointmentItem> appointmentsListView;
    @FXML private TilePane doctorRatingTilePane;

    private final ClinicDAO clinicDAO = new ClinicDAO();
    private List<ServiceItem> allServices = new ArrayList<>();
    private com.dentalclinic.models.Doctor selectedDoctorForEdit;
    @FXML
    private void handleAddService(ActionEvent event) {
        if (isFormInvalid()) return;

        try {
            String name = txtServiceName.getText().trim();
            String desc = txtServiceDesc.getText().trim();
            double price = Double.parseDouble(txtServicePrice.getText().trim());
            int catId = comboCategory.getValue().getCategoryID();
            int docId = comboDoctor.getValue().getDoctorID();

            if (clinicDAO.addService(name, desc, price, catId, docId)) {
                showAlert("Успешно", "Новая услуга успешно добавлена в каталог!");
                loadAdminData();
                handleClearForm(null);
            } else {
                showAlert("Ошибка", "Не удалось добавить услугу в базу данных.");
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Цена должна быть числом!");
        }
    }

    @FXML
    private void handleUpdateService(ActionEvent event) {
        ServiceItem selected = servicesCrudTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите услугу в таблице для редактирования!");
            return;
        }
        if (isFormInvalid()) return;

        try {
            double price = Double.parseDouble(txtServicePrice.getText().trim());
            if (clinicDAO.updateService(
                    selected.getServiceID(),
                    txtServiceName.getText().trim(),
                    txtServiceDesc.getText().trim(),
                    price,
                    comboCategory.getValue().getCategoryID(),
                    comboDoctor.getValue().getDoctorID()
            )) {
                showAlert("Успешно", "Данные услуги обновлены!");
                loadAdminData();
                handleClearForm(null);
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Цена должна быть числом!");
        }
    }

    @FXML
    private void handleDeleteService(ActionEvent event) {
        ServiceItem selected = servicesCrudTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите услугу в таблице для удаления!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Вы уверены, что хотите безвозвратно удалить услугу: " + selected.getServiceName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                if (clinicDAO.deleteService(selected.getServiceID())) {
                    showAlert("Успешно", "Услуга удалена из системы.");
                    loadAdminData();
                    handleClearForm(null);
                } else {
                    showAlert("Ошибка", "Не удалось удалить. Возможно, на эту услугу уже есть активные записи пациентов.");
                }
            }
        });
    }

    @FXML
    private void handleClearForm(ActionEvent event) {
        txtServiceName.clear();
        txtServiceDesc.clear();
        txtServicePrice.clear();
        comboCategory.setValue(null);
        comboDoctor.setValue(null);
        servicesCrudTable.getSelectionModel().clearSelection();
    }

    private boolean isFormInvalid() {
        return txtServiceName.getText().trim().isEmpty() ||
                txtServicePrice.getText().trim().isEmpty() ||
                comboCategory.getValue() == null ||
                comboDoctor.getValue() == null;
    }

    @FXML
    public void initialize() {

        cancelButton.setDisable(true);

        comboDoctor.setConverter(new javafx.util.StringConverter<com.dentalclinic.models.Doctor>() {
            @Override
            public String toString(com.dentalclinic.models.Doctor doctor) {
                return doctor == null ? "" : doctor.getFullName();
            }
            @Override
            public com.dentalclinic.models.Doctor fromString(String string) {
                return null;
            }
        });

        comboCategory.setConverter(new javafx.util.StringConverter<com.dentalclinic.models.Category>() {
            @Override
            public String toString(com.dentalclinic.models.Category category) {
                return category == null ? "" : category.getCategoryName();
            }
            @Override
            public com.dentalclinic.models.Category fromString(String string) {
                return null;
            }
        });

        colCrudId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("serviceID"));
        colCrudName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("serviceName"));
        colCrudPrice.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("price"));
        colCrudCategory.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("categoryName"));
        colCrudDoctor.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("doctorName"));

        colUserId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("userID"));
        colUserFullName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("fullName"));
        colUserEmail.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));
        colUserBirthDate.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("birthDate"));
        colUserStatus.setCellValueFactory(cellData -> {
            boolean isBlocked = cellData.getValue().isBlocked();
            return new javafx.beans.property.SimpleStringProperty(isBlocked ? "🔴 Заблокирован" : "🟢 Активен");
        });

        colDocId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("doctorID"));
        colDocName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("fullName"));
        colDocSpecialization.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("specialization"));
        colDocExperience.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("experienceYears"));

        colCatId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("categoryID"));
        colCatName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("categoryName"));

        servicesCrudTable.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtServiceName.setText(newSelection.getServiceName());
                txtServiceDesc.setText(newSelection.getDescription());
                txtServicePrice.setText(String.valueOf(newSelection.getPrice()));

                for (com.dentalclinic.models.Category cat : comboCategory.getItems()) {
                    if (cat.getCategoryName().equalsIgnoreCase(newSelection.getCategoryName())) {
                        comboCategory.setValue(cat);
                        break;
                    }
                }
                for (com.dentalclinic.models.Doctor doc : comboDoctor.getItems()) {
                    if (doc.getFullName().equalsIgnoreCase(newSelection.getDoctorName())) {
                        comboDoctor.setValue(doc);
                        break;
                    }
                }
            }
        });

        categoriesCrudTable.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtCategoryName.setText(newSelection.getCategoryName());
            }
        });

        doctorsCrudTable.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedDoctorForEdit = newSelection;
                btnOpenAddDoctorMode.setDisable(true);
                vboxDoctorCard.setDisable(false);
                lblDocCardTitle.setText("Карточка сотрудника (Редактирование)");

                txtDocName.setText(newSelection.getFullName());
                comboDocSpecialization.setValue(newSelection.getSpecialization());
                txtDocExperience.setText(String.valueOf(newSelection.getExperienceYears()));
                java.util.List<String> doctorServices = allServices.stream()
                        .filter(s -> s.getDoctorName().equalsIgnoreCase(newSelection.getFullName()))
                        .map(ServiceItem::getServiceName)
                        .distinct()
                        .collect(java.util.stream.Collectors.toList());
                comboDocService.setItems(FXCollections.observableArrayList(doctorServices));
                if (!doctorServices.isEmpty()) {
                    comboDocService.getSelectionModel().selectFirst();
                } else {
                    comboDocService.setValue(null);
                }
                btnSaveNewDoctor.setDisable(false);
                btnDeleteDoctor.setDisable(false);
            } else {
                btnOpenAddDoctorMode.setDisable(false);
                vboxDoctorCard.setDisable(true);
                selectedDoctorForEdit = null;
            }
        });
        appointmentsListView.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (newSelection != null) {
                String status = newSelection.getStatus();
                boolean shouldBeDisabled = "Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status);
                cancelButton.setDisable(shouldBeDisabled);
            } else {
                cancelButton.setDisable(true);
            }
        });

        usersTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (newSelection.isBlocked()) {
                    btnToggleBlock.setText("Разблокировать");
                    btnToggleBlock.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    btnToggleBlock.setText("Заблокировать");
                    btnToggleBlock.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold;");
                }
            }
        });

        appointmentsListView.setCellFactory(param -> new ListCell<AdminAppointmentItem>() {
            @Override
            protected void updateItem(AdminAppointmentItem item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox card = new HBox(20);
                    card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(12, 20, 12, 20));
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 6px;");

                    Label lblId = new Label("#" + item.getAppointmentID());
                    lblId.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #64748B; " +
                            "-fx-background-color: #F1F5F9; -fx-padding: 5px 10px; -fx-background-radius: 15px;");
                    lblId.setPrefWidth(60);
                    lblId.setAlignment(Pos.CENTER);

                    VBox infoBox = new VBox(4);
                    Label lblPatientName = new Label(item.getPatientName());
                    lblPatientName.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

                    Label lblServiceName = new Label("Процедура: " + item.getServiceName());
                    lblServiceName.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");
                    infoBox.getChildren().addAll(lblPatientName, lblServiceName);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    VBox dateBox = new VBox(2);
                    dateBox.setAlignment(Pos.CENTER_RIGHT);
                    Label lblDateTitle = new Label("Дата и время:");
                    lblDateTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-text-transform: uppercase;");

                    Label lblDateValue = new Label(item.getAppointmentDate());
                    lblDateValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #334155;");
                    dateBox.getChildren().addAll(lblDateTitle, lblDateValue);

                    Label lblStatus = new Label();
                    lblStatus.setPrefWidth(110);
                    lblStatus.setAlignment(Pos.CENTER);

                    String status = item.getStatus();
                    if ("Pending".equalsIgnoreCase(status)) {
                        lblStatus.setText("В ожидании");
                        lblStatus.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #D97706; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    } else if ("Completed".equalsIgnoreCase(status)) {
                        lblStatus.setText("Завершен");
                        lblStatus.setStyle("-fx-background-color: #D1FAE5; -fx-text-fill: #065F46; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    } else if ("Cancelled".equalsIgnoreCase(status)) {
                        lblStatus.setText("Отменен");
                        lblStatus.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    } else {
                        lblStatus.setText(status);
                        lblStatus.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #334155; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    }

                    card.getChildren().addAll(lblId, infoBox, spacer, dateBox, lblStatus);
                    setGraphic(card);
                }
            }
        });

        loadAdminData();
        loadUsersData();
    }

    private void loadUsersData() {
        List<com.dentalclinic.models.User> users = clinicDAO.getAllUsers();
        usersTableView.setItems(javafx.collections.FXCollections.observableArrayList(users));
    }

    private void loadAdminData() {
        appointmentsListView.setItems(FXCollections.observableArrayList(clinicDAO.getAllAppointmentsForAdmin()));
        categoriesCrudTable.setItems(FXCollections.observableArrayList(clinicDAO.getAllCategories()));
        allServices = clinicDAO.getAllServices();

        renderDoctorCards();

        java.util.List<String> uniqueSpecs = clinicDAO.getAllDoctors().stream()
                .map(com.dentalclinic.models.Doctor::getSpecialization)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        comboDocSpecialization.setItems(FXCollections.observableArrayList(uniqueSpecs));

        java.util.List<String> serviceNames = allServices.stream()
                .map(ServiceItem::getServiceName)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        comboDocService.setItems(FXCollections.observableArrayList(serviceNames));
        appointmentsListView.getSelectionModel().clearSelection();
        cancelButton.setDisable(true);
        servicesCrudTable.setItems(FXCollections.observableArrayList(allServices));
        doctorsCrudTable.setItems(FXCollections.observableArrayList(clinicDAO.getAllDoctors()));
        comboCategory.setItems(FXCollections.observableArrayList(clinicDAO.getAllCategories()));
        comboDoctor.setItems(FXCollections.observableArrayList(clinicDAO.getAllDoctors()));
    }

    private void renderDoctorCards() {
        doctorRatingTilePane.getChildren().clear();
        for (DoctorRatingItem doc : clinicDAO.getDoctorRatingsFromView()) {
            doctorRatingTilePane.getChildren().add(createDoctorCard(doc));
        }
    }

    private VBox createDoctorCard(DoctorRatingItem doctor) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-padding: 15px; -fx-background-radius: 8px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4); -fx-pref-width: 250px; " +
                "-fx-alignment: center; -fx-cursor: hand;");

        Label tagLabel = new Label("СПЕЦИАЛИСТ КЛИНИКИ");
        tagLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #10B981; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Label nameLabel = new Label(doctor.getFullName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-wrap-text: true; -fx-text-alignment: center;");

        Label ratingLabel = new Label("⭐ " + doctor.getRating());
        ratingLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D97706; -fx-background-color: #FEF3C7; -fx-padding: 3px 8px; -fx-background-radius: 5px;");

        card.getChildren().addAll(tagLabel, nameLabel, ratingLabel);
        card.setOnMouseClicked(event -> showDoctorDetails(doctor));
        return card;
    }

    private void showDoctorDetails(DoctorRatingItem doctor) {
        StringBuilder профильВрача = new StringBuilder();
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
        dialog.setTitle("Информация о специалисте (Режим Админа)");
        dialog.setHeaderText(doctor.getFullName());

        ButtonType closeButton = new ButtonType("Закрыть", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        VBox content = new VBox(12);
        content.setPrefWidth(450);
        content.setStyle("-fx-padding: 10px;");

        Label lblSpecializationTitle = new Label("Закрепленные медицинские процедуры:");
        lblSpecializationTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        TextArea txtSpecialization = new TextArea(профильВрача.toString());
        txtSpecialization.setEditable(false);
        txtSpecialization.setWrapText(true);
        txtSpecialization.setPrefHeight(100);

        Label lblReviewsTitle = new Label("Служебная статистика оценок:");
        lblReviewsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        String infoReviews = "Текущий общий рейтинг: ⭐ " + doctor.getRating() + "\n" +
                "Всего отзывов от пациентов: " + отзывыКоличество + " шт.\n\n" +
                "Данная информация формируется автоматически на основе представлений БД.";

        Label lblReviewsInfo = new Label(infoReviews);
        lblReviewsInfo.setWrapText(true);
        lblReviewsInfo.setStyle("-fx-text-fill: #475569; -fx-background-color: #F8FAFC; -fx-padding: 10px; -fx-background-radius: 5px;");

        content.getChildren().addAll(lblSpecializationTitle, txtSpecialization, lblReviewsTitle, lblReviewsInfo);
        dialog.getDialogPane().setContent(content);

        dialog.showAndWait();
    }
    @FXML
    private void handleOpenAddMode(ActionEvent event) {
        selectedDoctorForEdit = null;
        doctorsCrudTable.getSelectionModel().clearSelection(); // Снимаем выделение в таблице
        vboxDoctorCard.setDisable(false); // Активируем правую панель

        lblDocCardTitle.setText("Добавление сотрудника");
        txtDocName.clear();
        comboDocSpecialization.setValue(null);
        comboDocService.setValue(null);
        txtDocExperience.clear();

        btnSaveNewDoctor.setDisable(false); // Включаем кнопку Сохранить
        btnDeleteDoctor.setDisable(true);   // Выключаем кнопку Удалить
    }
    @FXML
    private void handleCancelAppointment(ActionEvent event) {
        AdminAppointmentItem selected = appointmentsListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Внимание", "Пожалуйста, выберите запись в списке.");
            return;
        }

        String currentStatus = selected.getStatus();
        if ("Completed".equalsIgnoreCase(currentStatus)) {
            showAlert("Ошибка", "Нельзя отменить уже завершившийся прием!");
            return;
        }
        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            showAlert("Внимание", "Этот прием уже был отменен ранее.");
            return;
        }

        changeStatusOfSelected("Cancelled");
    }

    private void changeStatusOfSelected(String status) {
        AdminAppointmentItem selected = appointmentsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Пожалуйста, выберите запись в списке.");
            return;
        }

        boolean success = clinicDAO.updateStatusById(selected.getAppointmentID(), status);
        if (success) {
            loadAdminData();
            showAlert("Успешно", "Статус приема изменен на: Отменен");
        } else {
            showAlert("Ошибка", "Не удалось обновить статус.");
        }
    }

    @FXML
    private void handleToggleBlockUser(javafx.event.ActionEvent event) {
        com.dentalclinic.models.User selectedUser = usersTableView.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Пожалуйста, выберите пользователя из таблицы!");
            alert.showAndWait();
            return;
        }

        boolean newBlockStatus = !selectedUser.isBlocked();
        String actionWord = newBlockStatus ? "заблокировать" : "разблокировать";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение действия");
        confirm.setHeaderText(null);
        confirm.setContentText("Вы уверены, что хотите " + actionWord + " пользователя " + selectedUser.getFullName() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean success = clinicDAO.toggleUserBlockStatus(selectedUser.getUserID(), newBlockStatus);

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Успех");
                alert.setHeaderText(null);
                alert.setContentText("Статус пользователя успешно обновлен!");
                alert.showAndWait();
                loadUsersData();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка");
                alert.setHeaderText(null);
                alert.setContentText("Не удалось изменить статус пользователя в базе данных.");
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleLogout(javafx.event.ActionEvent event) {
        try {
            com.dentalclinic.utils.UserSession.getInstance().cleanUserSession();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));

            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            javafx.stage.Stage window = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();

            window.setScene(scene);
            window.setTitle("Dental Clinic - Авторизация");
            window.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    @FXML
    private void handleAddDoctor(ActionEvent event) {
        String name = txtDocName.getText().trim();
        String spec = comboDocSpecialization.getValue() != null ? comboDocSpecialization.getValue().trim() : "";
        String expStr = txtDocExperience.getText().trim();

        if (name.isEmpty() || spec.isEmpty() || expStr.isEmpty()) {
            showAlert("Ошибка", "Пожалуйста, заполните все поля карточки врача!");
            return;
        }

        try {
            int experience = Integer.parseInt(expStr);
            if (experience < 0) {
                showAlert("Ошибка", "Стаж работы не может быть отрицательным числом!");
                return;
            }

            if (selectedDoctorForEdit != null) {

                if (clinicDAO.updateDoctor(selectedDoctorForEdit.getDoctorID(), name, spec, experience)) {
                    showAlert("Успешно", "Данные врача " + name + " успешно обновлены!");
                    loadAdminData();
                    handleClearDocForm(null);
                } else {
                    showAlert("Ошибка", "Не удалось обновить данные врача в базе данных.");
                }
            } else {

                String[] nameParts = name.split("\\s+");
                if (nameParts.length != 3) {
                    showAlert("Ошибка", "Введите полное ФИО врача (Фамилия Имя Отчество)!");
                    return;
                }

                if (clinicDAO.addDoctor(name, spec, experience)) {
                    showAlert("Успешно", "Врач " + name + " успешно добавлен в штат!");
                    loadAdminData();
                    handleClearDocForm(null);
                } else {
                    showAlert("Ошибка", "Не удалось добавить врача в базу данных.");
                }
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Стаж работы должен быть целым числом!");
        }
    }

    @FXML
    private void handleDeleteDoctor(ActionEvent event) {
        com.dentalclinic.models.Doctor selected = doctorsCrudTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите сотрудника в таблице для удаления!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Вы уверены, что хотите удалить врача " + selected.getFullName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                if (clinicDAO.deleteDoctor(selected.getDoctorID())) {
                    showAlert("Успешно", "Сотрудник удален из базы данных.");
                    loadAdminData();
                    handleClearDocForm(null);
                } else {
                    showAlert("Ошибка", "Не удалось удалить врача. Возможно, за ним закреплены активные стоматологические услуги.");
                }
            }
        });
    }

    @FXML
    private void handleClearDocForm(ActionEvent event) {
        doctorsCrudTable.getSelectionModel().clearSelection(); // Вызовет слушатель и заблокирует форму
        txtDocName.clear();
        comboDocSpecialization.setValue(null);
        comboDocService.setValue(null);
        txtDocExperience.clear();
    }
    @FXML
    private void handleAddCategory(ActionEvent event) {
        String name = txtCategoryName.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название новой категории!");
            return;
        }

        if (clinicDAO.addCategory(name)) {
            showAlert("Успешно", "Категория \"" + name + "\" добавлена!");
            loadAdminData();
            handleClearCatForm(null);
        } else {
            showAlert("Ошибка", "Не удалось добавить категорию.");
        }
    }

    @FXML
    private void handleUpdateCategory(ActionEvent event) {
        com.dentalclinic.models.Category selected = categoriesCrudTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите категорию в таблице для редактирования!");
            return;
        }

        String name = txtCategoryName.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Название категории не может быть пустым!");
            return;
        }

        // Внимание: проверь, как в твоем ClinicDAO называется метод обновления категории
        if (clinicDAO.updateCategory(selected.getCategoryID(), name)) {
            showAlert("Успешно", "Название категории изменено!");
            loadAdminData();
            handleClearCatForm(null);
        } else {
            showAlert("Ошибка", "Не удалось обновить категорию в базе данных.");
        }
    }

    @FXML
    private void handleDeleteCategory(ActionEvent event) {
        com.dentalclinic.models.Category selected = categoriesCrudTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите категорию в таблице для удаления!");
            return;
        }

        // ИСПРАВЛЕНИЕ: Пишем честное предупреждение о каскадном удалении
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Вы уверены, что хотите удалить категорию \"" + selected.getCategoryName() + "\"?\n" +
                        "ВНИМАНИЕ: Все связанные стоматологические услуги также будут автоматически удалены из каталога!",
                ButtonType.YES, ButtonType.NO
        );
        confirm.setHeaderText("Подтверждение каскадного удаления");
        confirm.setTitle("Confirmation");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                if (clinicDAO.deleteCategory(selected.getCategoryID())) {
                    showAlert("Успешно", "Категория и все связанные с ней услуги удалены.");
                    loadAdminData(); // Перезагрузит и таблицу категорий, и таблицу услуг
                } else {
                    showAlert("Ошибка", "Не удалось удалить категорию из базы данных.");
                }
            }
        });
    }

    @FXML
    private void handleClearCatForm(ActionEvent event) {
        txtCategoryName.clear();
        categoriesCrudTable.getSelectionModel().clearSelection();
    }
}