-- V2__seed_initial_roles_and_permissions.sql
-- Seeds initial roles and permissions for the User Service

-- Seed Roles
INSERT OR IGNORE INTO roles (name, description, created_at, updated_at) VALUES
('ROLE_USER', 'Standard authenticated user role', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT OR IGNORE INTO roles (name, description, created_at, updated_at) VALUES
('ROLE_ADMIN', 'Administrator role with full system access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Seed Permissions
INSERT OR IGNORE INTO permissions (name, description, created_at, updated_at) VALUES
('PROFILE_READ_SELF', 'Allows reading own user profile', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('PROFILE_UPDATE_SELF', 'Allows updating own user profile', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('ADDRESS_MANAGE_SELF', 'Allows managing own addresses', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('USER_READ_ALL', 'Allows reading all user profiles', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('USER_UPDATE_ANY', 'Allows updating any user profile', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('USER_MANAGE_ROLES', 'Allows managing user roles', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('ADDRESS_READ_ALL', 'Allows reading all user addresses', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Link ROLE_USER to its permissions
INSERT OR IGNORE INTO role_permissions (role_id, permission_id)
SELECT
    (SELECT id FROM roles WHERE name = 'ROLE_USER'),
    p.id
FROM permissions p
WHERE p.name IN (
    'PROFILE_READ_SELF',
    'PROFILE_UPDATE_SELF',
    'ADDRESS_MANAGE_SELF'
);

-- Link ROLE_ADMIN to its permissions (admin gets all permissions)
INSERT OR IGNORE INTO role_permissions (role_id, permission_id)
SELECT
    (SELECT id FROM roles WHERE name = 'ROLE_ADMIN'),
    p.id
FROM permissions p
WHERE p.name IN (
    'USER_READ_ALL',
    'USER_UPDATE_ANY',
    'USER_MANAGE_ROLES',
    'ADDRESS_READ_ALL',
    -- Admin also gets user-level permissions
    'PROFILE_READ_SELF',
    'PROFILE_UPDATE_SELF',
    'ADDRESS_MANAGE_SELF'
);
