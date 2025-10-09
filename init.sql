-- ------------------------------------------------------------
-- Schema initialization script for poetize-blog application
-- This script creates the MySQL schema, tables, constraints,
-- indexes, and seeds baseline data required by the system.
-- ------------------------------------------------------------

DROP DATABASE IF EXISTS poetize_blog;
CREATE DATABASE poetize_blog
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE poetize_blog;

-- ------------------------------------------------------------
-- Core user, role & permission tables
-- ------------------------------------------------------------

CREATE TABLE roles (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  code          VARCHAR(64)     NOT NULL,
  name          VARCHAR(64)     NOT NULL,
  description   VARCHAR(255)    NULL,
  built_in      TINYINT(1)      NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_roles_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE permissions (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  code          VARCHAR(128)    NOT NULL,
  name          VARCHAR(128)    NOT NULL,
  description   VARCHAR(255)    NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_permissions_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE role_permissions (
  role_id       BIGINT UNSIGNED NOT NULL,
  permission_id BIGINT UNSIGNED NOT NULL,
  granted_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_role_permissions_role
    FOREIGN KEY (role_id) REFERENCES roles (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_role_permissions_permission
    FOREIGN KEY (permission_id) REFERENCES permissions (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE t_user (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username      VARCHAR(64)     NOT NULL,
  password      VARCHAR(255)    NOT NULL,
  email         VARCHAR(128)    NULL,
  avatar        VARCHAR(255)    NULL,
  role          VARCHAR(32)     NOT NULL DEFAULT 'USER',
  nickname      VARCHAR(64)     NULL,
  phone         VARCHAR(32)     NULL,
  signature     VARCHAR(255)    NULL,
  profile       TEXT            NULL,
  status        VARCHAR(32)     NOT NULL DEFAULT 'ACTIVE',
  level         INT             NOT NULL DEFAULT 0,
  experience    BIGINT          NOT NULL DEFAULT 0,
  last_login_at DATETIME        NULL,
  deleted       TINYINT(1)      NOT NULL DEFAULT 0,
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_t_user_username (username),
  UNIQUE KEY uk_t_user_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE user_roles (
  user_id      BIGINT UNSIGNED NOT NULL,
  role_id      BIGINT UNSIGNED NOT NULL,
  assigned_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_user_roles_role
    FOREIGN KEY (role_id) REFERENCES roles (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE oauth_accounts (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id       BIGINT UNSIGNED NOT NULL,
  provider      VARCHAR(32)     NOT NULL, -- e.g. GITHUB / WECHAT
  open_id       VARCHAR(128)    NOT NULL,
  union_id      VARCHAR(128)    NULL,
  avatar_url    VARCHAR(255)    NULL,
  nickname      VARCHAR(128)    NULL,
  raw_profile   JSON            NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_oauth_provider_openid (provider, open_id),
  CONSTRAINT fk_oauth_accounts_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- System configuration & web information
-- ------------------------------------------------------------

CREATE TABLE sys_config_groups (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  code        VARCHAR(64)     NOT NULL,
  name        VARCHAR(128)    NOT NULL,
  description VARCHAR(255)    NULL,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_config_groups_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE sys_config (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  group_id     BIGINT UNSIGNED NULL,
  config_key   VARCHAR(128)    NOT NULL,
  config_value TEXT            NULL,
  value_type   VARCHAR(32)     NOT NULL DEFAULT 'STRING', -- STRING / NUMBER / BOOLEAN / JSON
  description  VARCHAR(255)    NULL,
  is_system    TINYINT(1)      NOT NULL DEFAULT 0,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_config_key (config_key),
  CONSTRAINT fk_sys_config_group
    FOREIGN KEY (group_id) REFERENCES sys_config_groups (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE sys_oss_config (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name           VARCHAR(128)    NOT NULL,
  provider       VARCHAR(64)     NOT NULL, -- LOCAL / QINIU / OSS / COS / MINIO
  endpoint       VARCHAR(255)    NULL,
  bucket         VARCHAR(128)    NULL,
  access_key     VARCHAR(255)    NULL,
  secret_key     VARCHAR(255)    NULL,
  region         VARCHAR(128)    NULL,
  domain         VARCHAR(255)    NULL,
  is_default     TINYINT(1)      NOT NULL DEFAULT 0,
  status         VARCHAR(32)     NOT NULL DEFAULT 'ACTIVE',
  description    VARCHAR(255)    NULL,
  options        JSON            NULL,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE site_settings (
  id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  web_name          VARCHAR(128)    NOT NULL,
  web_title         VARCHAR(255)    NOT NULL,
  slogan            VARCHAR(255)    NULL,
  description       TEXT            NULL,
  logo_url          VARCHAR(255)    NULL,
  avatar_url        VARCHAR(255)    NULL,
  background_image  VARCHAR(255)    NULL,
  notices           JSON            NULL,
  random_cover      JSON            NULL,
  ext               JSON            NULL,
  store_types       JSON            NULL,
  enable_subscribe  TINYINT(1)      NOT NULL DEFAULT 1,
  created_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE site_statistics_daily (
  stat_date     DATE             NOT NULL,
  pv            BIGINT UNSIGNED  NOT NULL DEFAULT 0,
  uv            BIGINT UNSIGNED  NOT NULL DEFAULT 0,
  article_count INT UNSIGNED     NOT NULL DEFAULT 0,
  comment_count INT UNSIGNED     NOT NULL DEFAULT 0,
  created_at    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (stat_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Content taxonomy (categories & labels)
-- ------------------------------------------------------------

CREATE TABLE t_category (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name         VARCHAR(128)    NOT NULL,
  description  VARCHAR(255)    NULL,
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE t_tag (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name        VARCHAR(128)    NOT NULL,
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_t_tag_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Article & content entities
-- ------------------------------------------------------------

CREATE TABLE t_article (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title          VARCHAR(180)    NOT NULL,
  content        MEDIUMTEXT      NOT NULL,
  summary        TEXT            NULL,
  cover_image    VARCHAR(255)    NULL,
  author_id      BIGINT UNSIGNED NOT NULL,
  category_id    BIGINT UNSIGNED NULL,
  status         VARCHAR(16)     NOT NULL DEFAULT 'DRAFT', -- DRAFT / PUBLISHED
  views          BIGINT UNSIGNED NOT NULL DEFAULT 0,
  likes          BIGINT UNSIGNED NOT NULL DEFAULT 0,
  is_top         TINYINT(1)      NOT NULL DEFAULT 0,
  allow_comment  TINYINT(1)      NOT NULL DEFAULT 1,
  publish_time   DATETIME        NULL,
  create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_t_article_author (author_id),
  KEY idx_t_article_category (category_id),
  KEY idx_t_article_status (status),
  CONSTRAINT fk_t_article_author
    FOREIGN KEY (author_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_t_article_category
    FOREIGN KEY (category_id) REFERENCES t_category (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE t_article_tag (
  article_id BIGINT UNSIGNED NOT NULL,
  tag_id     BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (article_id, tag_id),
  CONSTRAINT fk_t_article_tag_article
    FOREIGN KEY (article_id) REFERENCES t_article (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_t_article_tag_tag
    FOREIGN KEY (tag_id) REFERENCES t_tag (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE article_recommendations (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  article_id    BIGINT UNSIGNED NOT NULL,
  position_code VARCHAR(64)     NOT NULL DEFAULT 'DEFAULT',
  sort_order    INT             NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_article_recommend (article_id, position_code),
  CONSTRAINT fk_article_recommend_article
    FOREIGN KEY (article_id) REFERENCES t_article (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Resources & media management
-- ------------------------------------------------------------

CREATE TABLE resource_directories (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  parent_id     BIGINT UNSIGNED NULL,
  name          VARCHAR(255)    NOT NULL,
  path          VARCHAR(512)    NOT NULL,
  sort_order    INT             NOT NULL DEFAULT 0,
  is_private    TINYINT(1)      NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_resource_directories_path (path),
  CONSTRAINT fk_resource_directories_parent
    FOREIGN KEY (parent_id) REFERENCES resource_directories (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE resources (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  directory_id   BIGINT UNSIGNED NULL,
  uploader_id    BIGINT UNSIGNED NULL,
  filename       VARCHAR(255)    NOT NULL,
  original_name  VARCHAR(255)    NULL,
  extension      VARCHAR(32)     NULL,
  mime_type      VARCHAR(128)    NULL,
  size_bytes     BIGINT UNSIGNED NOT NULL DEFAULT 0,
  storage_type   VARCHAR(32)     NOT NULL DEFAULT 'LOCAL',
  file_acl       VARCHAR(32)     NOT NULL DEFAULT 'PUBLIC',
  url            VARCHAR(512)    NOT NULL,
  md5            VARCHAR(64)     NULL,
  status         VARCHAR(32)     NOT NULL DEFAULT 'ACTIVE',
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_resources_directory (directory_id),
  CONSTRAINT fk_resources_directory
    FOREIGN KEY (directory_id) REFERENCES resource_directories (id)
      ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_resources_uploader
    FOREIGN KEY (uploader_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE article_resources (
  article_id  BIGINT UNSIGNED NOT NULL,
  resource_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (article_id, resource_id),
  CONSTRAINT fk_article_resources_article
    FOREIGN KEY (article_id) REFERENCES t_article (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_article_resources_resource
    FOREIGN KEY (resource_id) REFERENCES resources (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE photo_album_categories (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name        VARCHAR(128)    NOT NULL,
  sort_order  INT             NOT NULL DEFAULT 0,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE photo_albums (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  category_id     BIGINT UNSIGNED NULL,
  name            VARCHAR(128)    NOT NULL,
  cover_resource  BIGINT UNSIGNED NULL,
  description     VARCHAR(255)    NULL,
  visibility      VARCHAR(32)     NOT NULL DEFAULT 'PUBLIC',
  password        VARCHAR(128)    NULL,
  status          VARCHAR(32)     NOT NULL DEFAULT 'ACTIVE',
  sort_order      INT             NOT NULL DEFAULT 0,
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_photo_albums_category
    FOREIGN KEY (category_id) REFERENCES photo_album_categories (id)
      ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_photo_albums_cover
    FOREIGN KEY (cover_resource) REFERENCES resources (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE album_photos (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  album_id      BIGINT UNSIGNED NOT NULL,
  resource_id   BIGINT UNSIGNED NOT NULL,
  title         VARCHAR(255)    NULL,
  description   VARCHAR(255)    NULL,
  sort_order    INT             NOT NULL DEFAULT 0,
  taken_at      DATETIME        NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_album_photos_album (album_id),
  CONSTRAINT fk_album_photos_album
    FOREIGN KEY (album_id) REFERENCES photo_albums (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_album_photos_resource
    FOREIGN KEY (resource_id) REFERENCES resources (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Community & interaction
-- ------------------------------------------------------------

CREATE TABLE t_comment (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  article_id  BIGINT UNSIGNED NOT NULL,
  user_id     BIGINT UNSIGNED NOT NULL,
  parent_id   BIGINT UNSIGNED NULL,
  content     TEXT            NOT NULL,
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_t_comment_article (article_id),
  KEY idx_t_comment_parent (parent_id),
  CONSTRAINT fk_t_comment_article
    FOREIGN KEY (article_id) REFERENCES t_article (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_t_comment_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_t_comment_parent
    FOREIGN KEY (parent_id) REFERENCES t_comment (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE notifications (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id       BIGINT UNSIGNED NOT NULL,
  type          VARCHAR(64)     NOT NULL,
  title         VARCHAR(255)    NOT NULL,
  content       TEXT            NULL,
  link_url      VARCHAR(255)    NULL,
  read_flag     TINYINT(1)      NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  read_at       DATETIME        NULL,
  PRIMARY KEY (id),
  KEY idx_notifications_user (user_id, read_flag),
  CONSTRAINT fk_notifications_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE friend_links (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  site_name     VARCHAR(128)    NOT NULL,
  site_url      VARCHAR(255)    NOT NULL,
  avatar_url    VARCHAR(255)    NULL,
  description   VARCHAR(255)    NULL,
  priority      INT             NOT NULL DEFAULT 0,
  category      VARCHAR(64)     NOT NULL DEFAULT 'FRIEND',
  is_subscribe  TINYINT(1)      NOT NULL DEFAULT 0,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE subscribe_sites (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  site_name     VARCHAR(128)    NOT NULL,
  url           VARCHAR(255)    NOT NULL,
  logo_url      VARCHAR(255)    NULL,
  description   VARCHAR(255)    NULL,
  publish_flag  TINYINT(1)      NOT NULL DEFAULT 1,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE tree_holes (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id       BIGINT UNSIGNED NULL,
  nickname      VARCHAR(64)     NOT NULL,
  contact       VARCHAR(128)    NULL,
  message       TEXT            NOT NULL,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PUBLISHED',
  top_flag      TINYINT(1)      NOT NULL DEFAULT 0,
  ip_address    VARCHAR(64)     NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_tree_holes_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE wei_yan (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  author_id     BIGINT UNSIGNED NULL,
  content       TEXT            NOT NULL,
  cover_resource BIGINT UNSIGNED NULL,
  weather       VARCHAR(64)     NULL,
  location      VARCHAR(128)    NULL,
  mood          VARCHAR(64)     NULL,
  visibility    VARCHAR(32)     NOT NULL DEFAULT 'PUBLIC',
  allow_comment TINYINT(1)      NOT NULL DEFAULT 1,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PUBLISHED',
  likes         BIGINT UNSIGNED NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_wei_yan_author
    FOREIGN KEY (author_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_wei_yan_cover
    FOREIGN KEY (cover_resource) REFERENCES resources (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE wei_yan_media (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  wei_yan_id    BIGINT UNSIGNED NOT NULL,
  resource_id   BIGINT UNSIGNED NOT NULL,
  sort_order    INT             NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT fk_wei_yan_media_post
    FOREIGN KEY (wei_yan_id) REFERENCES wei_yan (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_wei_yan_media_resource
    FOREIGN KEY (resource_id) REFERENCES resources (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE family_moments (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title         VARCHAR(128)    NOT NULL,
  description   VARCHAR(255)    NULL,
  cover_resource BIGINT UNSIGNED NULL,
  happen_date   DATE            NULL,
  location      VARCHAR(128)    NULL,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PUBLISHED',
  love_status   VARCHAR(32)     NOT NULL DEFAULT 'DISPLAY',
  sort_order    INT             NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_family_moments_cover
    FOREIGN KEY (cover_resource) REFERENCES resources (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE site_messages (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nickname      VARCHAR(64)     NOT NULL,
  email         VARCHAR(128)    NULL,
  contact       VARCHAR(128)    NULL,
  content       TEXT            NOT NULL,
  ip_address    VARCHAR(64)     NULL,
  user_agent    VARCHAR(255)    NULL,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Commerce & order system
-- ------------------------------------------------------------

CREATE TABLE poetize_goods (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name          VARCHAR(128)    NOT NULL,
  slug          VARCHAR(160)    NULL,
  summary       VARCHAR(255)    NULL,
  detail        TEXT            NULL,
  cover_resource BIGINT UNSIGNED NULL,
  price         DECIMAL(10,2)   NOT NULL DEFAULT 0,
  original_price DECIMAL(10,2)  NULL,
  inventory     INT             NOT NULL DEFAULT 0,
  status        VARCHAR(32)     NOT NULL DEFAULT 'ON_SHELF',
  featured      TINYINT(1)      NOT NULL DEFAULT 0,
  tags          JSON            NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_poetize_goods_slug (slug),
  CONSTRAINT fk_poetize_goods_cover
    FOREIGN KEY (cover_resource) REFERENCES resources (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE poetize_orders (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no      VARCHAR(64)     NOT NULL,
  user_id       BIGINT UNSIGNED NULL,
  good_id       BIGINT UNSIGNED NOT NULL,
  amount        DECIMAL(10,2)   NOT NULL,
  quantity      INT             NOT NULL DEFAULT 1,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
  pay_status    VARCHAR(32)     NOT NULL DEFAULT 'UNPAID',
  pay_channel   VARCHAR(32)     NULL,
  pay_time      DATETIME        NULL,
  consignee     VARCHAR(128)    NULL,
  contact_phone VARCHAR(32)     NULL,
  address       VARCHAR(255)    NULL,
  remark        VARCHAR(255)    NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_poetize_orders_no (order_no),
  CONSTRAINT fk_poetize_orders_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_poetize_orders_good
    FOREIGN KEY (good_id) REFERENCES poetize_goods (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE poetize_order_events (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_id      BIGINT UNSIGNED NOT NULL,
  event_type    VARCHAR(64)     NOT NULL,
  message       VARCHAR(255)    NULL,
  operator_id   BIGINT UNSIGNED NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_poetize_order_events_order (order_id),
  CONSTRAINT fk_poetize_order_events_order
    FOREIGN KEY (order_id) REFERENCES poetize_orders (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_poetize_order_events_operator
    FOREIGN KEY (operator_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Work order & application forms
-- ------------------------------------------------------------

CREATE TABLE work_orders (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  ticket_no     VARCHAR(64)     NOT NULL,
  title         VARCHAR(180)    NOT NULL,
  applicant     VARCHAR(128)    NOT NULL,
  contact       VARCHAR(128)    NULL,
  type          VARCHAR(64)     NOT NULL,
  priority      VARCHAR(32)     NOT NULL DEFAULT 'MEDIUM',
  status        VARCHAR(32)     NOT NULL DEFAULT 'OPEN',
  description   TEXT            NULL,
  handler_id    BIGINT UNSIGNED NULL,
  closed_at     DATETIME        NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_work_orders_ticket (ticket_no),
  CONSTRAINT fk_work_orders_handler
    FOREIGN KEY (handler_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE work_order_events (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  work_order_id BIGINT UNSIGNED NOT NULL,
  event_type    VARCHAR(64)     NOT NULL,
  remark        VARCHAR(255)    NULL,
  operator_id   BIGINT UNSIGNED NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_work_order_events_order (work_order_id),
  CONSTRAINT fk_work_order_events_order
    FOREIGN KEY (work_order_id) REFERENCES work_orders (id)
      ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_work_order_events_operator
    FOREIGN KEY (operator_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE applications (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  applicant     VARCHAR(128)    NOT NULL,
  contact       VARCHAR(128)    NULL,
  type          VARCHAR(64)     NOT NULL,
  status        VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
  payload       JSON            NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  processed_at  DATETIME        NULL,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Favorites / collections
-- ------------------------------------------------------------

CREATE TABLE favorite_groups (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  code          VARCHAR(64)     NOT NULL,
  name          VARCHAR(128)    NOT NULL,
  description   VARCHAR(255)    NULL,
  sort_order    INT             NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorite_groups_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE favorite_items (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  group_id      BIGINT UNSIGNED NOT NULL,
  title         VARCHAR(180)    NOT NULL,
  description   VARCHAR(255)    NULL,
  cover_url     VARCHAR(255)    NULL,
  target_url    VARCHAR(255)    NOT NULL,
  tags          JSON            NULL,
  sort_order    INT             NOT NULL DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_favorite_items_group (group_id),
  CONSTRAINT fk_favorite_items_group
    FOREIGN KEY (group_id) REFERENCES favorite_groups (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ------------------------------------------------------------
-- Initial data seeding
-- ------------------------------------------------------------

INSERT INTO roles (code, name, description, built_in) VALUES
  ('ADMIN', '超级管理员', '系统最高权限', 1),
  ('EDITOR', '内容编辑', '可管理内容与评论', 1),
  ('USER', '注册用户', '普通访问用户', 1);

INSERT INTO permissions (code, name, description) VALUES
  ('dashboard:view', '查看仪表盘', '允许访问后台仪表盘'),
  ('article:manage', '管理文章', '新增、编辑、删除文章'),
  ('comment:manage', '管理评论', '审核、删除评论'),
  ('user:manage', '管理用户', '管理用户与角色'),
  ('resource:manage', '管理资源', '上传与删除媒体文件'),
  ('shop:manage', '管理商城', '管理商品与订单'),
  ('system:config', '系统配置', '更改系统与站点配置');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p WHERE r.code = 'ADMIN';

INSERT INTO t_user (username, password, email, avatar, role, nickname, status, level, experience, signature, profile)
VALUES
  ('admin', '$2a$10$X0s7p35JtIhXHITVEWilEOXapnwMaijvOLLmObAun1vDLteA94ppW', 'admin@poetize.cn', 'https://file.poetize.cn/assets/avatar.jpg', 'ADMIN', 'Sara', 'ACTIVE', 10, 9999,
   '愿你我都被世界温柔以待', 'POETIZE 博客的站长账号，用于访问后台与 API 接口示例。');

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM t_user u CROSS JOIN roles r WHERE u.username = 'admin' AND r.code = 'ADMIN';

INSERT INTO sys_config_groups (code, name, description) VALUES
  ('site', '站点配置', '站点基础信息'),
  ('seo', 'SEO配置', '搜索引擎优化相关'),
  ('storage', '存储配置', '对象存储相关设置');

INSERT INTO sys_config (group_id, config_key, config_value, value_type, description, is_system) VALUES
  ((SELECT id FROM sys_config_groups WHERE code='site'), 'web.theme.color', '#4ec9b0', 'STRING', '主题主色', 0),
  ((SELECT id FROM sys_config_groups WHERE code='site'), 'web.blog', '1', 'STRING', '首页博客展示模式', 0),
  ((SELECT id FROM sys_config_groups WHERE code='site'), 'web.index.height', '60', 'NUMBER', '首页首屏高度(百分比)', 0),
  ((SELECT id FROM sys_config_groups WHERE code='seo'), 'seo.keywords', 'POETIZE,最美博客,生活倒影', 'STRING', '站点关键词', 0),
  ((SELECT id FROM sys_config_groups WHERE code='seo'), 'seo.description', '以诗意的方式记录生活点滴。', 'STRING', '站点描述', 0);

INSERT INTO site_settings (web_name, web_title, slogan, description, logo_url, avatar_url, background_image, notices, random_cover, ext, store_types)
VALUES (
  'POETIZE',
  'POETIZE - 最美博客',
  '以诗意记录生活',
  'Sara 的个人网站，分享生活瞬间、旅行记忆、学习心得与创意手作。',
  'https://file.poetize.cn/assets/logo.png',
  'https://file.poetize.cn/assets/avatar.jpg',
  'https://file.poetize.cn/assets/background.jpg',
  JSON_ARRAY('欢迎来到 POETIZE，愿你在此收获感动与灵感。', '本站所有文章均为原创，如需转载请注明出处。'),
  JSON_ARRAY('https://file.poetize.cn/assets/random-cover-1.jpg', 'https://file.poetize.cn/assets/random-cover-2.jpg', 'https://file.poetize.cn/assets/random-cover-3.jpg'),
  JSON_OBJECT('siteCreateAt', '2018-05-20', 'recordFavorite', true),
  JSON_ARRAY(JSON_OBJECT('id', 1, 'name', '本地存储', 'sign', '0'), JSON_OBJECT('id', 2, 'name', '七牛云', 'sign', '1'))
);

INSERT INTO t_category (name, description) VALUES
  ('生活志', '记录生活中的美好瞬间'),
  ('技术栈', '分享编程与技术心得'),
  ('旅行记', '与 Sara 一起看世界');

INSERT INTO t_tag (name) VALUES
  ('前端'),
  ('后端'),
  ('摄影'),
  ('随笔');

INSERT INTO t_article (title, content, summary, cover_image, author_id, category_id, status, views, likes, is_top, allow_comment, publish_time)
VALUES (
  '你好，POETIZE！',
  '# 你好，朋友

**POETIZE** 是我记录生活与创意的空间，希望这里的文字与图片能给你带来力量。',
  '欢迎来到全新的 POETIZE 博客，我们以诗意的方式描绘生活倒影。',
  'https://file.poetize.cn/assets/cover-hello-poetize.jpg',
  (SELECT id FROM t_user WHERE username='admin'),
  (SELECT id FROM t_category WHERE name='生活志'),
  'PUBLISHED',
  1024,
  68,
  1,
  1,
  NOW()
);

INSERT INTO t_article_tag (article_id, tag_id)
SELECT a.id, l.id FROM t_article a, t_tag l WHERE a.title='你好，POETIZE！' AND l.name='随笔';

INSERT INTO resource_directories (name, path, sort_order) VALUES
  ('根目录', '/', 0),
  ('文章封面', '/article/covers', 10),
  ('相册', '/album', 20);

INSERT INTO resources (directory_id, uploader_id, filename, original_name, extension, mime_type, size_bytes, storage_type, file_acl, url, status)
VALUES (
  (SELECT id FROM resource_directories WHERE path='/article/covers'),
  (SELECT id FROM t_user WHERE username='admin'),
  'cover-hello-poetize.jpg',
  '封面 - 你好，POETIZE.jpg',
  'jpg',
  'image/jpeg',
  524288,
  'QINIU',
  'PUBLIC',
  'https://file.poetize.cn/assets/cover-hello-poetize.jpg',
  'ACTIVE'
);

INSERT INTO article_resources (article_id, resource_id)
SELECT a.id, r.id FROM t_article a, resources r WHERE a.title='你好，POETIZE！' AND r.filename='cover-hello-poetize.jpg';

INSERT INTO photo_album_categories (name, sort_order) VALUES
  ('日常', 10),
  ('旅行', 20);

INSERT INTO photo_albums (category_id, name, description, visibility, status, sort_order)
VALUES (
  (SELECT id FROM photo_album_categories WHERE name='日常'),
  '光影日常',
  '记录日常的光影故事',
  'PUBLIC',
  'ACTIVE',
  10
);

INSERT INTO tree_holes (nickname, contact, message, status, top_flag)
VALUES ('旅人', 'traveler@example.com', '这里的配色好温柔，想一直待下去。', 'PUBLISHED', 1);

INSERT INTO wei_yan (author_id, content, weather, location, mood, likes)
VALUES (
  (SELECT id FROM t_user WHERE username='admin'),
  '今天的风吹来了关于旅行的新灵感，决定把它写进博客里。',
  '晴',
  '宁波 · 象山',
  '期待',
  6
);

INSERT INTO friend_links (site_name, site_url, avatar_url, description, priority, category, is_subscribe, status) VALUES
  ('Sara GitHub', 'https://github.com/sara-poetize', 'https://file.poetize.cn/assets/friend-github.png', '一起探索编程的美。', 10, 'FRIEND', 0, 'APPROVED'),
  ('POETIZE 音乐馆', 'https://music.poetize.cn', 'https://file.poetize.cn/assets/friend-music.png', '一首歌，一段回忆。', 20, 'MUSIC', 0, 'APPROVED');

INSERT INTO favorite_groups (code, name, description, sort_order) VALUES
  ('collect', '收藏集', '精选文章与资源', 10),
  ('music', '音乐集', '常听的旋律', 20);

INSERT INTO favorite_items (group_id, title, description, cover_url, target_url, tags, sort_order)
VALUES (
  (SELECT id FROM favorite_groups WHERE code='collect'),
  'Hexo 博客主题精选',
  'Sara 精选的三个 Hexo 主题，快速打造个人站点。',
  'https://file.poetize.cn/assets/favorite-hexo.jpg',
  'https://poetize.cn/article/hexo-theme',
  JSON_ARRAY('blog', 'hexo'),
  10
);

INSERT INTO poetize_goods (name, slug, summary, price, original_price, inventory, status, featured, tags)
VALUES ('手工帆布包', 'handmade-canvas-bag', 'Sara 手工制作的帆布包，限量发售。', 199.00, 259.00, 20, 'ON_SHELF', 1, JSON_ARRAY('手作', '生活美学'));

INSERT INTO poetize_orders (order_no, user_id, good_id, amount, quantity, status, pay_status, pay_channel)
VALUES ('POE20241008001', (SELECT id FROM t_user WHERE username='admin'), (SELECT id FROM poetize_goods WHERE slug='handmade-canvas-bag'), 199.00, 1, 'PAID', 'PAID', 'WECHAT');

INSERT INTO work_orders (ticket_no, title, applicant, contact, type, priority, status, description, handler_id)
VALUES (
  'WO-20241008-001',
  '博客页面样式优化',
  '前端协作者',
  'design@poetize.cn',
  'UI',
  'HIGH',
  'OPEN',
  '希望首页 banner 支持动态背景与多段标语。',
  (SELECT id FROM t_user WHERE username='admin')
);

-- ------------------------------------------------------------
-- End of script
-- ------------------------------------------------------------
