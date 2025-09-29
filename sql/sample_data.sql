-- Sample Data for Lost & Found Database
-- Provides test data for demonstration and testing

USE lost_found_db;

-- Insert sample users (passwords are bcrypt hashed)
-- Password for all users: password123
INSERT INTO Users (username, email, password_hash, phone_number, role) VALUES
('john_doe', 'john@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '555-0101', 'owner'),
('jane_smith', 'jane@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '555-0102', 'finder'),
('bob_wilson', 'bob@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '555-0103', 'owner'),
('alice_brown', 'alice@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '555-0104', 'finder'),
('charlie_davis', 'charlie@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdLSnqpEt6KtYmhAbYxSvs6UzpQYHy', '555-0105', 'owner');

-- Insert sample lost items
INSERT INTO LostItems (user_id, item_name, description, category, last_known_location, date_lost, image_url) VALUES
(2, 'iPhone 14 Pro', 'Black iPhone 14 Pro with cracked screen protector', 'Electronics', 'Central Park', '2024-01-15', 'https://example.com/iphone.jpg'),
(3, 'Gold Wedding Ring', 'Gold band with small diamond, engraved with "Forever"', 'Jewelry', 'Downtown Mall', '2024-01-20', 'https://example.com/ring.jpg'),
(4, 'Brown Leather Wallet', 'Brown leather wallet with driver license and credit cards', 'Personal Items', 'Coffee Shop on Main St', '2024-01-25', 'https://example.com/wallet.jpg'),
(2, 'Blue Backpack', 'Navy blue Jansport backpack with laptop inside', 'Bags', 'University Library', '2024-02-01', 'https://example.com/backpack.jpg'),
(5, 'Car Keys', 'Toyota keys with red keychain', 'Keys', 'Parking Lot B', '2024-02-05', 'https://example.com/keys.jpg');

-- Insert sample found items
INSERT INTO FoundItems (user_id, item_name, description, category, location_found, date_found, image_url) VALUES
(3, 'Black Smartphone', 'Black iPhone with cracked screen, found in park', 'Electronics', 'Central Park', '2024-01-16', 'https://example.com/found_phone.jpg'),
(4, 'Wedding Ring', 'Gold ring with diamond, found near fountain', 'Jewelry', 'Downtown Mall', '2024-01-21', 'https://example.com/found_ring.jpg'),
(5, 'Leather Wallet', 'Brown wallet with ID cards inside', 'Personal Items', 'Main Street', '2024-01-26', 'https://example.com/found_wallet.jpg'),
(2, 'Backpack', 'Blue backpack with school supplies', 'Bags', 'University Campus', '2024-02-02', 'https://example.com/found_backpack.jpg'),
(3, 'Set of Keys', 'Car keys with Toyota logo', 'Keys', 'Parking Area', '2024-02-06', 'https://example.com/found_keys.jpg');

-- Insert sample claims
INSERT INTO Claims (lost_item_id, found_item_id, claimer_user_id, claim_details, status) VALUES
(1, 1, 2, 'This is my iPhone that I lost in Central Park. I can provide the serial number as proof.', 'pending'),
(2, 2, 3, 'This is my wedding ring. It has our wedding date engraved inside.', 'approved'),
(3, 3, 4, 'This is my wallet. I can describe the contents and provide ID.', 'pending');

-- Insert sample notifications
INSERT INTO Notifications (user_id, message, notification_type, is_read) VALUES
(2, 'Potential match found for your lost iPhone 14 Pro', 'match_found', FALSE),
(3, 'Your claim for the gold wedding ring has been approved', 'claim_update', FALSE),
(4, 'Someone has claimed your found wallet', 'claim_received', TRUE),
(5, 'New lost item matches your found keys', 'match_found', FALSE),
(2, 'Welcome to Lost & Found Tracker!', 'welcome', TRUE);

-- Note: The triggers will automatically create matches when items are inserted
-- The sample data above should trigger automatic matching based on categories and locations