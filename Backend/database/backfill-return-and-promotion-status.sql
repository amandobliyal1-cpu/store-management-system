-- Run this once AFTER the updated application has started and Hibernate has
-- added sales_returns.status, requested_by_user_id and approved_by_user_id.
-- Existing return rows were already processed by the previous application,
-- so they must be treated as approved for reporting and quantity validation.
UPDATE sales_returns
SET status = 'APPROVED'
WHERE status IS NULL;

-- Confirm the existing sale status column was preserved. This query is read-only.
SELECT id, status
FROM sales
ORDER BY id;

-- Existing sale items were not created through a festival-promotion workflow.
-- Mark them as ordinary sale lines for consistent API responses.
UPDATE sale_items
SET festival_promotion = 0
WHERE festival_promotion IS NULL;
