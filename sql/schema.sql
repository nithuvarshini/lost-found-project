-- Lost & Found Database Schema
-- Creates database and all required tables with proper constraints and indexes

DROP DATABASE IF EXISTS lost_found_db;
CREATE DATABASE lost_found_db;
USE lost_found_db;

-- Users table: stores user account information
CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    role ENUM('owner', 'finder', 'admin') DEFAULT 'owner',
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- LostItems table: stores information about lost items
CREATE TABLE LostItems (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    last_known_location VARCHAR(255),
    date_lost DATE,
    status ENUM('lost', 'found', 'returned') DEFAULT 'lost',
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_location (last_known_location),
    INDEX idx_status (status),
    INDEX idx_date_lost (date_lost)
);

-- FoundItems table: stores information about found items
CREATE TABLE FoundItems (
    found_item_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    location_found VARCHAR(255),
    date_found DATE,
    status ENUM('found', 'claimed', 'returned') DEFAULT 'found',
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_location (location_found),
    INDEX idx_status (status),
    INDEX idx_date_found (date_found)
);

-- Claims table: manages claims for lost/found items
CREATE TABLE Claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    lost_item_id INT,
    found_item_id INT,
    claimer_user_id INT NOT NULL,
    claim_details TEXT,
    claim_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    FOREIGN KEY (lost_item_id) REFERENCES LostItems(item_id) ON DELETE CASCADE,
    FOREIGN KEY (found_item_id) REFERENCES FoundItems(found_item_id) ON DELETE CASCADE,
    FOREIGN KEY (claimer_user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_status (status),
    INDEX idx_claim_date (claim_date)
);

-- Notifications table: stores user notifications
CREATE TABLE Notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50),
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_user_read (user_id, is_read),
    INDEX idx_created_at (created_at)
);

-- Matches table: stores potential matches between lost and found items
CREATE TABLE Matches (
    match_id INT AUTO_INCREMENT PRIMARY KEY,
    lost_id INT NOT NULL,
    found_id INT NOT NULL,
    match_score DECIMAL(5,2) DEFAULT 0.00,
    match_status ENUM('pending', 'confirmed', 'rejected') DEFAULT 'pending',
    matched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (lost_id) REFERENCES LostItems(item_id) ON DELETE CASCADE,
    FOREIGN KEY (found_id) REFERENCES FoundItems(found_item_id) ON DELETE CASCADE,
    INDEX idx_match_status (match_status),
    INDEX idx_matched_at (matched_at),
    UNIQUE KEY unique_match (lost_id, found_id)
);

-- Logs table: audit trail for all database operations
CREATE TABLE Logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    action_type VARCHAR(50) NOT NULL,
    table_name VARCHAR(50) NOT NULL,
    record_id INT,
    old_value JSON,
    new_value JSON,
    performed_by INT,
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (performed_by) REFERENCES Users(user_id) ON DELETE SET NULL,
    INDEX idx_action_type (action_type),
    INDEX idx_table_name (table_name),
    INDEX idx_performed_at (performed_at)
);

-- Create admin user (password: admin123)
INSERT INTO Users (username, email, password_hash, phone_number, role) 
VALUES ('admin', 'admin@lostfound.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '1234567890', 'admin');