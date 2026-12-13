package com.boutique.stock.controller;

import com.boutique.stock.dao.ProduitDAO;
import com.boutique.stock.dao.VenteDAO;
import com.boutique.stock.model.Produit;
import com.boutique.stock.model.Vente;
import com.boutique.stock.util.AlertHelper;
import com.boutique.stock.util.DatabaseConnection;
import com.boutique.stock.util.TableCellHelper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Contrôleur des ventes : calcul en direct, enregistrement et historique.
 */
public class VentesController implements Refreshable {

    @FXML
    private ComboBox<Produit> produitCombo;

    @FXML
    private TextField quantiteField;

    @FXML
    private TextField clientField;

    @FXML
    private Label totalPreviewLabel;

    @FXML
    private TableView<Vente> ventesTable;

    @FXML
    private TableColumn<Vente, String> colDate;

    @FXML
    private TableColumn<Vente, String> colRef;

    @FXML
    private TableColumn<Vente, String> colProduit;

    @FXML
    private TableColumn<Vente, Integer> colQte;

    @FXML
    private TableColumn<Vente, BigDecimal> colTotal;

    @FXML
    private TableColumn<Vente, String> colClient;

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final VenteDAO venteDAO = new VenteDAO();

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateVenteFormatted"));
        colRef.setCellValueFactory(new PropertyValueFactory<>("produitReference"));
        colProduit.setCellValueFactory(new PropertyValueFactory<>("produitNom"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("prixTotal"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        TableCellHelper.configureCurrencyColumn(colTotal);

        produitCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPreview());
        quantiteField.textProperty().addListener((obs, oldVal, newVal) -> updateTotalPreview());

        refreshData();
    }

    @Override
    public void refreshData() {
        try {
            produitCombo.setItems(FXCollections.observableArrayList(produitDAO.findAll()));
            ventesTable.setItems(FXCollections.observableArrayList(venteDAO.findAll()));
            updateTotalPreview();
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }

    @FXML
    private void handleEnregistrerVente() {
        Produit produit = produitCombo.getValue();
        if (produit == null) {
            AlertHelper.showError("Product Required", "Please select a product to sell.");
            return;
        }

        int quantite;
        try {
            quantite = Integer.parseInt(quantiteField.getText().trim());
        } catch (NumberFormatException e) {
            AlertHelper.showError("Invalid Quantity", "Please enter a valid whole number.");
            return;
        }

        try {
            venteDAO.enregistrerVente(produit.getId(), quantite, clientField.getText());
            AlertHelper.showInfo("Sale Recorded", "Sale completed and stock updated automatically.");
            quantiteField.setText("1");
            clientField.clear();
            refreshData();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertHelper.showError("Sale Rejected", e.getMessage());
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }

    private void updateTotalPreview() {
        Produit produit = produitCombo.getValue();
        if (produit == null) {
            totalPreviewLabel.setText("$0.00");
            return;
        }
        try {
            int qte = Integer.parseInt(quantiteField.getText().trim());
            if (qte <= 0) {
                totalPreviewLabel.setText("$0.00");
                return;
            }
            BigDecimal total = produit.getPrixUnitaire().multiply(BigDecimal.valueOf(qte));
            totalPreviewLabel.setText(TableCellHelper.formatCurrency(total));
        } catch (NumberFormatException e) {
            totalPreviewLabel.setText("$0.00");
        }
    }
}
