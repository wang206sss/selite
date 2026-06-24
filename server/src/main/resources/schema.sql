-- 升级 products 表的长文本字段，避免被 tinytext 截断
ALTER TABLE products
  MODIFY COLUMN description LONGTEXT NULL,
  MODIFY COLUMN main_images LONGTEXT NULL,
  MODIFY COLUMN spec_types_data LONGTEXT NULL,
  MODIFY COLUMN spec_values_data LONGTEXT NULL,
  MODIFY COLUMN price_inventory_data LONGTEXT NULL;

-- 添加产品状态字段，用于区分草稿和已发布状态
ALTER TABLE products
  ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'published' COMMENT '产品状态：draft(草稿), published(已发布)';

-- 为status字段添加索引以提高查询性能
CREATE INDEX IF NOT EXISTS idx_products_status ON products(status);

-- 为 (name, status) 添加唯一约束：同一状态下产品名称不可重复
-- 允许一条 draft 与一条 published 使用同名，但不允许同状态重名
ALTER TABLE products
  ADD CONSTRAINT uq_products_name_status UNIQUE (name, status);

-- 短描述（用于管理页状态栏第三行），为空则不显示
ALTER TABLE products
  ADD COLUMN IF NOT EXISTS brief_description VARCHAR(60) NULL;

-- 创建contact_messages表
CREATE TABLE IF NOT EXISTS contact_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    privacy_agreed BOOLEAN NOT NULL,
    created_at DATETIME NOT NULL,
    processed_at DATETIME NULL,
    processed BOOLEAN DEFAULT FALSE,
    processed_by VARCHAR(100) NULL,
    notes TEXT NULL,
    INDEX idx_contact_messages_created_at (created_at),
    INDEX idx_contact_messages_processed (processed)
);


-- 创建艺术家表
CREATE TABLE IF NOT EXISTS artists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    stage_name VARCHAR(120),
    genre VARCHAR(80),
    nationality VARCHAR(80),
    biography TEXT,
    achievements TEXT,
    representative_works TEXT,
    active_years VARCHAR(80),
    image_url VARCHAR(500),
    cover_image_url VARCHAR(500),
    featured_video_url VARCHAR(500),
    tags VARCHAR(255),
    visible BOOLEAN DEFAULT TRUE,
    featured BOOLEAN DEFAULT FALSE,
    sort_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_artists_visible (visible),
    INDEX idx_artists_featured (featured)
);

