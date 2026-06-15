CREATE TABLE family_groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE group_members (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES family_groups(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL,
    role_in_group VARCHAR(30) NOT NULL,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_group_member UNIQUE (group_id, user_id)
);

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(30) NOT NULL,
    owner_id BIGINT NOT NULL,
    group_id BIGINT REFERENCES family_groups(id) ON DELETE CASCADE,
    is_default BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    type VARCHAR(30) NOT NULL,
    date DATE NOT NULL,
    description VARCHAR(500),
    category_id BIGINT NOT NULL REFERENCES categories(id),
    user_id BIGINT NOT NULL,
    group_id BIGINT REFERENCES family_groups(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_group_members_user_id ON group_members(user_id);
CREATE INDEX idx_categories_owner_id ON categories(owner_id);
CREATE INDEX idx_categories_group_id ON categories(group_id);
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_group_id ON transactions(group_id);
CREATE INDEX idx_transactions_category_id ON transactions(category_id);
CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_transactions_type ON transactions(type);
