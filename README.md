# Poetize Blog Clone

> Modern full-stack rewrite of the poetize.cn blog. The project provides a production-ready Spring Boot backend and a Vue 3 + Vite frontend with Chinese-friendly UI strings and improved handling for high-traffic scenarios.

## Project Structure

```
.
├── backend     # Spring Boot 3 service layer, REST APIs, security, caching
├── frontend    # Vue 3 + Vite single page application
├── init.sql    # MySQL schema & seed data (UTF-8, safe for mainland deployments)
└── poetize.cn  # Original static assets (reference only)
```

## Prerequisites

- Java 17+
- Node.js 18+ (with npm)
- MySQL 8 (or compatible) and Redis 6 (optional but recommended for view caching)

## Backend

1. Create the schema (optional but recommended for a clean start):
   ```bash
   mysql -u root -p < init.sql
   ```

2. Configure the service via environment variables (defaults shown):
   ```bash
   export APP_DATASOURCE_URL="jdbc:mysql://localhost:3306/poetize_blog?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8mb4&serverTimezone=UTC"
   export APP_DATASOURCE_USERNAME="root"
   export APP_DATASOURCE_PASSWORD="password"
   export APP_REDIS_HOST="localhost"
   export APP_REDIS_PORT="6379"
   export APP_JWT_SECRET="change-me-to-a-long-random-string"
   export APP_JWT_EXPIRATION="86400000"   # milliseconds
   export APP_SERVER_PORT="8080"
   ```

3. Build & run:
    ```bash
    cd backend
    mvn spring-boot:run
    ```

The backend exposes REST endpoints under `/api`, including grouped home feeds, micro-post timelines, album galleries, guestbook walls、媒体管理以及公共注册。Redis remains optional; if unavailable the services gracefully degrade to database counters。

### 数据访问层（JPA + MyBatis-Plus 双轨运行）

- 现有业务仍由 Spring Data JPA 驱动（`backend/src/main/java/cn/poetize/blog/repository`）。未来迁移到 MyBatis-Plus 将以模块为单位逐步进行。
- MyBatis-Plus 配置位于 `backend/src/main/java/cn/poetize/blog/config/MybatisPlusConfig.java`，默认不开启；如需启用请在运行环境添加 `APP_MYBATIS_ENABLED=true`，随后 Mapper 将从 `cn.poetize.blog.mapper` 包加载。
- 参考样例：`SiteSettingMapper` 与 `SiteSettingMapperTest` 展示了如何在不影响原有逻辑的情况下读写 `site_settings` 表。
- Mapper XML 默认放置在 `backend/src/main/resources/mapper/`（可根据需要创建）；也可直接使用内置 CRUD。

### 对象存储配置

使用 [x-file-storage](https://github.com/dromara/x-file-storage) 集成腾讯云等对象存储，需要在环境变量或 `application.yml` 中设置：

```yaml
dromara:
  x-file-storage:
    default-platform: ${APP_FILE_PLATFORM:cos}
    cos:
      secret-id: ${APP_COS_SECRET_ID:填写腾讯云密钥ID}
      secret-key: ${APP_COS_SECRET_KEY:填写腾讯云密钥Secret}
      region: ${APP_COS_REGION:ap-guangzhou}
      bucket-name: ${APP_COS_BUCKET:example-1250000000}
      domain: ${APP_COS_DOMAIN:https://example-1250000000.cos.ap-guangzhou.myqcloud.com}
```

管理端可通过 `/api/admin/media/upload` 上传文件，系统会自动写入 `t_media_resource` 表并返回可访问的 URL。

## Frontend

1. Install dependencies and start the dev server:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

2. Production build:
   ```bash
   npm run build
   npm run preview   # optional, serve the build locally
   ```

Key pages now mirror poetize.cn:

- `/`：毛玻璃首屏、分类聚合文章区块以及推荐侧边栏。
- `/micro`：时间轴式“随笔”流，支持登录用户快速发布图文微帖。
- `/albums`：瀑布流相册浏览，按相册切换、查看大图。
- `/guestbook`：弹幕式留言墙与彩色弹幕留言表单。
- `/login` / `/register`：前台毛玻璃风格登录与注册页，登录后导航条显示头像。

## Admin Console

- Login endpoint: `POST /api/auth/login`
- Default credentials depend on your seed data (`init.sql` provisions an admin account).
- Once authenticated, navigate to `/admin` in the frontend for文章、分类、标签、评论与友链管理。

## Testing

Run backend unit tests (requires `JAVA_HOME` pointing to a Java 17 JDK):

```bash
cd backend
mvn test
```

Run type-check & bundle for the SPA:

```bash
cd frontend
npm run build
```

Some environments may require reinstalling optional Rollup binaries (`rm -rf node_modules && npm install`) when building inside containers.

## Production Deployment (Example)

1. Build artifacts:
   ```bash
   cd backend && mvn package -DskipTests
   cd ../frontend && npm run build
   ```

2. Configure Nginx reverse proxy:
   ```nginx
   server {
     listen 80;
     server_name poetize.local;

     location /api/ {
       proxy_pass http://127.0.0.1:8080/;
       proxy_set_header Host $host;
       proxy_set_header X-Real-IP $remote_addr;
       proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
     }

     location / {
       root /var/www/poetize-frontend;
       try_files $uri /index.html;
     }
   }
   ```

3. Copy the Vite build (`frontend/dist`) to `/var/www/poetize-frontend` and run the Spring Boot jar (`backend/target/backend-*.jar`).

4. Remember to set the environment variables listed above (database, Redis, JWT secret) either in your systemd service file or container stack.

## Notable Improvements

- Fixed all UI garbling by using UTF-8-safe literals/HTML entities throughout the Vue application.
- Added grouped home feeds, micro随笔流、相册瀑布流、弹幕留言墙与前台登录注册体验。
- Externalized all sensitive backend配置 via environment variables.
- Tuned default Hibernate batching and Tomcat thread counts for better throughput.
- Added focused service-layer unit tests for the new微功能，方便持续扩展。
