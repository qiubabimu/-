const { ensureLogin, getUser, logout } = require('../../utils/auth')

Page({
  data: {
    name: '',
    workNo: '',
    nameText: ''
  },
  onShow() {
    if (!ensureLogin()) return
    const user = getUser() || {}
    this.setData({
      name: user.name || '',
      workNo: user.workNo || '',
      nameText: (user.name || '工').slice(0, 1)
    })
  },
  goChangePassword() {
    wx.navigateTo({ url: '/pages/changePassword/changePassword' })
  },
  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确认退出登录？',
      success: (res) => {
        if (res.confirm) {
          logout()
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
