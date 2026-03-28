package com.example.todojavafxclient;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/todojavafxclient/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600); //changed LO2
        stage.setTitle("Todo Manager  JavaFX REST Client"); // added LO2
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
