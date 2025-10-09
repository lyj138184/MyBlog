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

The backend exposes REST endpoints under `/api`, implements JWT-based admin authentication, and batches frequently updated metrics via Redis to reduce database pressure.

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

The SPA consumes the backend APIs and now renders properly encoded Chinese strings across all components, including the admin console.

## Admin Console

- Login endpoint: `POST /api/auth/login`
- Default credentials depend on your seed data (`init.sql` provisions an admin account).
- Once authenticated, navigate to `/admin` in the frontend for article, category, tag, and comment management.

## Notable Improvements

- Fixed all UI garbling by using UTF-8-safe literals/HTML entities throughout the Vue application.
- Added a complete admin article management console (list, create, edit, delete).
- Externalized all sensitive backend configuration via environment variables.
- Tuned default Hibernate batching and Tomcat thread counts for better throughput.

## Next Steps

- Configure HTTPS & reverse proxy (Nginx/Traefik) for deployment.
- Add CI checks (lint/test) before building Docker images.
- Integrate object storage for cover images if the project grows beyond local hosting.

Enjoy building with Poetize! 如有疑问，欢迎继续提问。*** End Patch
