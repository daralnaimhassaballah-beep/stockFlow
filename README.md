# StockFlow — Inventory & Store Management (JavaFX + MySQL)

A modern desktop inventory, category, and sales management application built with **Java 21**, **JavaFX 21**, **JDBC**, and **MySQL** following the **MVC + DAO** architecture.

## Key Features
- **Authentication**: Secure sign-in screen using SHA-256 password hashing.
- **Live Dashboard**: Real-time KPI cards (total products, stock value, low-stock alerts, total revenue), low-stock/out-of-stock table, and recent sales.
- **Products & Stock (CRUD)**: Add, edit, delete, search by name/reference, filter by category, and view color-coded stock status badges (`In stock`, `Low stock`, `Out of stock`).
- **Categories (CRUD)**: Manage product categories with foreign-key integrity protection.
- **Sales Management**: Real-time price calculation and atomic SQL transactions (`commit` / `rollback`) that verify stock and automatically deduct sold quantities.

## Tech Stack
- **Language**: Java 21
- **UI**: JavaFX 21 (FXML + custom CSS)
- **Database**: MySQL + JDBC (`mysql-connector-j`)
- **Build Tool**: Apache Maven (`./mvnw`)

## Setup & Run

1. **Create the database**
   - Open `database/schema.sql` in **MySQL Workbench** and execute the script.
   - Update `src/main/resources/db.properties` with your MySQL `root` password if needed.

2. **Launch the application**
   ```zsh
   ./lancer.sh
   ```
   Or using Maven directly:
   ```zsh
   ./mvnw javafx:run
   ```

3. **Demo Credentials**
   - **Username**: `admin`
   - **Password**: `admin123`
