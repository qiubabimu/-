/**
 * 小程序运行环境配置
 * - appId 须与后端 wechat.miniapp.app-id、project.config.json 的 appid 一致
 * - 正式版 baseUrl 必须是已在微信公众平台配置的 https 合法域名
 */
const ENV = 'dev' // 'dev' | 'prod'

const CONFIG = {
  // 与微信公众平台、后端 application.yml 中 app-id 保持一致
  appId: 'wx4edc098be6f5b3ae',

  dev: {
    // 本地/真机调试：开发者工具可勾选「不校验合法域名」
    // 测试服务器
    baseUrl: 'http://47.98.101.24:8080'
  },

  prod: {
    // 上线前改为已备案 HTTPS 域名（与后端 wechat.miniapp.api-base-url / request-domain 一致）
    baseUrl: 'https://api.your-domain.com'
  }
}

function getConfig() {
  const envConf = CONFIG[ENV] || CONFIG.dev
  return {
    env: ENV,
    appId: CONFIG.appId,
    baseUrl: envConf.baseUrl
  }
}

module.exports = {
  ENV,
  CONFIG,
  getConfig
}
