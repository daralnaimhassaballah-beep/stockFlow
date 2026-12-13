-- ============================================================
-- Script de création de la base de données : gestion_stock
-- À exécuter dans MySQL Workbench avant de lancer l'application
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_stock
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gestion_stock;

-- 1. Table des utilisateurs (pour l'écran de connexion)
CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    nom_complet VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table des catégories de produits
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 3. Table des produits (reliée à categories par une clé étrangère)
CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(30) NOT NULL UNIQUE,
    nom VARCHAR(120) NOT NULL,
    categorie_id INT NOT NULL,
    prix_unitaire DECIMAL(10, 2) NOT NULL CHECK (prix_unitaire >= 0),
    quantite_stock INT NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
    seuil_alerte INT NOT NULL DEFAULT 5 CHECK (seuil_alerte >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_produit_categorie
        FOREIGN KEY (categorie_id) REFERENCES categories(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 4. Table des ventes (reliée à produits)
CREATE TABLE IF NOT EXISTS ventes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    prix_total DECIMAL(10, 2) NOT NULL CHECK (prix_total >= 0),
    client_nom VARCHAR(100) NOT NULL DEFAULT 'Walk-in Customer',
    date_vente TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vente_produit
        FOREIGN KEY (produit_id) REFERENCES produits(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- ============================================================
-- Données de test initiales (pour démarrer avec une belle démo)
-- ============================================================

-- Default users:
-- Username: admin | Password: admin123
INSERT IGNORE INTO utilisateurs (username, password_hash, nom_complet, role) VALUES
('admin', SHA2('admin123', 256), 'Store Administrator', 'ADMIN'),
('seller', SHA2('seller123', 256), 'Alex Morgan', 'SELLER');

-- Sample categories
INSERT IGNORE INTO categories (id, nom, description) VALUES
(1, 'Computers', 'Laptops, keyboards, mice, and monitors'),
(2, 'Smartphones', 'Smartphones, cases, and fast chargers'),
(3, 'Audio', 'Bluetooth headphones, earbuds, and speakers'),
(4, 'Accessories', 'USB-C cables, backpacks, and stands');

-- Sample products
INSERT IGNORE INTO produits (id, reference, nom, categorie_id, prix_unitaire, quantite_stock, seuil_alerte) VALUES
(1, 'INF-001', 'Laptop Pro 14"', 1, 899.00, 12, 3),
(2, 'INF-002', 'Ergonomic Wireless Mouse', 1, 29.90, 4, 5),
(3, 'INF-003', 'RGB Mechanical Keyboard', 1, 79.50, 18, 4),
(4, 'TEL-001', 'Smartphone Galaxy S', 2, 649.00, 7, 3),
(5, 'TEL-002', '65W USB-C Fast Charger', 2, 24.90, 2, 5),
(6, 'AUD-001', 'ANC Studio Headphones', 3, 149.00, 9, 3),
(7, 'AUD-002', 'Mini Portable Speaker', 3, 45.00, 0, 4),
(8, 'ACC-001', '15.6" Laptop Backpack', 4, 39.00, 15, 5);

-- Sample sales
INSERT IGNORE INTO ventes (id, produit_id, quantite, prix_total, client_nom) VALUES
(1, 1, 1, 899.00, 'Emma Wilson'),
(2, 3, 2, 159.00, 'Liam Carter'),
(3, 6, 1, 149.00, 'Sophia Patel'),
(4, 5, 3, 74.70, 'Walk-in Customer');
