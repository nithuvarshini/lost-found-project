# Testing Documentation - Lost & Found Tracker

This document provides comprehensive testing procedures for the Lost & Found Tracker application.

## Database Testing

### 1. Schema Verification

```sql
-- Verify all tables are created
USE lost_found_db;
SHOW TABLES;

-- Check table structures
DESCRIBE Users;
DESCRIBE LostItems;
DESCRIBE FoundItems;
DESCRIBE Claims;
DESCRIBE Notifications;
DESCRIBE Matches;
DESCRIBE Logs;

-- Verify indexes
SHOW INDEX FROM LostItems;
SHOW INDEX FROM FoundItems;
SHOW INDEX FROM Users;
```

### 2. Stored Procedures Testing

```sql
-- Test AddLostItem procedure
CALL AddLostItem(2, 'Test Phone', 'Black smartphone', 'Electronics', 'Library', '2024-01-15', 'http://example.com/phone.jpg', @item_id, @result);
SELECT @item_id, @result;

-- Test AddFoundItem procedure
CALL AddFoundItem(3, 'Test Wallet', 'Brown leather wallet', 'Personal Items', 'Cafeteria', '2024-01-16', 'http://example.com/wallet.jpg', @found_id, @result);
SELECT @found_id, @result;

-- Test UpdateItemStatus procedure
CALL UpdateItemStatus('LostItems', 1, 'found', 2, @result);
SELECT @result;

-- Test GenerateMatchReport procedure
CALL GenerateMatchReport(30, @total);
SELECT @total;
```

### 3. Triggers Testing

```sql
-- Test logging trigger by inserting a lost item
INSERT INTO LostItems (user_id, item_name, description, category, last_known_location, date_lost)
VALUES (2, 'Test Item for Trigger', 'Testing trigger functionality', 'Other', 'Test Location', '2024-01-20');

-- Check if log entry was created
SELECT * FROM Logs WHERE table_name = 'LostItems' ORDER BY performed_at DESC LIMIT 1;

-- Check if matches were auto-generated
SELECT * FROM Matches ORDER BY matched_at DESC LIMIT 5;
```

### 4. Views Testing

```sql
-- Test ActiveMatches view
SELECT * FROM ActiveMatches LIMIT 10;

-- Test ClaimedItems view
SELECT * FROM ClaimedItems;

-- Test UserActivityReport view
SELECT * FROM UserActivityReport;

-- Test HighValueLostItems view
SELECT * FROM HighValueLostItems LIMIT 10;
```

### 5. Functions Testing

```sql
-- Test GetUserOpenClaims function
SELECT GetUserOpenClaims(2) as open_claims;

-- Test GetUserTotalMatches function
SELECT GetUserTotalMatches(2) as total_matches;
```

## Application Testing

### 1. User Registration & Authentication

#### Test Case 1.1: Valid Registration
1. Launch application
2. Click "Register New Account"
3. Fill in valid details:
   - Username: testuser
   - Email: test@example.com
   - Phone: 555-0123
   - Role: owner
   - Password: password123
   - Confirm Password: password123
4. Click "Register"
5. **Expected**: Success message, return to login screen

#### Test Case 1.2: Invalid Registration
1. Try registering with:
   - Empty username
   - Invalid email format
   - Password mismatch
   - Existing email
2. **Expected**: Appropriate error messages

#### Test Case 1.3: Valid Login
1. Enter valid credentials (admin@lostfound.com / admin123)
2. Click "Login"
3. **Expected**: Dashboard opens with welcome message

#### Test Case 1.4: Invalid Login
1. Enter invalid credentials
2. **Expected**: Error message, password field cleared

### 2. Lost Items Management

#### Test Case 2.1: Add Lost Item
1. Login as any user
2. Click "Lost Items" → "Add Lost Item"
3. Fill in required fields:
   - Item Name: "Test Laptop"
   - Category: Electronics
   - Location: "Computer Lab"
   - Date Lost: Current date
4. Click "Save"
5. **Expected**: Success message, item appears in list

#### Test Case 2.2: Search Lost Items
1. Go to Lost Items
2. Enter search criteria:
   - Category: Electronics
   - Location: Computer
3. Click "Search"
4. **Expected**: Filtered results displayed

#### Test Case 2.3: View Item Details
1. Select an item from the list
2. Click "View Details"
3. **Expected**: Detailed information displayed

#### Test Case 2.4: Update Own Lost Item
1. Login as user who owns a lost item
2. Go to "Lost Items"
3. Select your own item
4. Click "Update Item"
5. Modify item name, category, location, or date
6. Click "Update"
7. **Expected**: Success message, changes reflected in list

#### Test Case 2.5: Unauthorized Update Attempt
1. Login as any user
2. Go to "Lost Items"
3. Select an item owned by another user
4. Click "Update Item"
5. **Expected**: Authorization error message

### 3. Found Items Management

#### Test Case 3.1: Add Found Item
1. Login as any user
2. Click "Found Items" → "Add Found Item"
3. Fill in details for an item similar to a lost item
4. **Expected**: Item added, potential matches generated

#### Test Case 3.2: Create Claim
1. Browse found items
2. Select an item
3. Click "Create Claim"
4. Provide claim details
5. **Expected**: Claim submitted successfully

#### Test Case 3.3: Update Own Found Item
1. Login as user who owns a found item
2. Go to "Found Items"
3. Select your own item
4. Click "Update Item"
5. Modify item name, category, location, or date
6. Click "Update"
7. **Expected**: Success message, changes reflected in list

#### Test Case 3.4: Unauthorized Update Attempt
1. Login as any user
2. Go to "Found Items"
3. Select an item owned by another user
4. Click "Update Item"
5. **Expected**: Authorization error message

### 4. Matching System

#### Test Case 4.1: Auto-Matching
1. Add a lost item with specific category/location
2. Add a found item with matching category/location
3. Check "View Matches"
4. **Expected**: Match appears with appropriate score

#### Test Case 4.2: Match Confirmation
1. Go to "View Matches"
2. Select a match
3. Click "Confirm Match"
4. **Expected**: Match status updated to confirmed

### 5. Claims Management

#### Test Case 5.1: View Claims
1. Login as user who created claims
2. Click "My Claims"
3. **Expected**: List of user's claims displayed

#### Test Case 5.2: Claim Approval (Admin)
1. Login as admin
2. Access pending claims
3. Approve a claim
4. **Expected**: Claim status updated, notifications sent

### 6. Notifications System

#### Test Case 6.1: View Notifications
1. Login as any user
2. Check notification count in menu
3. Click "Notifications" → "View All"
4. **Expected**: List of notifications displayed

#### Test Case 6.2: Mark as Read
1. In notifications view
2. Select unread notification
3. Double-click or click "Mark Selected Read"
4. **Expected**: Notification marked as read

### 7. Admin Functions

#### Test Case 7.1: Admin Panel Access
1. Login as admin user
2. Click "Admin" menu
3. **Expected**: Admin options available

#### Test Case 7.2: View All Matches
1. As admin, click "Admin" → "View All Matches"
2. **Expected**: System-wide matches displayed

## Performance Testing

### 1. Database Performance

```sql
-- Test query performance
EXPLAIN SELECT * FROM ActiveMatches;
EXPLAIN SELECT * FROM LostItems WHERE category = 'Electronics';
EXPLAIN SELECT * FROM FoundItems WHERE location_found LIKE '%park%';

-- Check index usage
SHOW INDEX FROM LostItems;
ANALYZE TABLE LostItems;
```

### 2. Application Performance
1. Add 100+ items and test search response time
2. Generate multiple matches and test loading time
3. Test with multiple concurrent users (if possible)

## Security Testing

### 1. SQL Injection Prevention
1. Try entering SQL commands in search fields
2. **Expected**: No SQL execution, safe handling

### 2. Password Security
1. Check database for plain text passwords
2. **Expected**: Only hashed passwords stored

### 3. Input Validation
1. Try entering invalid data in all forms
2. **Expected**: Appropriate validation messages

## Integration Testing

### 1. Database-Application Integration
1. Perform operations in UI
2. Verify data in database
3. Check triggers and procedures execution

### 2. Cross-Module Testing
1. Add lost item → Check matches → Create claim → Verify notifications
2. **Expected**: Complete workflow functions correctly

## Error Handling Testing

### 1. Database Connection Loss
1. Stop MySQL service during operation
2. **Expected**: Graceful error handling, user notification

### 2. Invalid Data Handling
1. Enter invalid dates, empty required fields
2. **Expected**: Validation errors, no crashes

## Test Data Verification

### Sample Test Queries

```sql
-- Verify sample data loaded correctly
SELECT COUNT(*) FROM Users;
SELECT COUNT(*) FROM LostItems;
SELECT COUNT(*) FROM FoundItems;
SELECT COUNT(*) FROM Claims;
SELECT COUNT(*) FROM Notifications;

-- Check data relationships
SELECT l.item_name, u.username 
FROM LostItems l 
JOIN Users u ON l.user_id = u.user_id;

-- Verify triggers created matches
SELECT COUNT(*) FROM Matches;
SELECT * FROM Matches WHERE match_score > 80;
```

## Regression Testing Checklist

- [ ] User registration and login
- [ ] Add lost items
- [ ] Add found items
- [ ] Update lost items (own items only)
- [ ] Update found items (own items only)
- [ ] Authorization checks for updates
- [ ] Search functionality
- [ ] Auto-matching system
- [ ] Claims creation and management
- [ ] Notifications system
- [ ] Admin functions
- [ ] Database triggers and procedures
- [ ] Views and functions
- [ ] Error handling
- [ ] Security features

## Test Environment Setup

1. Fresh database installation
2. Run all SQL scripts in order
3. Compile and run application
4. Verify all dependencies are available
5. Test with different user roles

## Known Issues & Limitations

1. Image URLs are stored as text (no actual image upload)
2. No email notifications (console notifications only)
3. Limited to single database instance
4. No real-time updates (requires manual refresh)

## Test Results Documentation

For each test case, document:
- Test Date
- Tester Name
- Test Result (Pass/Fail)
- Issues Found
- Screenshots (if applicable)
- Resolution Steps

## Automated Testing (Future Enhancement)

Consider implementing:
- JUnit tests for DAO classes
- Integration tests for database operations
- UI automation tests with tools like TestFX
- Performance benchmarking tests