-- H2 测试数据库初始化脚本
CREATE TABLE IF NOT EXISTS nx_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    nickname VARCHAR(100),
    avatar VARCHAR(500),
    role VARCHAR(20) NOT NULL DEFAULT 'farmer',
    expertise VARCHAR(500),
    introduction TEXT,
    expert_status INT DEFAULT 0,
    province VARCHAR(50),
    city VARCHAR(50),
    crops VARCHAR(500),
    points INT DEFAULT 0,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
);

CREATE TABLE IF NOT EXISTS nx_crop (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    icon VARCHAR(500),
    planting_season VARCHAR(200),
    growth_cycle INT,
    description TEXT,
    sort_order INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_pest_disease (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    crop_id BIGINT,
    crop_name VARCHAR(100),
    type VARCHAR(20),
    alias VARCHAR(200),
    symptoms TEXT,
    occurrence_rule TEXT,
    harm_part VARCHAR(100),
    images TEXT,
    view_count INT DEFAULT 0,
    search_count INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_control_method (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pest_disease_id BIGINT NOT NULL,
    method_type INT,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    pesticide_name VARCHAR(200),
    dosage VARCHAR(200),
    safety_interval INT,
    precautions TEXT,
    sort_order INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_diagnosis_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    image_url VARCHAR(500),
    crop_type VARCHAR(100),
    disease_name VARCHAR(200),
    disease_id BIGINT,
    confidence DOUBLE,
    severity INT,
    suggestion TEXT,
    cost_time BIGINT,
    feedback INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_consultation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id BIGINT,
    farmer_name VARCHAR(50),
    expert_id BIGINT,
    expert_name VARCHAR(50),
    title VARCHAR(200),
    description TEXT,
    images TEXT,
    status INT DEFAULT 0,
    conclusion TEXT,
    prescription TEXT,
    rating INT,
    review VARCHAR(500),
    fee INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_knowledge_article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content CLOB,
    summary VARCHAR(500),
    cover_image VARCHAR(500),
    category VARCHAR(50),
    crop_id BIGINT,
    crop_name VARCHAR(100),
    pest_disease_id BIGINT,
    source VARCHAR(200),
    author VARCHAR(100),
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    collect_count INT DEFAULT 0,
    publish_status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_forum_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    title VARCHAR(200) NOT NULL,
    content CLOB,
    images TEXT,
    category VARCHAR(50) DEFAULT 'qa',
    like_count INT DEFAULT 0,
    collect_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    view_count INT DEFAULT 0,
    is_resolved TINYINT DEFAULT 0,
    points INT DEFAULT 0,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_forum_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    content TEXT NOT NULL,
    parent_id BIGINT DEFAULT 0,
    like_count INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nx_post_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_like_user_post (user_id, post_id)
);

CREATE TABLE IF NOT EXISTS nx_post_collect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_collect_user_post (user_id, post_id)
);
