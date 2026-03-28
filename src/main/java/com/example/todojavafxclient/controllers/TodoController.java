
package com.example.todojavafxclient.controllers;

import com.example.todojavafxclient.models.Todo;
import com.example.todojavafxclient.services.ApiService;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

public class TodoController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;
    @FXML private TextField taskField;
    @FXML private TableView<Todo> todoTable;
    @FXML private TableColumn<Todo, Long> idColumn;
    @FXML private TableColumn<Todo, String> taskColumn;
    @FXML private TableColumn<Todo, String> authorColumn;
    @FXML private Button btnDelete;
    @FXML private Button btnUpdate;

    private final ApiService apiService = new ApiService();
    private final ObservableList<Todo> todoList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<Todo, Long>("id"));
        taskColumn.setCellValueFactory(new PropertyValueFactory<Todo, String>("task"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<Todo, String>("authorUsername"));

        todoTable.setItems(todoList);

        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        todoTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Todo>() {
            @Override
            public void changed(ObservableValue<? extends Todo> observableValue, Todo oldTodo, Todo newTodo) {
                if (newTodo != null) {
                    if(taskField.getText().trim().isEmpty() ||
                            (oldTodo != null && taskField.getText().trim().equals(oldTodo.getTask()))) {
                        taskField.setText(newTodo.getTask());
                    }
                    btnDelete.setDisable(false);
                    btnUpdate.setDisable(false);
                } else {
                    btnDelete.setDisable(true);
                    btnUpdate.setDisable(true);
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
            todoList.setAll(todos);
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Updated " + todos.size() + " todos.");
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
            taskField.clear();
            todoTable.getSelectionModel().clearSelection();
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

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Are you sure you want to delete this record?");
        confirm.setContentText("Todo: \"" + selected.getTask() + "\"");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                apiService.deleteTodo(selected.getId());
                todoList.remove(selected);
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Record deleted successfully.");
                taskField.clear();
                todoTable.getSelectionModel().clearSelection();
            } catch (Exception e) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error deleting todo: " + e.getMessage());
            }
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
