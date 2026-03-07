ALTER TABLE `users`
    ADD COLUMN `status`           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN `is_deleted`       TINYINT(1)   NOT NULL DEFAULT 0,
    ADD COLUMN `referred_by_code` VARCHAR(255),
    ADD COLUMN `target_role`      VARCHAR(50);
