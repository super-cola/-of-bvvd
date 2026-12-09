-- Shift PAID orders across the last 4 calendar days so the Metabase
-- "Revenue per day" chart renders multiple days of sales.
-- Safe to re-run: assigns dates deterministically by id order.

WITH ranked AS (
    SELECT id,
           ROW_NUMBER() OVER (ORDER BY id) AS rn
    FROM customer_order
    WHERE status = 'PAID'
)
UPDATE customer_order o
SET created_at = CURRENT_DATE::timestamp
                 - (((ranked.rn - 1) % 4) * INTERVAL '1 day')
                 + INTERVAL '12 hours'
FROM ranked
WHERE o.id = ranked.id;
