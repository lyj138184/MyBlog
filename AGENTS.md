# 仓库协作指南

## 项目结构与模块说明
- `backend/`：Spring Boot 3 服务端，生产代码位于 `src/main/java/cn/poetize/blog`；JPA 仓库在 `repository` 包；MyBatis-Plus 配置位于 `config/MybatisPlusConfig`（默认关闭，需要 `APP_MYBATIS_ENABLED=true` 才会加载 `mapper` 包中的接口）；单元/集成测试放在 `src/test/java`。
- `frontend/`：Vue 3 + Vite SPA，页面在 `src/views`，通用组件在 `src/components`，存储逻辑使用 Pinia（`src/store`），全局样式集中在 `src/styles`。
- `init.sql`：MySQL 全量建表脚本与基础数据（管理员账号、站点配置、示例内容）。
- `reference/`、`images/`：UI 对照与截图素材，仅供参考请勿修改。

## 构建、运行与常用命令
- 后端：
  - `mvn spring-boot:run` 启动 API（默认端口 8088）。
  - `mvn test` 执行 JUnit5 测试（包含 JPA 与 MyBatis-Plus 冒烟用例）。
  - `mvn package -DskipTests` 打包可执行 JAR 到 `backend/target/`。
- 前端：
  - `npm install` 安装依赖，`npm run dev` 启动开发服务器（默认 5173）。
  - `npm run build` 生成生产包，`npm run preview` 本地预览。
- 数据库：
  - `mysql -u <user> -p < init.sql` 初始化表结构与演示数据。

## 编码风格与命名规范
- Java：统一 4 空格缩进，包名保持在 `cn.poetize.*`；优先构造器注入；JPA 实体保留 `@Entity` 注解，MyBatis-Plus DO 使用 `@TableName`、`@TableId` 等注解放在 `mapper.entity` 包；Lombok 仅在明显减轻样板代码时使用。
- Vue/TypeScript：2 空格缩进，组件采用 `<script setup lang="ts">`；组件文件使用 PascalCase（如 `ArticleHero.vue`），Pinia Store 以 `useXxxStore` 命名。
- 代码格式化：遵循项目内置 ESLint/Prettier 配置；Java 代码使用 IDE 或团队一致的格式化规则。

## 测试约定
- 后端测试使用 Spring Boot + JUnit 5。集成测试置于 `backend/src/test/java/cn/.../integration`，命名建议 `{TargetClass}Test / IT`。
- MyBatis-Plus 迁移时建议新增针对 Mapper 的单元测试（参考 `SiteSettingMapperTest`），验证 CRUD 行为与旧逻辑匹配。
- 前端暂未引入单元测试，请使用 `npx vue-tsc --noEmit` 进行类型检查；如需覆盖业务逻辑，可在 `frontend/src/__tests__` 中编写 Vitest。

## 提交与 PR 要求
- Commit 信息简洁、祈使句，首行 ≤72 字符，例如：`backend: add micro post like api`。
- Pull Request 模板建议包含：变更摘要、验证步骤（如 `mvn test`、`npm run build`）、关联 Issue、必要的截图或接口调用结果，以及是否涉及数据库/配置变更。
- 若引入破坏性变更或需要额外操作（如重新初始化数据库、更新配置），请在 PR 描述中明确提醒。

## 安全与配置提示
- 敏感信息统一通过环境变量传递，不要写死在代码或配置文件中。常用键包括 `APP_DATASOURCE_*`、`APP_JWT_*`、`APP_REDIS_*`、`APP_FILE_PLATFORM`、`S3_*` 等。
- 对象存储统一使用 `org.dromara.x-file-storage` 组件，目前默认平台为 `amazon-s3-1`，在 `application.yml` 中配置。
- CORS 设置可通过 `app.cors.*` 参数调整（默认允许 `http://localhost:5173`）。

## MyBatis-Plus & 迁移说明
- MyBatis-Plus 基础配置位于 `cn.poetize.blog.config.MybatisPlusConfig`，通过环境变量 `APP_MYBATIS_ENABLED=true` 激活后会扫描 `cn.poetize.blog.mapper`，并启用分页插件。
- 目前仍与 Spring Data JPA 并行运作，迁移单个模块时请先为 Mapper/Service 编写对应测试，通过后再移除 JPA Repository。
- 默认 Mapper XML 路径为 `backend/src/main/resources/mapper/`，也可直接使用 MyBatis-Plus 内置 CRUD。
