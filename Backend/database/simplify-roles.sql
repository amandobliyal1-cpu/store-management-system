-- Run once before deploying the simplified two-role backend.
-- Existing MANAGER accounts become ADMIN because ADMIN now includes manager duties.
UPDATE users SET role = 'ADMIN' WHERE role = 'MANAGER';
