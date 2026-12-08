-- =====================================================================
-- WiFi Customer Support Management System - database schema
-- Database: wifi_support_db (PostgreSQL)
-- Safe to run many times: no DROP statements, only IF NOT EXISTS.
-- =====================================================================

-- 1. admins
CREATE TABLE IF NOT EXISTS admins (
    admin_id   SERIAL PRIMARY KEY,
    username   VARCHAR(80)  UNIQUE NOT NULL,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. customers
CREATE TABLE IF NOT EXISTS customers (
    customer_id SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) UNIQUE NOT NULL,
    phone       VARCHAR(20),
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. agents
CREATE TABLE IF NOT EXISTS agents (
    agent_id   SERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) UNIQUE NOT NULL,
    phone      VARCHAR(20),
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. technicians
CREATE TABLE IF NOT EXISTS technicians (
    technician_id SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) UNIQUE NOT NULL,
    phone         VARCHAR(20),
    password      VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. categories
CREATE TABLE IF NOT EXISTS categories (
    category_id   SERIAL PRIMARY KEY,
    category_name VARCHAR(100) UNIQUE NOT NULL,
    description   TEXT,
    active        BOOLEAN DEFAULT TRUE
);

-- 6. tickets
CREATE TABLE IF NOT EXISTS tickets (
    ticket_id     SERIAL PRIMARY KEY,
    customer_id   INTEGER NOT NULL REFERENCES customers(customer_id),
    agent_id      INTEGER REFERENCES agents(agent_id),
    technician_id INTEGER REFERENCES technicians(technician_id),
    category_id   INTEGER NOT NULL REFERENCES categories(category_id),
    description   TEXT NOT NULL,
    priority      VARCHAR(20) NOT NULL,
    status        VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. ticket_history
CREATE TABLE IF NOT EXISTS ticket_history (
    history_id          SERIAL PRIMARY KEY,
    ticket_id           INTEGER NOT NULL REFERENCES tickets(ticket_id),
    action              VARCHAR(50) NOT NULL,
    old_status          VARCHAR(30),
    new_status          VARCHAR(30),
    remarks             TEXT,
    updated_by_role     VARCHAR(30),
    updated_by_id       INTEGER,
    is_customer_visible BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------- Indexes ----------
CREATE INDEX IF NOT EXISTS idx_tickets_customer   ON tickets(customer_id);
CREATE INDEX IF NOT EXISTS idx_tickets_agent      ON tickets(agent_id);
CREATE INDEX IF NOT EXISTS idx_tickets_technician ON tickets(technician_id);
CREATE INDEX IF NOT EXISTS idx_tickets_status     ON tickets(status);
CREATE INDEX IF NOT EXISTS idx_history_ticket     ON ticket_history(ticket_id);

-- Database-level guard for the duplicate-complaint rule:
-- a customer can have only ONE active ticket per category.
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_ticket_per_category
    ON tickets(customer_id, category_id)
    WHERE status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'TECHNICIAN_ASSIGNED');

-- ---------- Initial data ----------
INSERT INTO categories (category_name, description) VALUES
    ('Internet Not Working',   'No internet connection at all'),
    ('Slow Internet Speed',    'Internet works but speed is very low'),
    ('Frequent Disconnection', 'Connection drops again and again'),
    ('Router Problem',         'Router not powering on, lights blinking, hardware issue'),
    ('WiFi Configuration',     'WiFi name/password change, setup or configuration help'),
    ('Other',                  'Any other WiFi or internet problem')
ON CONFLICT (category_name) DO NOTHING;

-- The single administrator account (simple academic project: plain-text password)
INSERT INTO admins (username, password) VALUES ('admin', 'admin123')
ON CONFLICT (username) DO NOTHING;

-- One demo support agent and one demo technician (admin can add more from the dashboard)
INSERT INTO agents (name, email, phone, password) VALUES
    ('Rahul Agent', 'agent@wifi.com', '9000000001', 'agent123')
ON CONFLICT (email) DO NOTHING;

INSERT INTO technicians (name, email, phone, password) VALUES
    ('Amit Technician', 'tech@wifi.com', '9000000002', 'tech123')
ON CONFLICT (email) DO NOTHING;
