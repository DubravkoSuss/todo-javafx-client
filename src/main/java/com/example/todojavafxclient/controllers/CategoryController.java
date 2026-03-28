package com.example.todojavafxclient.controllers;

import com.example.todojavafxclient.models.Category;
import com.example.todojavafxclient.services.ApiService;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.util.List;
import java.util.Optional;

public class CategoryController {

    @FXML private TableView<Category> categoryTable;
    @FXML private TableColumn<Category, Long> colId;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TableColumn<Category, String> colDescription;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private Label statusLabel;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    private final ApiService apiService = new ApiService();
    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<Category, Long>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<Category, String>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<Category, String>("description"));

        categoryTable.setItems(categoryList);

        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        categoryTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Category>() {
            @Override
            public void changed(ObservableValue<? extends Category> obs, Category oldVal, Category newVal) {
                if (newVal != null) {
                    nameField.setText(newVal.getName());
                    descriptionField.setText(newVal.getDescription());
                    btnDelete.setDisable(false);
                    btnUpdate.setDisable(false);
                } else {
                    btnDelete.setDisable(true);
                    btnUpdate.setDisable(true);
                }
            }
        });

        handleLoadAll();


        ContextMenu contextMenu = new ContextMenu();
        MenuItem updateItem = new MenuItem("Update");
        MenuItem deleteItem = new MenuItem("Delete");

        updateItem.setOnAction(event -> handleUpdate());
        deleteItem.setOnAction(event -> handleDelete());

        contextMenu.getItems().addAll(updateItem, deleteItem);
        categoryTable.setContextMenu(contextMenu);


    }

    @FXML
    private void handleLoadAll() {
        try {
            List<Category> categories = apiService.getAllCategories();
            categoryList.setAll(categories);
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Loaded " + categories.size() + " categories.");
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error loading categories: " + e.getMessage());
        }
    }

    @FXML
    private void handleCreate() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Name is required.");
            return;
        }
        try {
            apiService.createCategory(name, description);
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Category created.");
            clearForm();
            handleLoadAll();
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error creating category: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Select a category to update.");
            return;
        }
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Name is required.");
            return;
        }
        try {
            apiService.updateCategory(selected.getId(), name, description);
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Category updated.");
            clearForm();
            handleLoadAll();
        } catch (Exception e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error updating category: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Select a category to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Are you sure you want to delete this record?");
        confirm.setContentText("Category: \"" + selected.getName() + "\"");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                apiService.deleteCategory(selected.getId());
                categoryList.remove(selected);
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Category deleted.");
                clearForm();
            } catch (Exception e) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error deleting category: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        statusLabel.setText("");
    }

    private void clearForm() {
        nameField.clear();
        descriptionField.clear();
        categoryTable.getSelectionModel().clearSelection();
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
    }
}