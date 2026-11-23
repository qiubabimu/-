# 车间零件工序报工统计系统 - 后端

基于设计文档 v4.0 实现的 Spring Boot 服务端。

## 技术栈

- Spring Boot 3.2 + JDK 17/21
- MyBatis-Plus + MySQL 8.0（金额 `DECIMAL(19,4)`）
- JWT + Spring Security + BCrypt
- Knife4j（Swagger3）
- EasyExcel 导出

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < sql/workshop_db.sql
```

### 2. 修改数据库连接

编辑 `src/main/resources/application.yml` 中的 `spring.datasource`。

### 3. 启动后端

```bash
mvn clean package -DskipTests
java -jar target/workshop-backend-1.0.0.jar
```

### 4. 启动管理后台

```bash
cd admin
npm install
npm run dev
```

访问：http://localhost:5173 （API 代理到 8080）

接口文档：http://localhost:8080/doc.html

### 5. 微信小程序（工人端）

用微信开发者工具打开 `miniprogram` 目录。

**AppID / 域名配置**见：`docs/wechat-config.md`

- 后端：`application.yml` → `wechat.miniapp`
- 小程序：`config.js`、`project.config.json`
- 校验：`GET /api/config/public`

## 默认账号

| 角色 | 工号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123 |
| 工人 | W001 | worker123 |
| 工人 | W002 | worker123 |
| 工人 | W003 | worker123 |

首次启动且表为空时，会自动初始化示例零件、工序与权限。

## 核心接口

- `POST /api/auth/login` 登录
- `POST /api/records/submit` 报工（校验权限/防超批次/快照单价/防重复）
- `GET /api/statistics/*` 个人与全局统计
- `GET /api/statistics/export` 导出 Excel

请求头：`Authorization: Bearer <token>`
