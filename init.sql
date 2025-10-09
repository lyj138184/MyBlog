-- ------------------------------------------------------------
-- Schema initialization script for the MyBlog (poetize.cn clone)
-- ------------------------------------------------------------

DROP DATABASE IF EXISTS poetize_blog;
CREATE DATABASE poetize_blog
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE poetize_blog;

-- ------------------------------------------------------------
-- Core tables mapped from the JPA domain layer
-- ------------------------------------------------------------

CREATE TABLE t_user (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username      VARCHAR(64)     NOT NULL,
  password      VARCHAR(255)    NOT NULL,
  email         VARCHAR(128)    NULL,
  avatar        VARCHAR(255)    NULL,
  role          VARCHAR(32)     NOT NULL DEFAULT 'USER',
  nickname      VARCHAR(64)     NULL,
  signature     VARCHAR(255)    NULL,
  profile       TEXT            NULL,
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_t_user_username (username),
  UNIQUE KEY uk_t_user_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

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
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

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
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE site_statistics_daily (
  stat_date     DATE             NOT NULL,
  pv            BIGINT UNSIGNED  NOT NULL DEFAULT 0,
  uv            BIGINT UNSIGNED  NOT NULL DEFAULT 0,
  article_count INT UNSIGNED     NOT NULL DEFAULT 0,
  comment_count INT UNSIGNED     NOT NULL DEFAULT 0,
  created_at    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (stat_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_category (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name         VARCHAR(128)    NOT NULL,
  description  VARCHAR(255)    NULL,
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_tag (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name        VARCHAR(128)    NOT NULL,
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_t_tag_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_article (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title          VARCHAR(180)    NOT NULL,
  content        MEDIUMTEXT      NOT NULL,
  summary        TEXT            NULL,
  cover_image    VARCHAR(255)    NULL,
  author_id      BIGINT UNSIGNED NOT NULL,
  category_id    BIGINT UNSIGNED NULL,
  status         VARCHAR(32)     NOT NULL DEFAULT 'DRAFT',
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
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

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
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_comment (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  article_id  BIGINT UNSIGNED NOT NULL,
  user_id     BIGINT UNSIGNED NOT NULL,
  parent_id   BIGINT UNSIGNED NULL,
  content     TEXT            NOT NULL,
  status      VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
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
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_micro_post (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id        BIGINT UNSIGNED NOT NULL,
  content        TEXT            NOT NULL,
  images         JSON            NULL,
  like_count     BIGINT UNSIGNED NOT NULL DEFAULT 0,
  comment_count  BIGINT UNSIGNED NOT NULL DEFAULT 0,
  share_count    BIGINT UNSIGNED NOT NULL DEFAULT 0,
  is_pinned      TINYINT(1)      NOT NULL DEFAULT 0,
  visible        TINYINT(1)      NOT NULL DEFAULT 1,
  create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_micro_post_user (user_id),
  KEY idx_micro_post_created (create_time),
  CONSTRAINT fk_micro_post_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_album (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title         VARCHAR(128)    NOT NULL,
  description   VARCHAR(255)    NULL,
  cover_image   VARCHAR(255)    NULL,
  category      VARCHAR(64)     NULL,
  display_order INT             NOT NULL DEFAULT 0,
  visible       TINYINT(1)      NOT NULL DEFAULT 1,
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_album_category (category),
  KEY idx_album_order (visible, display_order)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_photo (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  album_id    BIGINT UNSIGNED NOT NULL,
  url         VARCHAR(512)    NOT NULL,
  title       VARCHAR(128)    NULL,
  description VARCHAR(255)    NULL,
  taken_at    DATETIME        NULL,
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_photo_album (album_id),
  CONSTRAINT fk_photo_album
    FOREIGN KEY (album_id) REFERENCES t_album (id)
      ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_media_resource (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  original_name    VARCHAR(255)    NULL,
  stored_name      VARCHAR(255)    NULL,
  url              VARCHAR(512)    NOT NULL,
  storage_platform VARCHAR(64)     NOT NULL,
  content_type     VARCHAR(128)    NULL,
  size_bytes       BIGINT UNSIGNED NULL,
  created_by       BIGINT UNSIGNED NULL,
  create_time      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE t_guestbook_message (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id      BIGINT UNSIGNED NULL,
  nickname     VARCHAR(64)     NOT NULL,
  email        VARCHAR(128)    NULL,
  website      VARCHAR(255)    NULL,
  content      TEXT            NOT NULL,
  ip_address   VARCHAR(64)     NULL,
  status       VARCHAR(32)     NOT NULL DEFAULT 'PUBLISHED',
  bubble_color VARCHAR(32)     NULL,
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_guestbook_status (status, create_time),
  CONSTRAINT fk_guestbook_user
    FOREIGN KEY (user_id) REFERENCES t_user (id)
      ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Seed baseline data for local development
-- ------------------------------------------------------------

INSERT INTO t_user (username, password, email, avatar, role, nickname, signature, profile)
VALUES
  ('admin', '$2b$10$e7iz5F9EKB9RkRT7jElbauzJTXGpv/ZZOdE4fqUbmRu5PD9au9tJq', 'admin@poetize.cn',
   'https://file.poetize.cn/assets/avatar.jpg', 'ADMIN', 'Sara', '愿你我都被世界温柔以待',
   'POETIZE 博客的站长账号，用于访问后台与 API 接口示例。');

INSERT INTO site_settings (web_name, web_title, slogan, description, logo_url, avatar_url, background_image, notices, random_cover, ext, store_types)
VALUES (
  'POETIZE',
  'POETIZE - 最美博客',
  '以诗意记录生活',
  'Sara 的个人网站，分享生活瞬间、旅行记忆与编程拾趣。',
  'https://file.poetize.cn/assets/logo.png',
  'https://file.poetize.cn/assets/avatar.jpg',
  'https://file.poetize.cn/assets/background.jpg',
  JSON_ARRAY('欢迎来到 POETIZE，愿你在此收获感动与灵感。', '本站所有文章均为原创，如需转载请注明出处。'),
  JSON_ARRAY('https://file.poetize.cn/assets/random-cover-1.jpg', 'https://file.poetize.cn/assets/random-cover-2.jpg', 'https://file.poetize.cn/assets/random-cover-3.jpg'),
  JSON_OBJECT(
    'siteCreateAt', '2018-05-20',
    'recordFavorite', true,
    'contact', JSON_ARRAY(
      JSON_OBJECT('label', '商务合作', 'value', 'hello@poetize.cn', 'description', '产品体验、付费合作与讲座邀请', 'icon', '✉️', 'href', 'mailto:hello@poetize.cn', 'tag', '邮箱'),
      JSON_OBJECT('label', '微博', 'value', '@Sara', 'description', '日常摄影与灵感速记', 'icon', '📸', 'href', 'https://weibo.com/poetize', 'external', true),
      JSON_OBJECT('label', 'GitHub', 'value', 'github.com/sara-poetize', 'description', '开源项目与主题重构示例', 'icon', '💻', 'href', 'https://github.com/sara-poetize', 'external', true),
      JSON_OBJECT('label', 'Newsletter', 'value', '订阅周刊', 'description', '每周推送精选文章与素材下载', 'icon', '📰', 'href', '/treasure', 'tag', '站内')
    ),
    'contactNotes', JSON_ARRAY(
      '提交友链申请请附站点名称、LOGO 与描述，24 小时内回复。',
      '若合作邮件未收到反馈，可在微博或留言墙提醒。'
    ),
    'treasure', JSON_ARRAY(
      JSON_OBJECT(
        'id','tools',
        'title','效率工具屋',
        'subtitle','写作、排版与时间管理工具精选',
        'cards',JSON_ARRAY(
          JSON_OBJECT('title','Notion 创作模板','description','定制化文章与随笔模版集合','icon','🗂️','link','https://www.notion.so','tag','日更必备','highlight',true),
          JSON_OBJECT('title','Focus To-Do','description','番茄钟与清单整合的效率利器','icon','⏱️','link','https://www.focustodo.cn/'),
          JSON_OBJECT('title','Ray.so','description','快速生成分享用的代码截图','icon','💡','link','https://ray.so','tag','灵感分享')
        )
      ),
      JSON_OBJECT(
        'id','assets',
        'title','灵感素材库',
        'subtitle','壁纸、配色与字体打包下载',
        'cards',JSON_ARRAY(
          JSON_OBJECT('title','POETIZE 壁纸包','description','桌面与移动端高清壁纸合集','icon','🖼️','link','https://file.poetize.cn/wallpaper', 'tag','高清'),
          JSON_OBJECT('title','旅行滤镜 LUT','description','Lightroom 与 PR 预设免费下载','icon','🎞️','link','https://file.poetize.cn/lut'),
          JSON_OBJECT('title','配色灵感卡','description','博客常用莫兰迪配色集合','icon','🎨','link','https://colorhunt.co','highlight',true)
        )
      ),
      JSON_OBJECT(
        'id','community',
        'title','社群指南',
        'subtitle','加入 POETIZE 友圈与主题活动',
        'cards',JSON_ARRAY(
          JSON_OBJECT('title','留言墙','description','弹幕式留言墙欢迎每位访客','icon','💬','link','/guestbook','highlight',true),
          JSON_OBJECT('title','主题写作计划','description','每季度精选主题共创文章','icon','🖋️','link','/archives','tag','进行中'),
          JSON_OBJECT('title','读书会','description','每周日晚上 9 点的线上分享','icon','📚','link','/micro')
        )
      )
    )
  ),
  JSON_ARRAY(JSON_OBJECT('id', 1, 'name', '本地存储', 'sign', '0'))
);

INSERT INTO t_category (name, description)
VALUES
  ('POETIZE', '站长精选文章'),
  ('生活倒影', '记录日常与所思所感'),
  ('旅行见闻', '沿途风景与人文故事');

INSERT INTO t_tag (name)
VALUES
  ('随笔'),
  ('摄影'),
  ('技术'),
  ('旅行');

INSERT INTO t_article (title, content, summary, cover_image, author_id, category_id, status, views, likes, is_top, allow_comment, publish_time)
VALUES (
  '你好，POETIZE！',
  '# 你好，朋友\n\n**POETIZE** 是我记录生活与创意的空间，希望这里的文字与图片能给你带来力量。',
  '欢迎来到全新的 POETIZE 博客，我们以诗意的方式描绘生活倒影。',
  'https://file.poetize.cn/assets/cover-hello-poetize.jpg',
  (SELECT id FROM t_user WHERE username = 'admin'),
  (SELECT id FROM t_category WHERE name = 'POETIZE'),
  'PUBLISHED',
  1024,
  68,
  1,
  1,
  NOW()
);

INSERT INTO t_article_tag (article_id, tag_id)
SELECT a.id, t.id
FROM t_article a
CROSS JOIN t_tag t
WHERE a.title = '你好，POETIZE！' AND t.name = '随笔';

INSERT INTO friend_links (site_name, site_url, avatar_url, description, priority, category, is_subscribe, status)
VALUES
  ('Hexo 博客圈', 'https://hexo.io/zh-cn/', 'https://file.poetize.cn/assets/friend-hexo.png', 'Hexo 中文圈精选', 10, 'FRIEND', 0, 'APPROVED');

INSERT INTO t_micro_post (user_id, content, images, like_count, comment_count, share_count, is_pinned)
VALUES (
  (SELECT id FROM t_user WHERE username = 'admin'),
  '晴天的午后在工作室打一杯柠檬气泡水，翻看旧照片，忽然想起那年在九寨沟看到的蓝。',
  JSON_ARRAY('https://file.poetize.cn/assets/micro-1.jpg', 'https://file.poetize.cn/assets/micro-2.jpg'),
  27,
  4,
  3,
  1
);

INSERT INTO t_album (title, description, cover_image, category, display_order)
VALUES
  ('九寨沟的水', '日光下的层叠蓝绿', 'https://file.poetize.cn/assets/album-jiuzhaigou.jpg', '旅行', 1),
  ('生活即诗', '日常里被忽略的温柔瞬间', 'https://file.poetize.cn/assets/album-life.jpg', '生活倒影', 2);

INSERT INTO t_photo (album_id, url, title, description, taken_at)
VALUES
  ((SELECT id FROM t_album WHERE title = '九寨沟的水'), 'https://file.poetize.cn/assets/album-jiuzhaigou-1.jpg', '镜海晨雾', '柔雾缭绕，湖面平静如镜。', '2019-10-11 07:12:00'),
  ((SELECT id FROM t_album WHERE title = '九寨沟的水'), 'https://file.poetize.cn/assets/album-jiuzhaigou-2.jpg', '瀑布与虹', '阳光照亮瀑布，薄雾间隐约彩虹。', '2019-10-11 09:35:00'),
  ((SELECT id FROM t_album WHERE title = '生活即诗'), 'https://file.poetize.cn/assets/album-life-1.jpg', '周末的第一杯咖啡', '晴朗清晨的厨房角落。', '2023-04-18 08:20:00');

INSERT INTO t_guestbook_message (user_id, nickname, email, website, content, ip_address, status, bubble_color)
VALUES
  (NULL, '路过的旅人', 'visitor@example.com', 'https://traveler.blog', '每一次来到这里，都能感到被温暖拥抱。', '203.0.113.16', 'PUBLISHED', '#5ad1b5'),
  ((SELECT id FROM t_user WHERE username = 'admin'), 'Sara', 'admin@poetize.cn', NULL, '欢迎每一位访客留下足迹，坐下来慢慢聊。', '127.0.0.1', 'PUBLISHED', '#7c9cff');
