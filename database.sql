
-- =====================================================
-- ONLINE THRIFT AND RESALE SHOP
-- DATABASE CREATION SCRIPT
-- CCINFOM - DATABASE APPLICATION PROJECT
-- =====================================================


-- =====================================================
-- 1. CREATE DATABASE
-- =====================================================

CREATE DATABASE IF NOT EXISTS thrift_shop_db;

USE thrift_shop_db;

-- =====================================================
-- 2. SELLER TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Seller
(
    seller_ID INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email_address VARCHAR(100) UNIQUE NOT NULL,
    contact_number VARCHAR(20) UNIQUE NOT NULL,
    date_registered DATE NOT NULL DEFAULT (CURRENT_DATE),
    street VARCHAR(100),
    city VARCHAR(50),
    province VARCHAR(50),
    postal_code VARCHAR(10)
);


-- =====================================================
-- 3. CATEGORY TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Category
(
    category_ID INT AUTO_INCREMENT PRIMARY KEY,

    category_name VARCHAR(50) NOT NULL,
    category_description VARCHAR(255)
);


-- =====================================================
-- 4. CUSTOMER TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Customer
(
    customer_ID INT AUTO_INCREMENT PRIMARY KEY,

    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,

    email_address VARCHAR(100) UNIQUE NOT NULL,
    contact_number VARCHAR(20) UNIQUE NOT NULL,

    street VARCHAR(100),
    city VARCHAR(50),
    province VARCHAR(50),
    postal_code VARCHAR(10),

    date_registered DATE NOT NULL DEFAULT (CURRENT_DATE)
);


-- =====================================================
-- 5. CLOTHING ITEM TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Clothing_Item
(
    item_ID INT AUTO_INCREMENT PRIMARY KEY,

    seller_ID INT NOT NULL,
    category_ID INT NOT NULL,

    item_name VARCHAR(100) NOT NULL,
    item_description VARCHAR(255),

    size VARCHAR(20),
    `condition` VARCHAR(30),

    price DECIMAL(10,2) NOT NULL,

    item_status VARCHAR(20) NOT NULL DEFAULT 'Available',

    date_listed DATE NOT NULL,

    CONSTRAINT fk_item_seller
        FOREIGN KEY (seller_ID)
        REFERENCES Seller(seller_ID),

    CONSTRAINT fk_item_category
        FOREIGN KEY (category_ID)
        REFERENCES Category(category_ID)
);


-- =====================================================
-- 6. SALE TRANSACTION TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Sale_Transaction
(
    transaction_ID INT AUTO_INCREMENT PRIMARY KEY,

    customer_ID INT NOT NULL,
    item_ID INT UNIQUE NOT NULL,

    sale_date DATE NOT NULL,

    payment_date DATE,

    total_amount DECIMAL(10,2) NOT NULL,

    payment_status VARCHAR(20) NOT NULL DEFAULT 'Pending',

    payment_method VARCHAR(30),

    CONSTRAINT fk_transaction_customer
        FOREIGN KEY (customer_ID)
        REFERENCES Customer(customer_ID),

    CONSTRAINT fk_transaction_item
        FOREIGN KEY (item_ID)
        REFERENCES Clothing_Item(item_ID)
);


-- =====================================================
-- 7. UPDATE REGISTRATION DATE DEFAULTS
-- =====================================================

ALTER TABLE Seller
MODIFY date_registered DATE NOT NULL DEFAULT (CURRENT_DATE);

ALTER TABLE Customer
MODIFY date_registered DATE NOT NULL DEFAULT (CURRENT_DATE);


-- =====================================================
-- 8. VERIFY DATABASE TABLES
-- =====================================================

SHOW TABLES;


-- =====================================================
-- 9. VERIFY TABLE STRUCTURES
-- =====================================================

DESCRIBE Seller;
DESCRIBE Category;
DESCRIBE Customer;
DESCRIBE Clothing_Item;
DESCRIBE Sale_Transaction;
