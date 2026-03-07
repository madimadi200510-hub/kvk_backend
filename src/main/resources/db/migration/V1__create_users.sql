CREATE TABLE `users`
(
    `id`         VARCHAR(36)  NOT NULL,
    `email`      VARCHAR(255) NOT NULL UNIQUE,
    `password`   VARCHAR(255) NOT NULL,
    `full_name`  VARCHAR(255) NOT NULL,
    `phone`      VARCHAR(50),
    `avatar_url` TEXT,
    `is_verified` TINYINT(1)  NOT NULL DEFAULT 0,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;
