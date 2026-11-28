CREATE DATABASE IF NOT EXISTS thrift_shop_db;
USE thrift_shop_db;

CREATE TABLE Seller (
    seller_ID INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email_address VARCHAR(100) NOT NULL UNIQUE,
    street VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    province VARCHAR(50) NOT NULL,
    postal_code VARCHAR(10) NOT NULL
);

CREATE TABLE Category (
    category_ID INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    category_description TEXT
);

CREATE TABLE Clothing_Item (
    item_ID INT AUTO_INCREMENT PRIMARY KEY,
    seller_ID INT NOT NULL,
    category_ID INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    item_description TEXT,
    size VARCHAR(15) NOT NULL,
    `condition` VARCHAR(30) NOT NULL, 
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    Item_status ENUM('Available', 'Reserved', 'Sold') NOT NULL DEFAULT 'Available',
    date_listed DATE NOT NULL,
    FOREIGN KEY (seller_ID) REFERENCES Seller(seller_ID),
    FOREIGN KEY (category_ID) REFERENCES Category(category_ID)
);

CREATE TABLE Customer (
    customer_ID INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email_address VARCHAR(100) NOT NULL UNIQUE,
    street VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    province VARCHAR(50) NOT NULL,
    postal_code VARCHAR(10) NOT NULL,
    date_registered DATE NOT NULL
);

CREATE TABLE Sale_Transaction (
    transaction_ID INT AUTO_INCREMENT PRIMARY KEY,
    customer_ID INT NOT NULL,
    item_ID INT NOT NULL,
    sale_date DATE NOT NULL,
    payment_date DATE NULL,
    total_amount DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    payment_status ENUM('Pending', 'Paid', 'Unpaid') NOT NULL DEFAULT 'Pending',
    payment_method VARCHAR(30) NOT NULL,
    FOREIGN KEY (customer_ID) REFERENCES Customer(customer_ID),
    FOREIGN KEY (item_ID) REFERENCES Clothing_Item(item_ID)
);
