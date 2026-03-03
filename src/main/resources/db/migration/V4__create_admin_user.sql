-- Enable pgcrypto for password hashing
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Create admin user with BCrypt-hashed password (Admin123!)
INSERT INTO users (id, email, password, full_name, is_verified, status, is_deleted, created_at)
VALUES (
    gen_random_uuid(),
    'admin@kvk.app',
    crypt('Admin123!', gen_salt('bf', 10)),
    'KVK Admin',
    true,
    'ACTIVE',
    false,
    now()
) ON CONFLICT (email) DO NOTHING;

-- Assign ADMIN role
INSERT INTO user_roles (id, user_id, role, created_at)
VALUES (
    gen_random_uuid(),
    (SELECT id FROM users WHERE email = 'admin@kvk.app'),
    'ADMIN',
    now()
) ON CONFLICT (user_id) DO NOTHING;
