-- Extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Table: Users
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'DEVELOPER', -- 'ADMIN', 'DEVELOPER', 'VIEWER'
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table: Monitored Endpoints
CREATE TABLE IF NOT EXISTS monitored_endpoints (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    name VARCHAR(100) NOT NULL,
    url TEXT NOT NULL,
    http_method VARCHAR(10) NOT NULL DEFAULT 'GET',
    headers JSONB DEFAULT '{}'::jsonb,
    request_body TEXT,
    expected_status_code INT NOT NULL DEFAULT 200,
    check_interval_seconds INT NOT NULL DEFAULT 30,
    timeout_ms INT NOT NULL DEFAULT 5000,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table: Health Check Logs (Time-Series Metric Records)
CREATE TABLE IF NOT EXISTS health_check_logs (
    id BIGSERIAL PRIMARY KEY,
    endpoint_id UUID NOT NULL REFERENCES monitored_endpoints(id) ON DELETE CASCADE,
    status_code INT,
    response_time_ms INT NOT NULL,
    is_successful BOOLEAN NOT NULL,
    error_message TEXT,
    checked_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_health_logs_endpoint_time 
    ON health_check_logs (endpoint_id, checked_at DESC);

-- Table: Incidents
CREATE TABLE IF NOT EXISTS incidents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    endpoint_id UUID NOT NULL REFERENCES monitored_endpoints(id) ON DELETE CASCADE,
    assigned_to UUID REFERENCES users(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- 'OPEN', 'INVESTIGATING', 'RESOLVED'
    severity VARCHAR(20) NOT NULL DEFAULT 'CRITICAL', -- 'CRITICAL', 'WARNING', 'INFO'
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_incidents_endpoint_status 
    ON incidents (endpoint_id, status);

-- Table: Incident Timeline
CREATE TABLE IF NOT EXISTS incident_timeline (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    incident_id UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    message TEXT NOT NULL,
    status_change VARCHAR(30),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table: Alert Configurations
CREATE TABLE IF NOT EXISTS alert_configs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    endpoint_id UUID NOT NULL REFERENCES monitored_endpoints(id) ON DELETE CASCADE,
    channel_type VARCHAR(20) NOT NULL, -- 'SLACK', 'EMAIL', 'WEBHOOK'
    destination TEXT NOT NULL,
    consecutive_failure_threshold INT NOT NULL DEFAULT 3,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- Default Admin User (Password: admin123 - BCrypt hashed)
INSERT INTO users (id, email, password_hash, full_name, role)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'admin@healthmonitor.local',
    '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lR0pEwXU88XJpZkJh1YyvD/Y6rQ6G',
    'Platform Administrator',
    'ADMIN'
) ON CONFLICT (email) DO NOTHING;

-- Initial Demo Monitored Endpoints
INSERT INTO monitored_endpoints (id, created_by, name, url, http_method, expected_status_code, check_interval_seconds, timeout_ms, is_active)
VALUES 
(
    'e0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'Public DNS Service (Google)',
    'https://dns.google/resolve?name=example.com',
    'GET',
    200,
    30,
    3000,
    TRUE
),
(
    'e0000000-0000-0000-0000-000000000002',
    'a0000000-0000-0000-0000-000000000001',
    'GitHub Status API',
    'https://www.githubstatus.com/api/v2/status.json',
    'GET',
    200,
    60,
    5000,
    TRUE
) ON CONFLICT DO NOTHING;
