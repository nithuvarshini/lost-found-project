-- Stored Procedures for Lost & Found Database
-- Handles business logic operations with proper error handling

USE lost_found_db;

DELIMITER //

-- Procedure: Add a new lost item with validation
CREATE PROCEDURE AddLostItem(
    IN p_user_id INT,
    IN p_item_name VARCHAR(255),
    IN p_description TEXT,
    IN p_category VARCHAR(100),
    IN p_last_known_location VARCHAR(255),
    IN p_date_lost DATE,
    IN p_image_url VARCHAR(500),
    OUT p_item_id INT,
    OUT p_result VARCHAR(100)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = 'ERROR: Failed to add lost item';
        SET p_item_id = -1;
    END;
    
    START TRANSACTION;
    
    -- Validate input
    IF p_item_name IS NULL OR p_item_name = '' THEN
        SET p_result = 'ERROR: Item name is required';
        SET p_item_id = -1;
        ROLLBACK;
    ELSE
        INSERT INTO LostItems (user_id, item_name, description, category, 
                              last_known_location, date_lost, image_url)
        VALUES (p_user_id, p_item_name, p_description, p_category,
                p_last_known_location, p_date_lost, p_image_url);
        
        SET p_item_id = LAST_INSERT_ID();
        SET p_result = 'SUCCESS: Lost item added successfully';
        COMMIT;
    END IF;
END//

-- Procedure: Add a new found item with validation
CREATE PROCEDURE AddFoundItem(
    IN p_user_id INT,
    IN p_item_name VARCHAR(255),
    IN p_description TEXT,
    IN p_category VARCHAR(100),
    IN p_location_found VARCHAR(255),
    IN p_date_found DATE,
    IN p_image_url VARCHAR(500),
    OUT p_found_item_id INT,
    OUT p_result VARCHAR(100)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = 'ERROR: Failed to add found item';
        SET p_found_item_id = -1;
    END;
    
    START TRANSACTION;
    
    -- Validate input
    IF p_item_name IS NULL OR p_item_name = '' THEN
        SET p_result = 'ERROR: Item name is required';
        SET p_found_item_id = -1;
        ROLLBACK;
    ELSE
        INSERT INTO FoundItems (user_id, item_name, description, category,
                               location_found, date_found, image_url)
        VALUES (p_user_id, p_item_name, p_description, p_category,
                p_location_found, p_date_found, p_image_url);
        
        SET p_found_item_id = LAST_INSERT_ID();
        SET p_result = 'SUCCESS: Found item added successfully';
        COMMIT;
    END IF;
END//

-- Procedure: Update item status with logging
CREATE PROCEDURE UpdateItemStatus(
    IN p_table_name VARCHAR(20),
    IN p_item_id INT,
    IN p_new_status VARCHAR(20),
    IN p_user_id INT,
    OUT p_result VARCHAR(100)
)
BEGIN
    DECLARE v_old_status VARCHAR(20);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = 'ERROR: Failed to update item status';
    END;
    
    START TRANSACTION;
    
    IF p_table_name = 'LostItems' THEN
        SELECT status INTO v_old_status FROM LostItems WHERE item_id = p_item_id;
        UPDATE LostItems SET status = p_new_status WHERE item_id = p_item_id;
    ELSEIF p_table_name = 'FoundItems' THEN
        SELECT status INTO v_old_status FROM FoundItems WHERE found_item_id = p_item_id;
        UPDATE FoundItems SET status = p_new_status WHERE found_item_id = p_item_id;
    ELSE
        SET p_result = 'ERROR: Invalid table name';
        ROLLBACK;
    END IF;
    
    -- Log the status change
    INSERT INTO Logs (action_type, table_name, record_id, old_value, new_value, performed_by)
    VALUES ('STATUS_UPDATE', p_table_name, p_item_id,
            JSON_OBJECT('status', v_old_status),
            JSON_OBJECT('status', p_new_status),
            p_user_id);
    
    SET p_result = 'SUCCESS: Status updated successfully';
    COMMIT;
END//

-- Procedure: Generate match report using cursor
CREATE PROCEDURE GenerateMatchReport(
    IN p_days_back INT,
    OUT p_total_matches INT
)
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_match_id INT;
    DECLARE v_lost_name VARCHAR(255);
    DECLARE v_found_name VARCHAR(255);
    DECLARE v_score DECIMAL(5,2);
    DECLARE v_status VARCHAR(20);
    
    -- Cursor to iterate through matches
    DECLARE match_cursor CURSOR FOR
        SELECT m.match_id, l.item_name, f.item_name, m.match_score, m.match_status
        FROM Matches m
        JOIN LostItems l ON m.lost_id = l.item_id
        JOIN FoundItems f ON m.found_id = f.found_item_id
        WHERE m.matched_at >= DATE_SUB(CURDATE(), INTERVAL p_days_back DAY);
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Create temporary table for report
    DROP TEMPORARY TABLE IF EXISTS temp_match_report;
    CREATE TEMPORARY TABLE temp_match_report (
        match_id INT,
        lost_item_name VARCHAR(255),
        found_item_name VARCHAR(255),
        match_score DECIMAL(5,2),
        match_status VARCHAR(20)
    );
    
    SET p_total_matches = 0;
    
    OPEN match_cursor;
    
    read_loop: LOOP
        FETCH match_cursor INTO v_match_id, v_lost_name, v_found_name, v_score, v_status;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        INSERT INTO temp_match_report VALUES (v_match_id, v_lost_name, v_found_name, v_score, v_status);
        SET p_total_matches = p_total_matches + 1;
    END LOOP;
    
    CLOSE match_cursor;
    
    -- Return the report data
    SELECT * FROM temp_match_report ORDER BY match_score DESC;
END//

DELIMITER ;

-- Function: Get user's open claims count
DELIMITER //
CREATE FUNCTION GetUserOpenClaims(p_user_id INT) 
RETURNS INT
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE claim_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO claim_count
    FROM Claims
    WHERE claimer_user_id = p_user_id AND status = 'pending';
    
    RETURN claim_count;
END//

-- Function: Get user's total matches
CREATE FUNCTION GetUserTotalMatches(p_user_id INT)
RETURNS INT
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE match_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO match_count
    FROM Matches m
    JOIN LostItems l ON m.lost_id = l.item_id
    WHERE l.user_id = p_user_id
    
    UNION ALL
    
    SELECT COUNT(*)
    FROM Matches m
    JOIN FoundItems f ON m.found_id = f.found_item_id
    WHERE f.user_id = p_user_id;
    
    RETURN match_count;
END//

DELIMITER ;