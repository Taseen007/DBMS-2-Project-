-- Materialized view for quick availability snapshot
CREATE MATERIALIZED VIEW mv_blood_availability
BUILD IMMEDIATE REFRESH FAST ON DEMAND
AS
SELECT bank_id, blood_type, SUM(units_available) AS total_units
FROM blood_inventory
GROUP BY bank_id, blood_type;
