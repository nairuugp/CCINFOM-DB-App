USE thrift_shop_db;

-- Reset: clear everything and restart IDs at 1
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE Sale_Transaction;
TRUNCATE TABLE Clothing_Item;
TRUNCATE TABLE Customer;
TRUNCATE TABLE Category;
TRUNCATE TABLE Seller;
SET FOREIGN_KEY_CHECKS = 1;

-- Sellers (Pedro has no items, so he can be deleted in the demo)
INSERT INTO Seller (first_name, last_name, email_address, contact_number, date_registered, street, city, province, postal_code) VALUES
('Maria',  'Santos',     'maria.santos@email.com',     '09171234501', '2026-10-05', '12 Rizal St',       'Quezon City', 'Metro Manila', '1100'),
('Juan',   'Dela Cruz',  'juan.delacruz@email.com',    '09171234502', '2026-10-12', '45 Mabini Ave',     'Manila',      'Metro Manila', '1000'),
('Ana',    'Reyes',      'ana.reyes@email.com',        '09171234503', '2026-10-20', '8 Luna Rd',         'Pasig City',  'Metro Manila', '1600'),
('Pedro',  'Garcia',     'pedro.garcia@email.com',     '09171234504', '2026-11-02', '23 Bonifacio St',   'Makati City', 'Metro Manila', '1200');

-- Categories (Accessories has no items, so it can be deleted in the demo)
INSERT INTO Category (category_name, category_description) VALUES
('Tops',        'Shirts, blouses and tees'),
('Bottoms',     'Pants, jeans and skirts'),
('Dresses',     'Casual and formal dresses'),
('Outerwear',   'Jackets, cardigans and vests'),
('Accessories', 'Bags, belts and hats');

-- Clothing items (status matches the transactions below)
INSERT INTO Clothing_Item (seller_ID, category_ID, item_name, item_description, size, `condition`, price, item_status, date_listed) VALUES
(1, 1, 'Vintage Band Tee',    'Faded black cotton tee',      'M',  'Good',     250.00, 'Sold',      '2026-11-01'),
(1, 2, 'High-Waist Jeans',    'Blue denim, straight cut',    'S',  'Like New', 450.00, 'Sold',      '2026-11-03'),
(2, 1, 'Plaid Flannel Shirt', 'Red and black flannel',       'L',  'Good',     300.00, 'Sold',      '2026-11-05'),
(2, 4, 'Denim Jacket',        'Light wash trucker jacket',   'M',  'Fair',     600.00, 'Sold',      '2026-11-06'),
(3, 3, 'Floral Midi Dress',   'Summer floral print',         'S',  'Like New', 550.00, 'Sold',      '2026-11-08'),
(3, 1, 'White Linen Blouse',  'Lightweight, button-up',      'M',  'Like New', 350.00, 'Sold',      '2026-11-10'),
(1, 3, 'Black Slip Dress',    'Satin finish',                'XS', 'Good',     400.00, 'Reserved',  '2026-11-15'),
(2, 2, 'Cargo Pants',         'Olive green, many pockets',   'L',  'Fair',     320.00, 'Reserved',  '2026-11-18'),
(3, 4, 'Wool Cardigan',       'Cream knit cardigan',         'M',  'Good',     500.00, 'Available', '2026-11-20'),
(1, 1, 'Striped Polo',        'Navy and white stripes',      'L',  'Worn',     150.00, 'Available', '2026-11-22'),
(2, 2, 'Corduroy Skirt',      'Brown, knee length',          'S',  'Good',     280.00, 'Available', '2026-11-25'),
(3, 4, 'Puffer Vest',         'Black, lightly padded',       'M',  'Like New', 650.00, 'Available', '2026-11-28');

-- Customers (Rico has no transactions, so he can be deleted in the demo)
INSERT INTO Customer (first_name, last_name, email_address, contact_number, street, city, province, postal_code, date_registered) VALUES
('Liza',   'Mendoza',     'liza.mendoza@email.com',     '09181234501', '5 Aguinaldo St',  'Cebu City',   'Cebu',          '6000', '2026-10-15'),
('Mark',   'Villanueva',  'mark.villanueva@email.com',  '09181234502', '17 Quezon Blvd',  'Davao City',  'Davao del Sur', '8000', '2026-10-28'),
('Carla',  'Bautista',    'carla.bautista@email.com',   '09181234503', '3 Session Rd',    'Baguio City', 'Benguet',       '2600', '2026-11-10'),
('Rico',   'Aquino',      'rico.aquino@email.com',      '09181234504', '9 Iznart St',     'Iloilo City', 'Iloilo',        '5000', '2026-11-22');

-- Transactions: 5 Paid in December, 1 Paid in November, 1 Pending, 1 Unpaid
INSERT INTO Sale_Transaction (customer_ID, item_ID, sale_date, payment_date, total_amount, payment_status, payment_method) VALUES
(1, 1, '2026-12-02', '2026-12-02', 250.00, 'Paid',    'GCash'),
(2, 2, '2026-12-03', '2026-12-03', 450.00, 'Paid',    'Cash'),
(1, 3, '2026-12-04', '2026-12-04', 300.00, 'Paid',    'GCash'),
(3, 4, '2026-12-05', '2026-12-06', 600.00, 'Paid',    'Bank Transfer'),
(2, 5, '2026-12-06', '2026-12-06', 550.00, 'Paid',    'Credit Card'),
(3, 6, '2026-11-18', '2026-11-18', 350.00, 'Paid',    'Cash'),
(1, 7, '2026-12-07', NULL,         400.00, 'Pending', 'GCash'),
(2, 8, '2026-12-01', NULL,         320.00, 'Unpaid',  'Cash');
