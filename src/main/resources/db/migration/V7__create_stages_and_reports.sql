-- Part 2: Stages, Reports, and Checklists Migration

CREATE TABLE `stage_checklists`
(
    `id`          BIGINT AUTO_INCREMENT NOT NULL,
    `stage_type`  VARCHAR(50)  NOT NULL,
    `item_order`  INTEGER      NOT NULL,
    `title`       VARCHAR(255) NOT NULL,
    `category`    VARCHAR(255),
    `is_required` TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `project_stages`
(
    `id`                     BIGINT AUTO_INCREMENT NOT NULL,
    `project_id`             VARCHAR(36)  NOT NULL,
    `title`                  VARCHAR(255) NOT NULL,
    `description`            TEXT,
    `status`                 VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    `stage_order`            INTEGER      NOT NULL,
    `amount`                 DOUBLE PRECISION,
    `payment_released`       TINYINT(1)   NOT NULL DEFAULT 0,
    `approved_by_supervisor` TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_project_stages_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `project_stage_checklists`
(
    `id`               BIGINT AUTO_INCREMENT NOT NULL,
    `project_stage_id` BIGINT       NOT NULL,
    `template_id`      BIGINT       NOT NULL,
    `status`           VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    `completed_at`     DATETIME,
    `completed_by`     VARCHAR(36),
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_psc_project_stage_id` FOREIGN KEY (`project_stage_id`) REFERENCES `project_stages` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_psc_template_id` FOREIGN KEY (`template_id`) REFERENCES `stage_checklists` (`id`),
    CONSTRAINT `fk_psc_completed_by` FOREIGN KEY (`completed_by`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `daily_reports`
(
    `id`                VARCHAR(36) NOT NULL,
    `project_id`        VARCHAR(36) NOT NULL,
    `stage_id`          BIGINT      NOT NULL,
    `contractor_id`     VARCHAR(36) NOT NULL,
    `summary_text`      TEXT,
    `status`            VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    `customer_comments` JSON,
    `created_at`        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_daily_reports_project_id` FOREIGN KEY (`project_id`) REFERENCES `projects` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_daily_reports_stage_id` FOREIGN KEY (`stage_id`) REFERENCES `project_stages` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_daily_reports_contractor_id` FOREIGN KEY (`contractor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `daily_report_images`
(
    `id`            BIGINT AUTO_INCREMENT NOT NULL,
    `report_id`     VARCHAR(36) NOT NULL,
    `minio_file_id` BIGINT      NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_dri_report_id` FOREIGN KEY (`report_id`) REFERENCES `daily_reports` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_dri_minio_file_id` FOREIGN KEY (`minio_file_id`) REFERENCES `minio_files` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `report_checklist_items`
(
    `id`                VARCHAR(36) NOT NULL,
    `report_id`         VARCHAR(36) NOT NULL,
    `checklist_item_id` BIGINT      NOT NULL,
    `status`            VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    `comment`           VARCHAR(200),
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_rci_report_id` FOREIGN KEY (`report_id`) REFERENCES `daily_reports` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rci_checklist_item_id` FOREIGN KEY (`checklist_item_id`) REFERENCES `project_stage_checklists` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE `report_checklist_images`
(
    `id`             BIGINT AUTO_INCREMENT NOT NULL,
    `report_item_id` VARCHAR(36) NOT NULL,
    `minio_file_id`  BIGINT      NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_rcimg_report_item_id` FOREIGN KEY (`report_item_id`) REFERENCES `report_checklist_items` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rcimg_minio_file_id` FOREIGN KEY (`minio_file_id`) REFERENCES `minio_files` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;
