CREATE DATABASE IF NOT EXISTS cyber_game;
USE cyber_game;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),
    full_name VARCHAR(100),
    phone VARCHAR(20),
    balance DOUBLE DEFAULT 0,
    role VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS pcs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50),
    area VARCHAR(20),
    config TEXT,
    price_per_hour DOUBLE,
    status VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS foods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    type VARCHAR(20) DEFAULT 'FOOD',
    description TEXT,
    price DOUBLE,
    stock INT
);

CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    pc_id INT,
    start_time DATETIME,
    end_time DATETIME,
    status VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (pc_id) REFERENCES pcs(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    booking_id INT,
    total_price DOUBLE,
    status VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

CREATE TABLE IF NOT EXISTS order_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT,
    food_id INT,
    quantity INT,
    price DOUBLE,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (food_id) REFERENCES foods(id)
);

INSERT INTO users(username, password, full_name, phone, balance, role)
SELECT 'admin', SHA2('123456', 256), 'Admin', '0900000000', 0, 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'admin'
);

INSERT INTO users(username, password, full_name, phone, balance, role)
SELECT 'staff1', SHA2('123456', 256), 'Staff 1', '0911111111', 0, 'STAFF'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'staff1'
);
