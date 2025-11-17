-- V3__create_addresses_table.sql
-- Creates the addresses table for storing user shipping and billing addresses

CREATE TABLE addresses (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state_province VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL,
    address_type VARCHAR(50) NOT NULL CHECK (address_type IN ('SHIPPING', 'BILLING')),
    is_default BOOLEAN DEFAULT 0 NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_address
        FOREIGN KEY(user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- Indexes for better query performance
CREATE INDEX idx_addresses_user_id ON addresses(user_id);
CREATE INDEX idx_addresses_user_id_type ON addresses(user_id, address_type);
CREATE INDEX idx_addresses_user_id_default ON addresses(user_id, is_default) WHERE is_default = 1;

-- Note: Timestamp updates are handled by Hibernate's @UpdateTimestamp annotation
