package com.dentalclinic.controllers;

import com.dentalclinic.dao.ClinicDAO;
import com.dentalclinic.models.User;
import com.dentalclinic.utils.UserSession;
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

public class ProfileController {

    @FXML private ListView<com.dentalclinic.models.AppointmentItem> appointmentsListView;

    private final ClinicDAO clinicDAO = new ClinicDAO();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = UserSession.getInstance().getLoggedInUser();

        appointmentsListView.setCellFactory(param -> new ListCell<com.dentalclinic.models.AppointmentItem>() {
            @Override
            protected void updateItem(com.dentalclinic.models.AppointmentItem item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox card = new HBox(20);
                    card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(12, 20, 12, 20));
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 6px;");

                    Label iconLabel = new Label("📅");
                    iconLabel.setStyle("-fx-font-size: 20px;");

                    VBox infoBox = new VBox(4);
                    Label lblService = new Label(item.getServiceName());
                    lblService.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

                    Label lblDoctor = new Label("Врач: " + item.getDoctorName());
                    lblDoctor.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

                    infoBox.getChildren().addAll(lblService, lblDoctor);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    VBox dateBox = new VBox(2);
                    dateBox.setAlignment(Pos.CENTER_RIGHT);
                    Label lblDateTitle = new Label("Назначено на:");
                    lblDateTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-text-transform: uppercase;");

                    Label lblDateValue = new Label(item.getAppointmentDate());
                    lblDateValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #334155;");

                    dateBox.getChildren().addAll(lblDateTitle, lblDateValue);

                    Label lblStatus = new Label();
                    lblStatus.setPrefWidth(110);
                    lblStatus.setAlignment(Pos.CENTER);

                    String status = item.getStatus();
                    if ("Ожидание".equalsIgnoreCase(status)) {
                        lblStatus.setText("В ожидании");
                        lblStatus.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #D97706; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    } else if ("Завершен".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
                        lblStatus.setText("Завершен");
                        lblStatus.setStyle("-fx-background-color: #D1FAE5; -fx-text-fill: #065F46; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    } else if ("Отменен".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                        lblStatus.setText("Отменен");
                        lblStatus.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
                    }

                    card.getChildren().addAll(iconLabel, infoBox, spacer, dateBox, lblStatus);
                    setGraphic(card);
                }
            }
        });

        loadUserAppointments();

        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(30000);

                if (currentUser != null && appointmentsListView.getItems() != null) {
                    com.dentalclinic.models.AppointmentItem completedItem = null;

                    for (com.dentalclinic.models.AppointmentItem item : appointmentsListView.getItems()) {
                        if ("Ожидание".equalsIgnoreCase(item.getStatus())) {
                            clinicDAO.updateAppointmentStatus(currentUser.getUserID(), item.getServiceID(), "Completed");
                            completedItem = item;
                            break;
                        }
                    }

                    if (completedItem != null) {
                        final com.dentalclinic.models.AppointmentItem finalItem = completedItem;
                        javafx.application.Platform.runLater(() -> {
                            loadUserAppointments();
                            System.out.println(">>> [Таймер] Сеанс завершен. Открываем окно оплаты...");
                            openPaymentWindow(finalItem);
                        });
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("Таймер прерван.");
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }

    private void openPaymentWindow(com.dentalclinic.models.AppointmentItem item) {
        try {
            FXMLLoader paymentLoader = new FXMLLoader(getClass().getResource("/PaymentDialogView.fxml"));
            javafx.scene.Parent paymentRoot = paymentLoader.load();

            PaymentDialogController paymentController = paymentLoader.getController();
            paymentController.setPrice(3200);

            Stage paymentStage = new Stage();
            paymentStage.setScene(new Scene(paymentRoot));
            paymentStage.setTitle("Оплата оказанных услуг");
            paymentStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            paymentStage.showAndWait();

            if (paymentController.isPaymentSuccessful()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Оплата успешна");
                alert.setHeaderText("Услуга успешно оплачена!");
                alert.setContentText("Спасибо! Чек по процедуре \"" + item.getServiceName() + "\" успешно сформирован.");
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Предупреждение");
                alert.setHeaderText("Сеанс не оплачен");
                alert.setContentText("Вы закрыли окно оплаты. Пожалуйста, погасите задолженность на кассе клиники.");
                alert.showAndWait();
            }

        } catch (Exception e) {
            System.out.println("Не удалось открыть форму оплаты:");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancelAppointment(ActionEvent event) {
        com.dentalclinic.models.AppointmentItem selected = appointmentsListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Пожалуйста, выберите запись из списка, которую хотите отменить!");
            alert.showAndWait();
            return;
        }

        if (!"Ожидание".equalsIgnoreCase(selected.getStatus())) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка отмены");
            alert.setHeaderText(null);
            alert.setContentText("Вы можете отменить только те приемы, которые находятся в статусе 'В ожидании'!");
            alert.showAndWait();
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Подтверждение отмены");
        confirmAlert.setHeaderText("Вы действительно хотите отменить эту запись?");
        confirmAlert.setContentText("Процедура: " + selected.getServiceName() + "\nДата: " + selected.getAppointmentDate());

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            try {
                clinicDAO.updateAppointmentStatus(currentUser.getUserID(), selected.getServiceID(), "Cancelled");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Успех");
                alert.setHeaderText(null);
                alert.setContentText("Запись на процедуру успешно отменена.");
                alert.showAndWait();

                loadUserAppointments();

            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка");
                alert.setHeaderText(null);
                alert.setContentText("Не удалось изменить статус записи в базе данных. Попробуйте позже.");
                alert.showAndWait();
                e.printStackTrace();
            }
        }
    }

    private void loadUserAppointments() {
        if (currentUser != null) {
            appointmentsListView.setItems(FXCollections.observableArrayList(clinicDAO.getUserAppointments(currentUser.getUserID())));
        }
    }

    @FXML
    private void handleBackToCatalog(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.setTitle("Dental Clinic - Каталог услуг");
            window.centerOnScreen();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleLogout(javafx.event.ActionEvent event) {
        try {
            UserSession.getInstance().cleanUserSession();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            javafx.stage.Stage window = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.setTitle("Dental Clinic - Авторизация");
            window.centerOnScreen();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleOpenReviewWindow(ActionEvent event) {
        com.dentalclinic.models.AppointmentItem selected = appointmentsListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Пожалуйста, выберите завершенный сеанс из списка, чтобы оставить отзыв!");
            alert.showAndWait();
            return;
        }

        if (!"Завершен".equalsIgnoreCase(selected.getStatus())) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Вы можете оставить отзыв только на завершенные приемы!");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LeaveReviewView.fxml"));
            javafx.scene.Parent root = loader.load();

            LeaveReviewController controller = loader.getController();
            controller.setAppointmentData(selected);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Оставить отзыв");
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadUserAppointments();
        } catch (Exception e) { e.printStackTrace(); }
    }
}