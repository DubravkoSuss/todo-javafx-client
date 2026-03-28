module com.example.todojavafxclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;
    requires jdk.jfr;

    opens com.example.todojavafxclient to javafx.fxml;
    opens com.example.todojavafxclient.controllers to javafx.fxml;
    opens com.example.todojavafxclient.models to com.fasterxml.jackson.databind;

    exports com.example.todojavafxclient;
    exports com.example.todojavafxclient.controllers;
    exports com.example.todojavafxclient.models;
    exports com.example.todojavafxclient.services;
}
