CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE travel_plans (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200),
    destination VARCHAR(200) NOT NULL,
    days INT NOT NULL,
    budget DECIMAL(12,2),
    preferences JSONB,
    raw_input TEXT,
    ai_response JSONB,
    user_id BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE plan_days (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES travel_plans(id) ON DELETE CASCADE,
    day_number INT NOT NULL,
    theme VARCHAR(200),
    notes TEXT
);

CREATE TABLE plan_items (
    id BIGSERIAL PRIMARY KEY,
    day_id BIGINT NOT NULL REFERENCES plan_days(id) ON DELETE CASCADE,
    time_slot VARCHAR(20),
    activity VARCHAR(500) NOT NULL,
    location_name VARCHAR(200),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    notes TEXT,
    estimated_cost DECIMAL(10,2),
    actual_cost DECIMAL(10,2),
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE plan_collaborators (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES travel_plans(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    role VARCHAR(20) NOT NULL DEFAULT 'EDITOR',
    joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(plan_id, user_id)
);

CREATE INDEX idx_travel_plans_user_id ON travel_plans(user_id);
CREATE INDEX idx_plan_days_plan_id ON plan_days(plan_id);
CREATE INDEX idx_plan_items_day_id ON plan_items(day_id);
CREATE INDEX idx_plan_collaborators_plan_id ON plan_collaborators(plan_id);
CREATE INDEX idx_plan_collaborators_user_id ON plan_collaborators(user_id);
