-- =====================================================================
--  All-in-One No-code Corporate Website Solution - Schema
--  MySQL 8.x / MariaDB 10.11 compatible. Safe to run repeatedly.
-- =====================================================================

CREATE TABLE IF NOT EXISTS admin_user (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(60)  NOT NULL UNIQUE,
    password   VARCHAR(120) NOT NULL,
    name       VARCHAR(60)  NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Key/value settings: brand, hero copy, 3D effect options, company info, contact...
CREATE TABLE IF NOT EXISTS site_setting (
    setting_key   VARCHAR(80) PRIMARY KEY,
    setting_value LONGTEXT,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Home page blocks (drag & drop ordering + on/off switch)
CREATE TABLE IF NOT EXISTS home_section (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(40) NOT NULL UNIQUE,   -- HERO, HIGHLIGHT, MARQUEE, ABOUT, BLOG, CTA ...
    name       VARCHAR(80) NOT NULL,
    visible    TINYINT(1) NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0,
    settings   JSON NULL,                      -- per-section options (titles, limits, effect intensity...)
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Top navigation (order / visibility / label editable by admin)
CREATE TABLE IF NOT EXISTS nav_menu (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(40) NOT NULL UNIQUE,   -- HOME, ABOUT, SERVICES, BLOG, BOARD, CONTACT
    label      VARCHAR(60) NOT NULL,
    url        VARCHAR(200) NOT NULL,
    visible    TINYINT(1) NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Unlimited categories for services / products
CREATE TABLE IF NOT EXISTS category (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(80) NOT NULL,
    slug       VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(300),
    sort_order INT NOT NULL DEFAULT 0,
    visible    TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Service / solution / product catalog
CREATE TABLE IF NOT EXISTS service (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id  BIGINT NULL,
    title        VARCHAR(200) NOT NULL,
    slug         VARCHAR(200) NOT NULL UNIQUE,
    summary      VARCHAR(500),
    content      LONGTEXT,                      -- rich HTML from the editor
    thumbnail    VARCHAR(300),
    gallery      JSON NULL,                     -- array of image urls
    features     JSON NULL,                     -- [{icon,title,desc}]
    specs        JSON NULL,                     -- [{label,value}]
    price        VARCHAR(80),
    options_text VARCHAR(300),
    buy_url      VARCHAR(500),
    buy_label    VARCHAR(80),
    brochure_url VARCHAR(300),
    pdf_include  TINYINT(1) NOT NULL DEFAULT 1, -- include in company brochure PDF
    visible      TINYINT(1) NOT NULL DEFAULT 1,
    sort_order   INT NOT NULL DEFAULT 0,
    view_count   INT NOT NULL DEFAULT 0,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_service_category FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Board posts: NOTICE / PRESS / DOWNLOAD
CREATE TABLE IF NOT EXISTS board_post (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    board_type VARCHAR(20) NOT NULL DEFAULT 'NOTICE',
    title      VARCHAR(300) NOT NULL,
    content    LONGTEXT,
    author     VARCHAR(60) DEFAULT '관리자',
    pinned     TINYINT(1) NOT NULL DEFAULT 0,
    view_count INT NOT NULL DEFAULT 0,
    visible    TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_board_type (board_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Attachments for board posts / services / blog
CREATE TABLE IF NOT EXISTS attachment (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type   VARCHAR(20) NOT NULL,          -- BOARD / SERVICE / BLOG
    target_id     BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_name   VARCHAR(255) NOT NULL,
    content_type  VARCHAR(120),
    file_size     BIGINT DEFAULT 0,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_attachment_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Blog / magazine
CREATE TABLE IF NOT EXISTS blog_post (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(300) NOT NULL,
    slug       VARCHAR(300) NOT NULL UNIQUE,
    excerpt    VARCHAR(500),
    content    LONGTEXT,
    thumbnail  VARCHAR(300),
    tags       VARCHAR(500),
    author     VARCHAR(60) DEFAULT '관리자',
    view_count INT NOT NULL DEFAULT 0,
    visible    TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Inquiry board (optional secret posts, password protected for guests)
CREATE TABLE IF NOT EXISTS inquiry (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80) NOT NULL,
    contact       VARCHAR(120),
    email         VARCHAR(200),
    title         VARCHAR(300) NOT NULL,
    content       LONGTEXT,
    password_hash VARCHAR(120) NOT NULL,
    is_secret     TINYINT(1) NOT NULL DEFAULT 0,
    answered      TINYINT(1) NOT NULL DEFAULT 0,
    answer        LONGTEXT,
    answered_at   DATETIME NULL,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_inquiry_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Company history timeline
CREATE TABLE IF NOT EXISTS company_history (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    year        VARCHAR(10) NOT NULL,
    month       VARCHAR(10),
    title       VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    sort_order  INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PDF brochure designer settings (single row, id = 1)
CREATE TABLE IF NOT EXISTS pdf_setting (
    id               BIGINT PRIMARY KEY,
    cover_title      VARCHAR(200),
    cover_subtitle   VARCHAR(300),
    cover_image      VARCHAR(300),
    primary_color    VARCHAR(20) DEFAULT '#1d4ed8',
    accent_color     VARCHAR(20) DEFAULT '#38bdf8',
    include_greeting TINYINT(1) NOT NULL DEFAULT 1,
    include_history  TINYINT(1) NOT NULL DEFAULT 1,
    include_services TINYINT(1) NOT NULL DEFAULT 1,
    include_contact  TINYINT(1) NOT NULL DEFAULT 1,
    footer_text      VARCHAR(300),
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Visitor counter (daily)
CREATE TABLE IF NOT EXISTS visit_stat (
    visit_date DATE PRIMARY KEY,
    hit_count  INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
