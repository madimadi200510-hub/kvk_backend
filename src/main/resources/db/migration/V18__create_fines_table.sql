CREATE TABLE fines (
    id          VARCHAR(36)    NOT NULL PRIMARY KEY,
    supervisor_id VARCHAR(36)  NOT NULL,
    project_name  VARCHAR(500) NOT NULL,
    reason        VARCHAR(500) NOT NULL,
    amount        DOUBLE       NOT NULL,
    created_at    DATETIME     NOT NULL
)  ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
