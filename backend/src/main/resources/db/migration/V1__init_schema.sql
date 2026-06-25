-- V1: Initial schema

CREATE TABLE users (
    id       BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email    VARCHAR(200) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE vehicles (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                    VARCHAR(100) NOT NULL,
    model                   VARCHAR(100) NOT NULL,
    battery_capacity_kwh    DOUBLE PRECISION NOT NULL DEFAULT 60,
    current_charge_percent  DOUBLE PRECISION NOT NULL DEFAULT 0,
    target_charge_percent   DOUBLE PRECISION NOT NULL DEFAULT 80,
    max_cost_cap            DOUBLE PRECISION NOT NULL DEFAULT 5.0
);

CREATE TABLE utility_rates (
    id            BIGSERIAL PRIMARY KEY,
    label         VARCHAR(50)      NOT NULL,
    window_start  TIME             NOT NULL,
    window_end    TIME             NOT NULL,
    rate_per_kwh  DOUBLE PRECISION NOT NULL,
    active        BOOLEAN          NOT NULL DEFAULT TRUE
);

CREATE TABLE charging_schedules (
    id                      BIGSERIAL PRIMARY KEY,
    vehicle_id              BIGINT           NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    scheduled_start         TIMESTAMP        NOT NULL,
    scheduled_end           TIMESTAMP        NOT NULL,
    estimated_cost_usd      DOUBLE PRECISION NOT NULL DEFAULT 0,
    target_charge_percent   DOUBLE PRECISION NOT NULL DEFAULT 80,
    status                  VARCHAR(20)      NOT NULL DEFAULT 'PENDING',
    optimizer_note          TEXT
);
