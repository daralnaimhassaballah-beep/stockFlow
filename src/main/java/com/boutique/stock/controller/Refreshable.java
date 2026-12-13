package com.boutique.stock.controller;

/**
 * Contrat commun pour actualiser les données d'une vue depuis MySQL.
 */
public interface Refreshable {
    void refreshData();
}
