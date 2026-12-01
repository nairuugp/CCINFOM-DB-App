CREATE DATABASE IF NOT EXISTS thrift_shop_db;
USE thrift_shop_db;

CREATE TABLE Seller (
    seller_ID INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email_address VARCHAR(100) UNIQUE NOT NULL,
    contact_number VARCHAR(20) UNIQUE NOT NULL,
    date_registered DATE NOT NULL,
    street VARCHAR(100),
    city VARCHAR(50),
    province VARCHAR(50),
    postal_code VARCHAR(10)
);

CREATE TABLE Category (
    category_ID INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    category_description VARCHAR(255)
);

CREATE TABLE Clothing_Item (
    item_ID INT AUTO_INCREMENT PRIMARY KEY,
    seller_ID INT NOT NULL,
    category_ID INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    item_description VARCHAR(255),
    size VARCHAR(20),
    `condition` VARCHAR(30),
    price DECIMAL(10,2) NOT NULL,
    item_status VARCHAR(20) DEFAULT 'Available',
    date_listed DATE NOT NULL,

    FOREIGN KEY (seller_ID)
        REFERENCES Seller(seller_ID),

    FOREIGN KEY (category_ID)
        REFERENCES Category(category_ID)
);

CREATE TABLE Customer (
    customer_ID INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email_address VARCHAR(100) UNIQUE NOT NULL,
    contact_number VARCHAR(20) UNIQUE NOT NULL,
    street VARCHAR(100),
    city VARCHAR(50),
    province VARCHAR(50),
    postal_code VARCHAR(10),
    date_registered DATE NOT NULL
);

CREATE TABLE Sale_Transaction (
    transaction_ID INT AUTO_INCREMENT PRIMARY KEY,
    customer_ID INT NOT NULL,
    item_ID INT NOT NULL UNIQUE,
    sale_date DATE NOT NULL,
    payment_date DATE,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'Pending',
    payment_method VARCHAR(30),

    FOREIGN KEY (customer_ID)
        REFERENCES Customer(customer_ID),

    FOREIGN KEY (item_ID)
        REFERENCES Clothing_Item(item_ID)
);
