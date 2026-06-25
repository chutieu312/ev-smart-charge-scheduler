-- Fix demo user password hash to match demo1234
UPDATE users
SET password = '$2a$10$Ln4qibjKCm/LhqkrRlJM7ed8G/xTnoGWiwk0Ub6FUfAbm8lmPfO5q'
WHERE username = 'demo';

-- Remove any test accounts that may have been created during debugging
DELETE FROM users WHERE username NOT IN ('demo');
