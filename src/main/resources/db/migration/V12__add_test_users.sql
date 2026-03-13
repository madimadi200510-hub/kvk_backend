-- Add test users
-- test_user@kvk.kz / KVK_demo_2026
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `full_name`, `is_verified`, `status`, `is_deleted`, `created_at`)
VALUES (
    UUID(),
    'test_user@kvk.kz',
    '$2b$10$0klzjysEc5QLS3VX17CbD.qrD83ZMvovzP/Yc5xbXlssPjA4HfPpG',
    'Test User (Supervisor)',
    1,
    'ACTIVE',
    0,
    NOW()
);

-- customer@mail.com / Test123!
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `full_name`, `is_verified`, `status`, `is_deleted`, `created_at`)
VALUES (
    UUID(),
    'customer@mail.com',
    '$2b$10$rupstqVnmUuv8Q4xV8m0he1F8ch/H2wCMhPafwevbAMv2/IRQSZ7C',
    'Test Customer',
    1,
    'ACTIVE',
    0,
    NOW()
);

-- Assign roles
-- Assign SUPERVISOR role to test_user@kvk.kz
INSERT IGNORE INTO `user_roles` (`id`, `user_id`, `role`, `created_at`)
SELECT UUID(), `id`, 'SUPERVISOR', NOW()
FROM `users`
WHERE `email` = 'test_user@kvk.kz';

-- Assign CUSTOMER role to customer@mail.com
INSERT IGNORE INTO `user_roles` (`id`, `user_id`, `role`, `created_at`)
SELECT UUID(), `id`, 'CUSTOMER', NOW()
FROM `users`
WHERE `email` = 'customer@mail.com';
