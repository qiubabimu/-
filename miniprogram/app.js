const { getConfig } = require('./config')

const conf = getConfig()

App({
  globalData: {
    env: conf.env,
    appId: conf.appId,
    baseUrl: conf.baseUrl,
    userInfo: null
  },
  onLaunch() {
    console.log('[长盈电子报工] env=', conf.env, 'appId=', conf.appId, 'baseUrl=', conf.baseUrl)
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    if (token && userInfo) {
      this.globalData.userInfo = userInfo
    }
  }
})
