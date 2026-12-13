package com.boutique.stock.controller;

import com.boutique.stock.App;
import com.boutique.stock.model.Utilisateur;
import com.boutique.stock.util.AlertHelper;
import com.boutique.stock.util.SessionContext;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Contrôleur principal qui gère le menu latéral et l'affichage des sous-vues.
 */
public class MainController {

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnProduits;

    @FXML
    private Button btnCategories;

    @FXML
    private Button btnVentes;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleLabel;

    @FXML
    private Label pageTitleLabel;

    @FXML
    private Label pageSubtitleLabel;

    @FXML
    private StackPane contentArea;

    private Refreshable currentController;
    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = List.of(btnDashboard, btnProduits, btnCategories, btnVentes);

        Utilisateur user = SessionContext.getCurrentUser();
        if (user != null) {
            userNameLabel.setText(user.getNomComplet());
            userRoleLabel.setText(user.getRole());
        }

        showDashboard();
    }

    @FXML
    private void showDashboard() {
        loadView(
            "/fxml/dashboard-view.fxml",
            btnDashboard,
            "Dashboard",
            "Overview of your store and stock alerts"
        );
    }

    @FXML
    private void showProduits() {
        loadView(
            "/fxml/produits-view.fxml",
            btnProduits,
            "Products & Stock",
            "Add, edit, filter, and track your inventory"
        );
    }

    @FXML
    private void showCategories() {
        loadView(
            "/fxml/categories-view.fxml",
            btnCategories,
            "Categories",
            "Organize your products by category"
        );
    }

    @FXML
    private void showVentes() {
        loadView(
            "/fxml/ventes-view.fxml",
            btnVentes,
            "Sales Management",
            "Record a sale and automatically update stock"
        );
    }

    @FXML
    private void refreshCurrentView() {
        if (currentController != null) {
            currentController.refreshData();
        }
    }

    @FXML
    private void handleLogout() {
        SessionContext.clear();
        try {
            App.showLoginView();
        } catch (IOException e) {
            AlertHelper.showError("Error", "Unable to return to the sign-in screen.");
        }
    }

    private void loadView(String fxmlPath, Button activeButton, String title, String subtitle) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Parent view = loader.load();
            Object controller = loader.getController();
            currentController = (controller instanceof Refreshable r) ? r : null;

            contentArea.getChildren().setAll(view);
            pageTitleLabel.setText(title);
            pageSubtitleLabel.setText(subtitle);
            setActiveButton(activeButton);
        } catch (IOException e) {
            AlertHelper.showError("Loading Error", "Unable to load view: " + e.getMessage());
        }
    }

    private void setActiveButton(Button activeButton) {
        for (Button btn : navButtons) {
            btn.getStyleClass().removeAll("nav-button", "nav-button-active");
            btn.getStyleClass().add(btn == activeButton ? "nav-button-active" : "nav-button");
        }
    }
}
