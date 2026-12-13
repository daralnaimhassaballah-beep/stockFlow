package com.boutique.stock.controller;

import com.boutique.stock.dao.CategorieDAO;
import com.boutique.stock.model.Categorie;
import com.boutique.stock.util.AlertHelper;
import com.boutique.stock.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

/**
 * Contrôleur CRUD de la gestion des catégories.
 */
public class CategoriesController implements Refreshable {

    @FXML
    private TableView<Categorie> categoriesTable;

    @FXML
    private TableColumn<Categorie, Integer> colId;

    @FXML
    private TableColumn<Categorie, String> colNom;

    @FXML
    private TableColumn<Categorie, String> colDescription;

    @FXML
    private Label formTitleLabel;

    @FXML
    private TextField nomField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    private final CategorieDAO categorieDAO = new CategorieDAO();
    private Categorie selectedCategorie;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        categoriesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });

        refreshData();
    }

    @Override
    public void refreshData() {
        try {
            categoriesTable.setItems(FXCollections.observableArrayList(categorieDAO.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }

    @FXML
    private void handleSave() {
        String nom = nomField.getText() != null ? nomField.getText().trim() : "";
        String desc = descriptionField.getText() != null ? descriptionField.getText().trim() : "";

        if (nom.isEmpty()) {
            AlertHelper.showError("Required Field", "Category name is required.");
            return;
        }

        try {
            if (selectedCategorie == null) {
                categorieDAO.insert(new Categorie(0, nom, desc));
                AlertHelper.showInfo("Success", "Category added.");
            } else {
                selectedCategorie.setNom(nom);
                selectedCategorie.setDescription(desc);
                categorieDAO.update(selectedCategorie);
                AlertHelper.showInfo("Success", "Category updated.");
            }
            handleClearForm();
            refreshData();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                AlertHelper.showError("Duplicate", "This category already exists.");
            } else {
                AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
            }
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedCategorie == null) {
            return;
        }
        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Delete",
            "Delete category \"" + selectedCategorie.getNom() + "\"?"
        );
        if (!confirmed) {
            return;
        }

        try {
            categorieDAO.delete(selectedCategorie.getId());
            handleClearForm();
            refreshData();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                AlertHelper.showError(
                    "Cannot Delete",
                    "Some products still belong to this category. Update or delete those products first."
                );
            } else {
                AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
            }
        }
    }

    @FXML
    private void handleClearForm() {
        selectedCategorie = null;
        categoriesTable.getSelectionModel().clearSelection();
        nomField.clear();
        descriptionField.clear();
        formTitleLabel.setText("New Category");
        saveButton.setText("Add");
        deleteButton.setDisable(true);
    }

    private void populateForm(Categorie categorie) {
        selectedCategorie = categorie;
        nomField.setText(categorie.getNom());
        descriptionField.setText(categorie.getDescription());
        formTitleLabel.setText("Edit Category");
        saveButton.setText("Save");
        deleteButton.setDisable(false);
    }
}
