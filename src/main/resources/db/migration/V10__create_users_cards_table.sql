CREATE TABLE users_cards (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    card_token VARCHAR(255),
    masked_pan VARCHAR(20),
    card_brand VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_cards_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
)  ENGINE = InnoDB
   DEFAULT CHARSET = utf8mb4;
