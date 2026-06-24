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

-- 插入一些示例数据用于测试
INSERT INTO contact_messages (name, email, phone, subject, message, privacy_agreed, created_at, processed) 
VALUES 
('张三', 'zhangsan@example.com', '13800138000', '产品咨询', '您好，我想咨询一下贵公司的最新产品信息。', true, NOW(), false),
('李四', 'lisi@example.com', '13900139000', '售后服务', '我的萨克斯需要维修，请问如何预约？', true, NOW() - INTERVAL 1 DAY, true),
('王五', 'wangwu@example.com', NULL, '技术支持', '我刚购买的产品有一些操作问题，希望能得到帮助。', true, NOW() - INTERVAL 2 DAY, false);