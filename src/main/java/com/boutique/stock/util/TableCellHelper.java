package com.boutique.stock.util;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Méthodes partagées pour formater les cellules de TableView (statuts colorés, montants).
 */
public final class TableCellHelper {

    private static final DecimalFormat CURRENCY_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        CURRENCY_FORMAT = new DecimalFormat("$#,##0.00", symbols);
    }

    private TableCellHelper() {
    }

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        return CURRENCY_FORMAT.format(amount);
    }

    public static <T> void configureCurrencyColumn(TableColumn<T, BigDecimal> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatCurrency(item));
            }
        });
    }

    public static <T> void configureStockStatusColumn(TableColumn<T, String> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(status);
                switch (status) {
                    case "Out of stock" -> setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                    case "Low stock" -> setStyle("-fx-text-fill: #D97706; -fx-font-weight: bold;");
                    default -> setStyle("-fx-text-fill: #059669; -fx-font-weight: bold;");
                }
            }
        });
    }
}
