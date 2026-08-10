-- Bank Management System Database Script
-- Database Name: bank_management

CREATE DATABASE IF NOT EXISTS bank_management;
USE bank_management;

-- 1. Drop existing tables if they exist (in proper dependency order)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;

-- 2. Create Users Table (for Admin / Employee Login)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Create Customers Table
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    address TEXT,
    id_proof VARCHAR(30) NOT NULL UNIQUE, -- Aadhar / PAN Number
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Create Accounts Table
CREATE TABLE accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    account_type VARCHAR(20) NOT NULL, -- Savings / Current
    balance DOUBLE NOT NULL DEFAULT 0.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- 5. Create Transactions Table
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL, -- Deposit / Withdraw / Transfer
    amount DOUBLE NOT NULL,
    related_account VARCHAR(20) DEFAULT NULL,
    description VARCHAR(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);

-- 6. Insert Default Admin User
-- Credentials: Username = admin, Password = admin123
INSERT INTO users (username, password, full_name) 
VALUES ('admin', 'admin123', 'System Administrator');

-- 7. Insert Sample Customers
INSERT INTO customers (full_name, dob, mobile, email, address, id_proof) 
VALUES 
('Rahul Sharma', '1995-04-12', '9876543210', 'rahul.sharma@example.com', '123 MG Road, Mumbai', 'ABCDE1234F'),
('Priya Patel', '1998-08-25', '9123456789', 'priya.patel@example.com', '45 Park Street, Kolkata', '789012345678');

-- 8. Insert Sample Accounts
INSERT INTO accounts (account_number, customer_id, account_type, balance) 
VALUES 
('ACC1001', 1, 'Savings', 15000.00),
('ACC1002', 2, 'Current', 25000.00);

-- 9. Insert Sample Initial Transactions
INSERT INTO transactions (account_number, transaction_type, amount, description) 
VALUES 
('ACC1001', 'Deposit', 15000.00, 'Initial Deposit'),
('ACC1002', 'Deposit', 25000.00, 'Initial Deposit');
