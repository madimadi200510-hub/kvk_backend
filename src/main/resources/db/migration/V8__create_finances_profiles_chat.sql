-- Part 3: Finances, Profiles, Disputes, Chat & Notifications Migration

CREATE TABLE `wallet_entries`
(
    `id`            VARCHAR(36)      NOT NULL,
    `contractor_id` VARCHAR(36)      NOT NULL,
    `project_id`    VARCHAR(36),
    `stage_id`      BIGINT,
    `amount`        DOUBLE PRECISION NOT NULL,
    `entry_type`    VARCHAR(30)      NOT NULL,
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_wallet_entries_contractor_id` FOREIGN KEY (`contractor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_wallet_entries_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wallet_entries_stage_id` FOREIGN KEY (`stage_id`) REFERENCES `project_stages` (`id`) ON DELETE SET NULL
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `payments`
(
    `id`          VARCHAR(36)      NOT NULL,
    `sender_id`   VARCHAR(36)      NOT NULL,
    `receiver_id` VARCHAR(36)      NOT NULL,
    `project_id`  VARCHAR(36)      NOT NULL,
    `amount`      DOUBLE PRECISION NOT NULL,
    `status`      VARCHAR(30)      NOT NULL DEFAULT 'PENDING',
    `created_at`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_payments_sender_id` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_payments_receiver_id` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_payments_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `contractor_profiles`
(
    `id`          BIGINT AUTO_INCREMENT NOT NULL,
    `user_id`     VARCHAR(36)           NOT NULL,
    `rating`      DOUBLE PRECISION      DEFAULT 0.0,
    `experience`  VARCHAR(255),
    `description` TEXT,
    PRIMARY KEY (`id`),
    CONSTRAINT `uq_contractor_profiles_user_id` UNIQUE (`user_id`),
    CONSTRAINT `fk_contractor_profiles_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `contractor_specializations`
(
    `id`   BIGINT AUTO_INCREMENT NOT NULL,
    `name` VARCHAR(255)          NOT NULL UNIQUE,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `contractor_profile_spec_links`
(
    `id`                BIGINT AUTO_INCREMENT NOT NULL,
    `profile_id`        BIGINT                NOT NULL,
    `specialization_id` BIGINT                NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_cpsl_profile_id` FOREIGN KEY (`profile_id`) REFERENCES `contractor_profiles` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cpsl_specialization_id` FOREIGN KEY (`specialization_id`) REFERENCES `contractor_specializations` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `disputes`
(
    `id`                 VARCHAR(36) NOT NULL,
    `project_id`         VARCHAR(36) NOT NULL,
    `initiator_id`       VARCHAR(36) NOT NULL,
    `reason`             TEXT        NOT NULL,
    `status`             VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    `resolution_comment` TEXT,
    `resolved_by_id`     VARCHAR(36),
    `created_at`         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `resolved_at`        DATETIME,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_disputes_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_disputes_initiator_id` FOREIGN KEY (`initiator_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_disputes_resolved_by_id` FOREIGN KEY (`resolved_by_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `chat_messages`
(
    `id`           BIGINT AUTO_INCREMENT NOT NULL,
    `project_id`   VARCHAR(36)           NOT NULL,
    `sender_id`    VARCHAR(36)           NOT NULL,
    `sender_role`  VARCHAR(30)           NOT NULL,
    `text`         TEXT                  NOT NULL,
    `is_moderated` TINYINT(1)            NOT NULL DEFAULT 0,
    `created_at`   DATETIME              NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_chat_messages_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_chat_messages_sender_id` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `app_notifications`
(
    `id`         BIGINT AUTO_INCREMENT NOT NULL,
    `user_id`    VARCHAR(36)           NOT NULL,
    `title`      VARCHAR(255)          NOT NULL,
    `message`    TEXT                  NOT NULL,
    `type`       VARCHAR(30)           NOT NULL,
    `is_read`    TINYINT(1)            NOT NULL DEFAULT 0,
    `deep_link`  VARCHAR(255),
    `created_at` DATETIME              NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_app_notifications_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;
