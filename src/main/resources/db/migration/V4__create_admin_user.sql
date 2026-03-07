-- Create admin user with BCrypt-hashed password (ibK4IHj)
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `full_name`, `is_verified`, `status`, `is_deleted`, `created_at`)
VALUES (
    UUID(),
    'admin@kvk.app',
    '$2a$10$6RZVf4OrT03GGqXvhrGEOu8.xj3a9nSElZzdb1rlAGWCf2fFng7sy',
    'KVK Admin',
    1,
    'ACTIVE',
    0,
    NOW()
);

-- Assign ADMIN role
INSERT IGNORE INTO `user_roles` (`id`, `user_id`, `role`, `created_at`)
SELECT UUID(), `id`, 'ADMIN', NOW()
FROM `users`
WHERE `email` = 'admin@kvk.app';
