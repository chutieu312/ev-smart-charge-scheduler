-- V2: Seed utility rate windows (typical US Time-of-Use tariff)

INSERT INTO utility_rates (label, window_start, window_end, rate_per_kwh, active) VALUES
    ('Off-Peak Night',  '23:00', '06:00', 0.08,  TRUE),
    ('Off-Peak Morning','06:00', '09:00', 0.10,  TRUE),
    ('Mid-Peak',        '09:00', '17:00', 0.18,  TRUE),
    ('On-Peak Evening', '17:00', '21:00', 0.32,  TRUE),
    ('Mid-Peak Night',  '21:00', '23:00', 0.15,  TRUE);

-- Demo user: password = "demo1234"
INSERT INTO users (username, email, password) VALUES
    ('demo', 'demo@chargescape.dev',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyMCMjkKy');

-- Demo vehicle
INSERT INTO vehicles (user_id, name, model, battery_capacity_kwh, current_charge_percent, target_charge_percent, max_cost_cap)
VALUES (1, 'My Tesla', 'Model 3 LR', 82.0, 30.0, 80.0, 5.00);
