## 前端模块概览

该目录包含基于 Vue 3 + TypeScript + Vite 的单页应用，提供：

- 首页文章流与精选模块
- 全中文 UI，含分类、标签、搜索、友链、评论等视图
- 管理后台（文章、分类、标签、评论维护）

### 本地开发

```bash
npm install
npm run dev
```

### 生产构建

```bash
npm run build
npm run preview # 可选：本地预览构建产物
```

### 参考

- 后端服务与环境配置请查看仓库根目录的 `README.md`
- API 封装位于 `src/api`，状态集中在 Pinia stores (`src/store`)
- 管理后台视图位于 `src/views/admin`
