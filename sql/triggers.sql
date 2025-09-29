-- Triggers for Lost & Found Database
-- Handles logging and auto-matching functionality

USE lost_found_db;

DELIMITER //

-- Trigger: Log insertions to LostItems table
CREATE TRIGGER tr_lost_items_insert
AFTER INSERT ON LostItems
FOR EACH ROW
BEGIN
    INSERT INTO Logs (action_type, table_name, record_id, new_value, performed_by)
    VALUES ('INSERT', 'LostItems', NEW.item_id, 
            JSON_OBJECT('item_name', NEW.item_name, 'category', NEW.category, 
                       'location', NEW.last_known_location, 'status', NEW.status),
            NEW.user_id);
    
    -- Auto-match with found items
    INSERT INTO Matches (lost_id, found_id, match_score)
    SELECT NEW.item_id, f.found_item_id, 
           CASE 
               WHEN NEW.category = f.category AND NEW.last_known_location = f.location_found THEN 90.0
               WHEN NEW.category = f.category THEN 70.0
               WHEN NEW.last_known_location = f.location_found THEN 60.0
               ELSE 30.0
           END as score
    FROM FoundItems f
    WHERE f.status = 'found'
      AND (NEW.category = f.category 
           OR NEW.last_known_location = f.location_found
           OR NEW.item_name LIKE CONCAT('%', f.item_name, '%')
           OR f.item_name LIKE CONCAT('%', NEW.item_name, '%'))
      AND ABS(DATEDIFF(NEW.date_lost, f.date_found)) <= 30;
END//

-- Trigger: Log insertions to FoundItems table
CREATE TRIGGER tr_found_items_insert
AFTER INSERT ON FoundItems
FOR EACH ROW
BEGIN
    INSERT INTO Logs (action_type, table_name, record_id, new_value, performed_by)
    VALUES ('INSERT', 'FoundItems', NEW.found_item_id,
            JSON_OBJECT('item_name', NEW.item_name, 'category', NEW.category,
                       'location', NEW.location_found, 'status', NEW.status),
            NEW.user_id);
    
    -- Auto-match with lost items
    INSERT INTO Matches (lost_id, found_id, match_score)
    SELECT l.item_id, NEW.found_item_id,
           CASE 
               WHEN l.category = NEW.category AND l.last_known_location = NEW.location_found THEN 90.0
               WHEN l.category = NEW.category THEN 70.0
               WHEN l.last_known_location = NEW.location_found THEN 60.0
               ELSE 30.0
           END as score
    FROM LostItems l
    WHERE l.status = 'lost'
      AND (l.category = NEW.category 
           OR l.last_known_location = NEW.location_found
           OR l.item_name LIKE CONCAT('%', NEW.item_name, '%')
           OR NEW.item_name LIKE CONCAT('%', l.item_name, '%'))
      AND ABS(DATEDIFF(l.date_lost, NEW.date_found)) <= 30;
END//

-- Trigger: Log updates to Claims table
CREATE TRIGGER tr_claims_update
AFTER UPDATE ON Claims
FOR EACH ROW
BEGIN
    INSERT INTO Logs (action_type, table_name, record_id, old_value, new_value, performed_by)
    VALUES ('UPDATE', 'Claims', NEW.claim_id,
            JSON_OBJECT('status', OLD.status),
            JSON_OBJECT('status', NEW.status),
            NEW.claimer_user_id);
    
    -- Create notification when claim status changes
    IF OLD.status != NEW.status THEN
        INSERT INTO Notifications (user_id, message, notification_type)
        VALUES (NEW.claimer_user_id, 
                CONCAT('Your claim has been ', NEW.status),
                'claim_update');
    END IF;
END//

-- Trigger: Create notification for new matches
CREATE TRIGGER tr_matches_insert
AFTER INSERT ON Matches
FOR EACH ROW
BEGIN
    -- Notify lost item owner
    INSERT INTO Notifications (user_id, message, notification_type)
    SELECT l.user_id, 
           CONCAT('Potential match found for your lost item: ', l.item_name),
           'match_found'
    FROM LostItems l
    WHERE l.item_id = NEW.lost_id;
    
    -- Notify found item owner
    INSERT INTO Notifications (user_id, message, notification_type)
    SELECT f.user_id,
           CONCAT('Your found item may match a lost item: ', f.item_name),
           'match_found'
    FROM FoundItems f
    WHERE f.found_item_id = NEW.found_id;
END//

DELIMITER ;