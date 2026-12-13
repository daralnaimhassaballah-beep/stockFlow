package com.boutique.stock.controller;

import com.boutique.stock.dao.CategorieDAO;
import com.boutique.stock.dao.ProduitDAO;
import com.boutique.stock.model.Categorie;
import com.boutique.stock.model.Produit;
import com.boutique.stock.util.AlertHelper;
import com.boutique.stock.util.DatabaseConnection;
import com.boutique.stock.util.TableCellHelper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur CRUD et recherche de la gestion des produits.
 */
public class ProduitsController implements Refreshable {

    private static final Categorie ALL_CATEGORIES = new Categorie(0, "All categories", "");

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<Categorie> filterCategorieCombo;

    @FXML
    private TableView<Produit> produitsTable;

    @FXML
    private TableColumn<Produit, String> colRef;

    @FXML
    private TableColumn<Produit, String> colNom;

    @FXML
    private TableColumn<Produit, String> colCategorie;

    @FXML
    private TableColumn<Produit, BigDecimal> colPrix;

    @FXML
    private TableColumn<Produit, Integer> colStock;

    @FXML
    private TableColumn<Produit, String> colStatut;

    @FXML
    private Label formTitleLabel;

    @FXML
    private TextField refField;

    @FXML
    private TextField nomField;

    @FXML
    private ComboBox<Categorie> categorieCombo;

    @FXML
    private TextField prixField;

    @FXML
    private TextField quantiteField;

    @FXML
    private TextField seuilField;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();
    private Produit selectedProduit;

    @FXML
    public void initialize() {
        colRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorieNom"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statutStock"));

        TableCellHelper.configureCurrencyColumn(colPrix);
        TableCellHelper.configureStockStatusColumn(colStatut);

        produitsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> loadProduits());
        filterCategorieCombo.valueProperty().addListener((obs, oldVal, newVal) -> loadProduits());

        refreshData();
    }

    @Override
    public void refreshData() {
        loadCategories();
        loadProduits();
    }

    @FXML
    private void handleResetFilter() {
        searchField.clear();
        filterCategorieCombo.getSelectionModel().selectFirst();
        loadProduits();
    }

    @FXML
    private void handleSave() {
        Produit produit = buildProduitFromForm();
        if (produit == null) {
            return;
        }

        try {
            if (selectedProduit == null) {
                produitDAO.insert(produit);
                AlertHelper.showInfo("Success", "Product added to stock.");
            } else {
                produit.setId(selectedProduit.getId());
                produitDAO.update(produit);
                AlertHelper.showInfo("Success", "Product updated.");
            }
            handleClearForm();
            loadProduits();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                AlertHelper.showError("Duplicate", "This product reference already exists.");
            } else {
                AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
            }
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedProduit == null) {
            return;
        }
        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Delete",
            "Delete product \"" + selectedProduit.getNom() + "\"?"
        );
        if (!confirmed) {
            return;
        }

        try {
            produitDAO.delete(selectedProduit.getId());
            handleClearForm();
            loadProduits();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                AlertHelper.showError(
                    "Cannot Delete",
                    "This product is already linked to sales history."
                );
            } else {
                AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
            }
        }
    }

    @FXML
    private void handleClearForm() {
        selectedProduit = null;
        produitsTable.getSelectionModel().clearSelection();
        refField.clear();
        nomField.clear();
        categorieCombo.getSelectionModel().clearSelection();
        prixField.clear();
        quantiteField.clear();
        seuilField.setText("5");
        formTitleLabel.setText("New Product");
        saveButton.setText("Add");
        deleteButton.setDisable(true);
    }

    private void loadCategories() {
        try {
            List<Categorie> categories = categorieDAO.findAll();
            categorieCombo.setItems(FXCollections.observableArrayList(categories));

            List<Categorie> filterList = new ArrayList<>();
            filterList.add(ALL_CATEGORIES);
            filterList.addAll(categories);
            filterCategorieCombo.setItems(FXCollections.observableArrayList(filterList));
            if (filterCategorieCombo.getValue() == null) {
                filterCategorieCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }

    private void loadProduits() {
        try {
            String keyword = searchField.getText();
            Categorie filterCat = filterCategorieCombo.getValue();
            Integer categorieId = (filterCat != null && filterCat.getId() > 0) ? filterCat.getId() : null;
            produitsTable.setItems(FXCollections.observableArrayList(produitDAO.search(keyword, categorieId)));
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }

    private void populateForm(Produit produit) {
        selectedProduit = produit;
        refField.setText(produit.getReference());
        nomField.setText(produit.getNom());
        prixField.setText(produit.getPrixUnitaire().toPlainString());
        quantiteField.setText(String.valueOf(produit.getQuantiteStock()));
        seuilField.setText(String.valueOf(produit.getSeuilAlerte()));

        for (Categorie cat : categorieCombo.getItems()) {
            if (cat.getId() == produit.getCategorieId()) {
                categorieCombo.setValue(cat);
                break;
            }
        }

        formTitleLabel.setText("Edit Product");
        saveButton.setText("Save");
        deleteButton.setDisable(false);
    }

    private Produit buildProduitFromForm() {
        String ref = refField.getText() != null ? refField.getText().trim() : "";
        String nom = nomField.getText() != null ? nomField.getText().trim() : "";
        Categorie categorie = categorieCombo.getValue();

        if (ref.isEmpty() || nom.isEmpty() || categorie == null) {
            AlertHelper.showError("Required Fields", "Please enter reference, product name, and category.");
            return null;
        }

        try {
            BigDecimal prix = new BigDecimal(prixField.getText().trim().replace(',', '.'));
            int quantite = Integer.parseInt(quantiteField.getText().trim());
            int seuil = Integer.parseInt(seuilField.getText().trim());

            if (prix.compareTo(BigDecimal.ZERO) < 0 || quantite < 0 || seuil < 0) {
                AlertHelper.showError("Invalid Values", "Price, quantity, and threshold must be positive.");
                return null;
            }

            Produit produit = new Produit();
            produit.setReference(ref);
            produit.setNom(nom);
            produit.setCategorieId(categorie.getId());
            produit.setPrixUnitaire(prix);
            produit.setQuantiteStock(quantite);
            produit.setSeuilAlerte(seuil);
            return produit;
        } catch (NumberFormatException e) {
            AlertHelper.showError("Invalid Format", "Please enter valid numbers for price, quantity, and threshold.");
            return null;
        }
    }
}
