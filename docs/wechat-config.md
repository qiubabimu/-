# 微信小程序 AppID 与域名配置说明

## 1. 三处 AppID 必须一致

| 位置 | 配置项 |
|------|--------|
| 微信公众平台 | 开发 → 开发管理 → 开发设置 → AppID |
| 后端 | `application.yml` → `wechat.miniapp.app-id` |
| 小程序 | `project.config.json` → `appid` 与 `config.js` → `appId` |

当前示例 AppID：`wx4edc098be6f5b3ae`（请按你的小程序修改）。

## 2. AppSecret（仅后端）

```yaml
wechat:
  miniapp:
    app-secret: ${WECHAT_MINIAPP_SECRET:}
```

Windows 示例：

```bat
set WECHAT_MINIAPP_SECRET=你的AppSecret
```

**不要**把 AppSecret 写进小程序代码或提交到 Git。

## 3. 服务器域名（微信公众平台必配）

登录 [微信公众平台](https://mp.weixin.qq.com) → 开发 → 开发管理 → 开发设置 → **服务器域名**：

| 类型 | 填写示例 | 后端对应配置 |
|------|----------|--------------|
| request 合法域名 | `https://api.your-domain.com` | `wechat.miniapp.request-domain` |
| uploadFile 合法域名 | 同上 | `wechat.miniapp.upload-domain` |
| downloadFile 合法域名 | 同上 | `wechat.miniapp.download-domain` |
| socket 合法域名 | 按需 | `wechat.miniapp.socket-domain` |

要求：
- 必须 **HTTPS**
- 域名已备案（国内）
- 不要带路径，不要以 `/` 结尾

后端同步填写：

```yaml
wechat:
  miniapp:
    request-domain: https://api.your-domain.com
    api-base-url: https://api.your-domain.com
    upload-domain: https://api.your-domain.com
    download-domain: https://api.your-domain.com
```

## 4. 小程序请求地址

编辑 `miniprogram/config.js`：

```js
const ENV = 'prod' // 上线改为 prod
prod: {
  baseUrl: 'https://api.your-domain.com'
}
```

## 5. 管理后台 CORS 域名

```yaml
wechat:
  miniapp:
    admin-origins:
      - https://admin.your-domain.com
      - http://localhost:5173   # 仅本地
```

## 6. 校验配置是否生效

启动后端后访问（无需登录）：

`GET http://localhost:8080/api/config/public`

返回中可看到 `appId`、`apiBaseUrl`、`requestDomain` 等（**不会**返回 AppSecret）。

## 7. 生产启动示例

```bash
set WECHAT_MINIAPP_SECRET=xxx
set WECHAT_REQUEST_DOMAIN=https://api.your-domain.com
set WECHAT_API_BASE_URL=https://api.your-domain.com
set JWT_SECRET=长随机串
java -jar workshop-backend-1.0.0.jar --spring.profiles.active=prod
```
