package com.dentalclinic;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        System.out.println("START APP");

        var url = getClass().getResource("/LoginView.fxml");
        System.out.println("FXML = " + url);
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/LoginView.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Dental Clinic");
        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UTILITY);
        stage.show();
        System.out.println(getClass().getResource("/LoginView.fxml"));
    }

    public static void main(String[] args) {
        launch();

    }
}