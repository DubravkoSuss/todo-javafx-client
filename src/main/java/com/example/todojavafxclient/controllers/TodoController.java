package com.example.todojavafxclient.controllers;
import com.example.todojavafxclient.models.Todo;

import com.example.todojavafxclient.services.ApiService;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class TodoController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;
    @FXML private TextField taskField;
    @FXML private TableView<Todo> todoTable;
    @FXML private TableColumn<Todo, Long> idColumn;
    @FXML private TableColumn<Todo, String> taskColumn;
    @FXML private TableColumn<Todo, String> authorColumn;

    private final ApiService apiService = new ApiService();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<Todo, Long>("id"));
        taskColumn.setCellValueFactory(new PropertyValueFactory<Todo, String>("task"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<Todo, String>("authorUsername"));

        todoTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Todo>() {
            @Override
            public void changed(ObservableValue<? extends Todo> observableValue, Todo oldTodo, Todo newTodo) {
                if (newTodo != null) {
                    taskField.setText(newTodo.getTask());
                }
            }
        });
    }

    @FXML
    private void handleLogin() {
        try {
            boolean success = apiService.authenticate(
                    usernameField.getText(), passwordField.getText());
            if (success) {
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Login successful!");
                loadTodos();
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Login failed. Check credentials.");
            }
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadTodos();
    }

    private void loadTodos() {
        try {
            List<Todo> todos = apiService.getAllTodos();
            todoTable.setItems(FXCollections.observableArrayList(todos));
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Loaded " + todos.size() + " todos.");
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error loading todos: " + e.getMessage());
        }
    }

    @FXML
    private void handleCreate() {
        if (!ensureAuthenticated()) {
            return;
        }
        String task = taskField.getText();
        if (task == null || task.isBlank()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Task is required.");
            return;
        }
        try {
            apiService.createTodo(task.trim());
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Todo created.");
            taskField.clear();
            loadTodos();
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error creating todo: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (!ensureAuthenticated()) {
            return;
        }
        Todo selected = todoTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Select a todo to update.");
            return;
        }
        String task = taskField.getText();
        if (task == null || task.isBlank()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Task is required.");
            return;
        }
        try {
            apiService.updateTodo(selected.getId(), task.trim());
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Todo updated.");
            loadTodos();
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error updating todo: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (!ensureAuthenticated()) {
            return;
        }
        Todo selected = todoTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Select a todo to delete.");
            return;
        }
        try {
            apiService.deleteTodo(selected.getId());
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Todo deleted.");
            taskField.clear();
            loadTodos();
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error deleting todo: " + e.getMessage());
        }
    }

    private boolean ensureAuthenticated() {
        if (!apiService.isAuthenticated()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Please login first.");
            return false;
        }
        return true;
    }
}
