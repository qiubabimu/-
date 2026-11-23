const api = require('../../api/index')
const { saveLogin } = require('../../utils/auth')

const DISCLAIMER_KEY = 'disclaimer_accepted_v1'

Page({
  data: {
    workNo: '',
    password: '',
    loading: false,
    errorMsg: '',
    locked: false,
    maxTip: 5,
    lockTip: 15
  },
  onShow() {
    this.tryEnterHome()
  },
  onDisclaimerAccepted() {
    this.tryEnterHome()
  },
  tryEnterHome() {
    if (!wx.getStorageSync(DISCLAIMER_KEY)) return
    if (wx.getStorageSync('token')) {
      wx.switchTab({ url: '/pages/index/index' })
    }
  },
  onWorkNo(e) {
    this.setData({ workNo: e.detail.value.trim(), errorMsg: '', locked: false })
  },
  onPassword(e) {
    this.setData({ password: e.detail.value, errorMsg: '', locked: false })
  },
  async onLogin() {
    if (!wx.getStorageSync(DISCLAIMER_KEY)) {
      this.setData({ errorMsg: '请先阅读并确认免责声明' })
      return
    }
    const { workNo, password } = this.data
    if (!workNo || !password) {
      this.setData({ errorMsg: '请输入工号和密码' })
      return
    }
    this.setData({ loading: true, errorMsg: '' })
    try {
      const data = await api.login({ workNo, password })
      const user = saveLogin(data)
      this.setData({ locked: false, errorMsg: '' })
      if (user.firstLogin) {
        wx.redirectTo({ url: '/pages/changePassword/changePassword?force=1' })
      } else {
        wx.switchTab({ url: '/pages/index/index' })
      }
    } catch (e) {
      const msg = (e && e.message) ? e.message : '登录失败'
      const locked = e && (e.code === 429 || msg.indexOf('锁定') >= 0)
      this.setData({
        errorMsg: msg,
        locked: !!locked
      })
    } finally {
      this.setData({ loading: false })
    }
  }
})
