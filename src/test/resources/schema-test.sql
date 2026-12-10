DROP TABLE IF EXISTS file_record;
DROP TABLE IF EXISTS consultation_reply;
DROP TABLE IF EXISTS consultation;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS adoption_application;
DROP TABLE IF EXISTS pet_image;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS pet_category;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT NOT NULL PRIMARY KEY,
    username VARCHAR(20) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    nickname VARCHAR(30) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar_url VARCHAR(500),
    gender VARCHAR(16) NOT NULL DEFAULT 'UNKNOWN',
    bio VARCHAR(255),
    role VARCHAR(16) NOT NULL DEFAULT 'USER',
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    status_remark VARCHAR(255),
    last_login_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_sys_user_test_username ON sys_user (username, deleted);

CREATE TABLE pet_category (
    id BIGINT NOT NULL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    icon_url VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 0,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE pet (
    id BIGINT NOT NULL PRIMARY KEY,
    category_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    breed VARCHAR(50),
    gender VARCHAR(16) NOT NULL DEFAULT 'UNKNOWN',
    age_months INT NOT NULL DEFAULT 0,
    weight_kg DECIMAL(5, 2),
    color VARCHAR(30),
    health_status VARCHAR(24) NOT NULL DEFAULT 'HEALTHY',
    vaccinated TINYINT NOT NULL DEFAULT 0,
    sterilized TINYINT NOT NULL DEFAULT 0,
    description CLOB,
    adoption_requirements CLOB,
    cover_url VARCHAR(500),
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE pet_image (
    id BIGINT NOT NULL PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE adoption_application (
    id BIGINT NOT NULL PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    occupation VARCHAR(50),
    housing_type VARCHAR(16) NOT NULL,
    family_agreed TINYINT NOT NULL DEFAULT 0,
    has_pet_experience TINYINT NOT NULL DEFAULT 0,
    current_pet_description VARCHAR(500),
    daily_care_plan CLOB NOT NULL,
    emergency_plan CLOB NOT NULL,
    accept_home_visit TINYINT NOT NULL DEFAULT 0,
    accept_follow_up TINYINT NOT NULL DEFAULT 0,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    review_remark VARCHAR(500),
    reviewer_id BIGINT,
    reviewed_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE announcement (
    id BIGINT NOT NULL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    summary VARCHAR(255),
    content CLOB NOT NULL,
    cover_url VARCHAR(500),
    pinned TINYINT NOT NULL DEFAULT 0,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMP,
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE consultation (
    id BIGINT NOT NULL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category VARCHAR(24) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    content CLOB NOT NULL,
    visibility VARCHAR(16) NOT NULL DEFAULT 'PUBLIC',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    last_reply_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE consultation_reply (
    id BIGINT NOT NULL PRIMARY KEY,
    consultation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    sender_role VARCHAR(16) NOT NULL,
    content CLOB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE file_record (
    id BIGINT NOT NULL PRIMARY KEY,
    uploader_id BIGINT,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(100) NOT NULL,
    url VARCHAR(500) NOT NULL,
    storage_path VARCHAR(500),
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    purpose VARCHAR(24) NOT NULL DEFAULT 'OTHER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);
