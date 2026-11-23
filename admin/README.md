# 星途报工 - Vue 管理后台

Vue 3 + Element Plus + Vite，对接 Spring Boot 后端 API。

## 启动

先启动后端（8080），再执行：

```bash
cd admin
npm install
npm run dev
```

浏览器打开：http://localhost:5173

默认账号：`admin` / `admin123`

## 功能菜单

- 工作台：本月汇总 + 近7日趋势
- 报工管理：多条件查询、删除、导出 Excel
- 批次管理：创建、进度、状态
- 零件管理 / 工序配置
- 工序管理（含工价）
- 工人管理（重置密码、工序权限）
- 系统日志（操作日志 / 登录日志）
