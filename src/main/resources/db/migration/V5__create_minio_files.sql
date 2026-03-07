CREATE TABLE minio_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    bucket_name VARCHAR(255) NOT NULL,
    object_key VARCHAR(255) NOT NULL UNIQUE,
    access_control VARCHAR(20) NOT NULL,
    upload_status VARCHAR(20) NOT NULL,
    content_type VARCHAR(255),
    size BIGINT,
    original_filename VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
