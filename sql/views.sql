-- Views for Lost & Found Database
-- Provides convenient access to commonly queried data

USE lost_found_db;

-- View: ActiveMatches - Shows all pending matches with full details
CREATE VIEW ActiveMatches AS
SELECT 
    m.match_id,
    m.match_score,
    m.match_status,
    m.matched_at,
    l.item_id as lost_item_id,
    l.item_name as lost_item_name,
    l.description as lost_description,
    l.category as lost_category,
    l.last_known_location,
    l.date_lost,
    lu.username as lost_by_user,
    lu.email as lost_by_email,
    lu.phone_number as lost_by_phone,
    f.found_item_id,
    f.item_name as found_item_name,
    f.description as found_description,
    f.category as found_category,
    f.location_found,
    f.date_found,
    fu.username as found_by_user,
    fu.email as found_by_email,
    fu.phone_number as found_by_phone
FROM Matches m
JOIN LostItems l ON m.lost_id = l.item_id
JOIN FoundItems f ON m.found_id = f.found_item_id
JOIN Users lu ON l.user_id = lu.user_id
JOIN Users fu ON f.user_id = fu.user_id
WHERE m.match_status = 'pending'
ORDER BY m.match_score DESC, m.matched_at DESC;

-- View: ClaimedItems - Shows all items with approved claims
CREATE VIEW ClaimedItems AS
SELECT 
    c.claim_id,
    c.claim_date,
    c.claim_details,
    l.item_name as lost_item_name,
    l.description as lost_description,
    l.category,
    lu.username as owner_name,
    lu.email as owner_email,
    f.item_name as found_item_name,
    f.location_found,
    fu.username as finder_name,
    fu.email as finder_email,
    cu.username as claimer_name,
    cu.email as claimer_email
FROM Claims c
LEFT JOIN LostItems l ON c.lost_item_id = l.item_id
LEFT JOIN FoundItems f ON c.found_item_id = f.found_item_id
LEFT JOIN Users lu ON l.user_id = lu.user_id
LEFT JOIN Users fu ON f.user_id = fu.user_id
JOIN Users cu ON c.claimer_user_id = cu.user_id
WHERE c.status = 'approved';

-- View: UserActivityReport - Summary of user activities
CREATE VIEW UserActivityReport AS
SELECT 
    u.user_id,
    u.username,
    u.email,
    u.registration_date,
    COALESCE(lost_count.count, 0) as total_lost_items,
    COALESCE(found_count.count, 0) as total_found_items,
    COALESCE(claim_count.count, 0) as total_claims,
    COALESCE(match_count.count, 0) as total_matches
FROM Users u
LEFT JOIN (
    SELECT user_id, COUNT(*) as count 
    FROM LostItems 
    GROUP BY user_id
) lost_count ON u.user_id = lost_count.user_id
LEFT JOIN (
    SELECT user_id, COUNT(*) as count 
    FROM FoundItems 
    GROUP BY user_id
) found_count ON u.user_id = found_count.user_id
LEFT JOIN (
    SELECT claimer_user_id, COUNT(*) as count 
    FROM Claims 
    GROUP BY claimer_user_id
) claim_count ON u.user_id = claim_count.claimer_user_id
LEFT JOIN (
    SELECT l.user_id, COUNT(*) as count
    FROM Matches m
    JOIN LostItems l ON m.lost_id = l.item_id
    GROUP BY l.user_id
    UNION ALL
    SELECT f.user_id, COUNT(*) as count
    FROM Matches m
    JOIN FoundItems f ON m.found_id = f.found_item_id
    GROUP BY f.user_id
) match_count ON u.user_id = match_count.user_id;

-- View: HighValueLostItems - Items that might be valuable based on description keywords
CREATE VIEW HighValueLostItems AS
SELECT 
    l.item_id,
    l.item_name,
    l.description,
    l.category,
    l.last_known_location,
    l.date_lost,
    l.status,
    u.username,
    u.email,
    u.phone_number,
    CASE 
        WHEN l.description REGEXP '(gold|silver|diamond|expensive|valuable|precious|jewelry|watch|ring|necklace|laptop|phone|iphone|samsung|tablet|camera)' THEN 'High'
        WHEN l.description REGEXP '(wallet|purse|bag|keys|documents|passport|license)' THEN 'Medium'
        ELSE 'Low'
    END as estimated_value
FROM LostItems l
JOIN Users u ON l.user_id = u.user_id
WHERE l.status = 'lost'
ORDER BY 
    CASE estimated_value 
        WHEN 'High' THEN 1 
        WHEN 'Medium' THEN 2 
        ELSE 3 
    END,
    l.date_lost DESC;