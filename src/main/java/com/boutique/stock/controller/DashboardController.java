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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Contrôleur du tableau de bord (indicateurs clés, alertes et dernières ventes).
 */
public class DashboardController implements Refreshable {

    @FXML
    private Label totalProduitsLabel;

    @FXML
    private Label valeurStockLabel;

    @FXML
    private Label alertesStockLabel;

    @FXML
    private Label chiffreAffairesLabel;

    @FXML
    private TableView<Produit> alerteTable;

    @FXML
    private TableColumn<Produit, String> colAlerteRef;

    @FXML
    private TableColumn<Produit, String> colAlerteNom;

    @FXML
    private TableColumn<Produit, Integer> colAlerteQte;

    @FXML
    private TableColumn<Produit, String> colAlerteStatut;

    @FXML
    private TableView<Vente> recentVentesTable;

    @FXML
    private TableColumn<Vente, String> colVenteProduit;

    @FXML
    private TableColumn<Vente, Integer> colVenteQte;

    @FXML
    private TableColumn<Vente, BigDecimal> colVenteTotal;

    @FXML
    private TableColumn<Vente, String> colVenteClient;

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final VenteDAO venteDAO = new VenteDAO();

    @FXML
    public void initialize() {
        colAlerteRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colAlerteNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colAlerteQte.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colAlerteStatut.setCellValueFactory(new PropertyValueFactory<>("statutStock"));
        TableCellHelper.configureStockStatusColumn(colAlerteStatut);

        colVenteProduit.setCellValueFactory(new PropertyValueFactory<>("produitNom"));
        colVenteQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colVenteTotal.setCellValueFactory(new PropertyValueFactory<>("prixTotal"));
        colVenteClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        TableCellHelper.configureCurrencyColumn(colVenteTotal);

        refreshData();
    }

    @Override
    public void refreshData() {
        try {
            totalProduitsLabel.setText(String.valueOf(produitDAO.countTotal()));
            valeurStockLabel.setText(TableCellHelper.formatCurrency(produitDAO.calculateTotalStockValue()));
            alertesStockLabel.setText(String.valueOf(produitDAO.countLowStock()));
            chiffreAffairesLabel.setText(TableCellHelper.formatCurrency(venteDAO.calculateTotalRevenue()));

            alerteTable.setItems(FXCollections.observableArrayList(produitDAO.findLowStockProducts()));
            recentVentesTable.setItems(FXCollections.observableArrayList(venteDAO.findRecent(8)));
        } catch (SQLException e) {
            AlertHelper.showError("MySQL Error", DatabaseConnection.formatConnectionError(e));
        }
    }
}
