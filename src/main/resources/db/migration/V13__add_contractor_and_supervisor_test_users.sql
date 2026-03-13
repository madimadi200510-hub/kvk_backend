-- Add contractor and supervisor test users
-- contractor@mail.com / Test123!
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `full_name`, `is_verified`, `status`, `is_deleted`, `created_at`)
VALUES (
    UUID(),
    'contractor@mail.com',
    '$2b$10$rupstqVnmUuv8Q4xV8m0he1F8ch/H2wCMhPafwevbAMv2/IRQSZ7C',
    'Test Contractor',
    1,
    'ACTIVE',
    0,
    NOW()
);

-- supervisor@mail.com / Test123!
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `full_name`, `is_verified`, `status`, `is_deleted`, `created_at`)
VALUES (
    UUID(),
    'supervisor@mail.com',
    '$2b$10$rupstqVnmUuv8Q4xV8m0he1F8ch/H2wCMhPafwevbAMv2/IRQSZ7C',
    'Test Supervisor',
    1,
    'ACTIVE',
    0,
    NOW()
);

-- Assign roles
-- Assign CONTRACTOR role to contractor@mail.com
INSERT IGNORE INTO `user_roles` (`id`, `user_id`, `role`, `created_at`)
SELECT UUID(), `id`, 'CONTRACTOR', NOW()
FROM `users`
WHERE `email` = 'contractor@mail.com';

-- Assign SUPERVISOR role to supervisor@mail.com
INSERT IGNORE INTO `user_roles` (`id`, `user_id`, `role`, `created_at`)
SELECT UUID(), `id`, 'SUPERVISOR', NOW()
FROM `users`
WHERE `email` = 'supervisor@mail.com';
