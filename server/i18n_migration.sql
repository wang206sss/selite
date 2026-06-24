-- ============================================================
-- 多语言附表建表脚本
-- 字符集 utf8mb4, 排序规则 utf8mb4_0900_ai_ci, 引擎 InnoDB
-- ============================================================

-- 商品多语言附表
CREATE TABLE IF NOT EXISTS `product_i18n` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `product_id`    BIGINT       NOT NULL                COMMENT '商品ID',
    `lang_code`     VARCHAR(10)  NOT NULL DEFAULT 'zh'  COMMENT '语言: zh/en/ja/es/pt/fr/ko/it/ru/de',
    `name`          VARCHAR(500) NOT NULL                COMMENT '商品名称',
    `subtitle`      VARCHAR(500) DEFAULT NULL            COMMENT '副标题/卖点',
    `brief`         VARCHAR(2000) DEFAULT NULL           COMMENT '简介(列表展示)',
    `detail`        MEDIUMTEXT   DEFAULT NULL            COMMENT '详情(富文本HTML)',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_lang` (`product_id`, `lang_code`),
    INDEX `idx_lang` (`lang_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品多语言附表';

-- 文章多语言附表
CREATE TABLE IF NOT EXISTS `article_i18n` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `article_id`    BIGINT       NOT NULL                COMMENT '文章ID(对应news表id)',
    `lang_code`     VARCHAR(10)  NOT NULL DEFAULT 'zh'  COMMENT '语言代码',
    `title`         VARCHAR(500) NOT NULL                COMMENT '标题',
    `summary`       VARCHAR(2000) DEFAULT NULL           COMMENT '摘要(列表展示)',
    `content`       MEDIUMTEXT   DEFAULT NULL            COMMENT '正文(富文本HTML)',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_lang` (`article_id`, `lang_code`),
    INDEX `idx_lang` (`lang_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章多语言附表';

-- 分类多语言附表
CREATE TABLE IF NOT EXISTS category_i18n (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_id BIGINT NOT NULL COMMENT '分类ID',
    lang_code VARCHAR(10) NOT NULL DEFAULT 'zh_CN' COMMENT '语言代码',
    name VARCHAR(500) NOT NULL COMMENT '分类名称',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_lang (category_id, lang_code),
    INDEX idx_lang (lang_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分类多语言附表';
