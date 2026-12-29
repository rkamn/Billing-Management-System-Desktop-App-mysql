# Billing Management System

A JavaFX desktop application for managing buyers, products, stock quantities, invoices, and shop information. The application uses MySQL for persistent storage and generates invoice PDFs with Apache PDFBox.

## Features

- User login and session tracking
- Buyer registration and buyer search by mobile number
- Buyer listing, updating, and deletion
- Product registration and product search
- Product listing, updating, deletion, and stock quantity updates
- Product autocomplete while building a bill
- Billing for multiple products
- CGST/SGST calculation, discount, payment, and return amount calculation
- Invoice search by buyer mobile number or invoice number
- Invoice display and PDF export
- Invoice data persisted in MySQL
- Shop profile displayed on the billing screen

## Technology stack

| Area | Technology |
| --- | --- |
| Language | Java 18 |
| UI | JavaFX 18, FXML |
| Build | Maven 3.8.5 via Maven Wrapper |
| Database | MySQL 8 |
| JDBC | MySQL Connector/J 8.0.33 |
| PDF generation | Apache PDFBox 3.0.3 |
| UI libraries | ControlsFX, FormsFX, Ikonli, BootstrapFX |

## Project structure

```text
Billing-Management-System-Desktop-App-mysql/
├── Billing Management System/
│   ├── pom.xml
│   ├── mvnw
│   └── src/main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── in/lightbits/billingmanagementsystem/
│       │       ├── BillingApplication.java
│       │       ├── *Controller.java
│       │       ├── *Intraction.java
│       │       └── model and utility classes
│       └── resources/
│           └── in/lightbits/billingmanagementsystem/
│               ├── *.fxml
│               └── icons/
├── external jar/
└── last_invoice_number.pdf
```

The FXML files define the screens, and `*Controller.java` classes handle screen events and navigation. The database-access classes use JDBC directly; there is no ORM or migration framework.

## Prerequisites

- JDK 18 or a compatible JDK supported by the project
- Maven Wrapper included in the project (no separate Maven installation is required)
- A running MySQL 8 server
- MySQL database named `billing_system`

For macOS/Linux, JDK 18 can be checked with:

```bash
java -version
```

## Database setup

Create the database:

```sql
CREATE DATABASE IF NOT EXISTS billing_system;
USE billing_system;
```

The application currently expects the following tables and columns.

```sql
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    mobile VARCHAR(20)
);

CREATE TABLE buyers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    mobile VARCHAR(20),
    email VARCHAR(150),
    gender VARCHAR(20),
    address VARCHAR(255)
);

CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    price VARCHAR(20) NOT NULL,
    description VARCHAR(255),
    quantity VARCHAR(20) NOT NULL,
    tax_slab VARCHAR(20),
    HSN VARCHAR(50),
    status VARCHAR(20)
);

CREATE TABLE shop (
    shopId INT PRIMARY KEY AUTO_INCREMENT,
    shopName VARCHAR(150),
    shopAddress VARCHAR(255),
    shopGST VARCHAR(50),
    shopMobile VARCHAR(20),
    pincode VARCHAR(20),
    shopOwner VARCHAR(100),
    email VARCHAR(150)
);

CREATE TABLE invoices (
    id INT PRIMARY KEY AUTO_INCREMENT,
    buyer_id INT,
    name VARCHAR(100),
    mobile VARCHAR(20),
    total DOUBLE,
    date DATE,
    invoice VARCHAR(30),
    cgst DOUBLE,
    sgst DOUBLE,
    taxable_price DOUBLE,
    discount DOUBLE
);
```

At least one shop row must match the pincode used by `BillingController` (currently `841409`) and at least one buyer should contain the fallback mobile number `0XXXXXXXXXX` if the fallback buyer behavior is to be used.

The login table must contain a username and password row before login. The application authenticates users with a direct query against `users`.

## Database configuration

The application reads credentials from environment variables through `DatabaseConnection`; it does not contain a default database username or password.

On macOS/Linux, set the values in the shell that will launch the application:

```bash
export BILLING_DB_URL="jdbc:mysql://localhost:3306/billing_system"
export BILLING_DB_USER="billing_app"
export BILLING_DB_PASSWORD="replace-with-a-secret"
```

`BILLING_DB_URL` is optional and defaults to `jdbc:mysql://localhost:3306/billing_system`. `BILLING_DB_USER` and `BILLING_DB_PASSWORD` are required. On Windows PowerShell, use `$env:BILLING_DB_USER = "billing_app"` and `$env:BILLING_DB_PASSWORD = "replace-with-a-secret"` in the same terminal before launching.

Use a dedicated MySQL account rather than `root`, granting it only the permissions needed on `billing_system`. For example, an administrator can create the account and assign a secret interactively:

```sql
CREATE USER 'billing_app'@'localhost' IDENTIFIED BY 'use-a-unique-secret';
GRANT SELECT, INSERT, UPDATE, DELETE ON billing_system.* TO 'billing_app'@'localhost';
```

Do not commit real credentials or store them in command history. The previously committed database credential must be rotated immediately; deleting it from the current source does not remove it from existing Git history or distributed copies.

## User password storage

Newly migrated passwords use PBKDF2-HMAC-SHA-256 with a per-password random salt. Existing plaintext password rows remain able to authenticate once; after a successful login, the application replaces that row with a salted hash. Ensure `users.password` is `VARCHAR(255)` or larger before upgrading accounts:

```sql
ALTER TABLE billing_system.users MODIFY password VARCHAR(255) NOT NULL;
```

The login controller no longer prints usernames/passwords to the console, and the password model's `toString()` redacts the password field.

## Running the application

From the repository root:

```bash
cd "Billing Management System"
./mvnw clean javafx:run
```

On Windows, use:

```bat
cd "Billing Management System"
mvnw.cmd clean javafx:run
```

The application entry point is `in.lightbits.billingmanagementsystem.BillingApplication`. It loads `login-view.fxml` first.

Run from the `Billing Management System` directory when generating invoices: `InvoiceNumberGenerator` reads and updates `last_invoice_number.pdf` relative to the working directory.

## Main application flow

1. `BillingApplication` starts the JavaFX stage and opens the login screen.
2. `LoginController` authenticates the username and password against MySQL.
3. On success, `SessionManager` stores the username and the user is taken to `home-view.fxml`.
4. The home screen provides buyer, product, billing, logout, and close actions.
5. The billing screen loads the shop profile by pincode and the current user by session username.
6. A buyer is found by mobile number or entered as a new buyer during billing.
7. Products are searched, added to an in-memory table, and stock quantities are adjusted in MySQL.
8. Saving a bill calculates totals and taxes, opens the invoice display, saves an invoice PDF, and stores the invoice in MySQL.

## Invoice numbering

The invoice number format is:

```text
<current-year><six-digit-sequential-number>
```

For example, the first invoice in 2026 could be `2026000001`.

The sequential number is stored in `last_invoice_number.pdf`, a plain-text file despite its `.pdf` extension. Keep this file with the application working directory to prevent duplicate invoice numbers. A database-backed sequence is a more robust replacement for concurrent use.

The billing screen reserves an invoice number only when the Save Bill action is first completed. The same number is used for the on-screen invoice, generated PDF, and MySQL record. It remains unchanged while a save is retried, and a new number is reserved only after the invoice is saved and the bill form is reset.

## Build

```bash
cd "Billing Management System"
./mvnw clean package
```

The Maven build produces Java classes and packaged resources under `target/`.

## Known implementation notes

- Database access uses environment-provided credentials and direct JDBC connections; there is no connection pool.
- Legacy plaintext account records are upgraded only when their users next log in.
- Exception handling is partly limited to console output or generic alerts.
- The shop pincode is currently hard-coded as `841409`.
- Invoice PDF is selected and saved through a file chooser.
- The current invoice-counter file is local to the application working directory.
- The project has no automated test suite or database migration scripts in this repository.
