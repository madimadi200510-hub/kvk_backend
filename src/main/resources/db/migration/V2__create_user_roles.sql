CREATE TABLE `user_roles`
(
    `id`         VARCHAR(36) NOT NULL,
    `user_id`    VARCHAR(36) NOT NULL,
    `role`       VARCHAR(20) NOT NULL,
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `uq_user_roles_user_id` UNIQUE (`user_id`),
    CONSTRAINT `fk_user_roles_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;
