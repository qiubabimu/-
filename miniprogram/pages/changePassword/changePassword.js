const api = require('../../api/index')

Page({
  data: {
    force: false,
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    loading: false
  },
  onLoad(query) {
    this.setData({ force: query.force === '1' })
  },
  onOld(e) { this.setData({ oldPassword: e.detail.value }) },
  onNew(e) { this.setData({ newPassword: e.detail.value }) },
  onConfirm(e) { this.setData({ confirmPassword: e.detail.value }) },
  async onSubmit() {
    const { oldPassword, newPassword, confirmPassword, force } = this.data
    if (!oldPassword || !newPassword) {
      wx.showToast({ title: '请填写完整', icon: 'none' })
      return
    }
    if (newPassword.length < 6) {
      wx.showToast({ title: '新密码至少6位', icon: 'none' })
      return
    }
    if (newPassword !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }
    this.setData({ loading: true })
    try {
      await api.changePassword({ oldPassword, newPassword })
      const user = wx.getStorageSync('userInfo') || {}
      user.firstLogin = false
      wx.setStorageSync('userInfo', user)
      wx.showToast({ title: '修改成功', icon: 'success' })
      setTimeout(() => {
        if (force) {
          wx.switchTab({ url: '/pages/index/index' })
        } else {
          wx.navigateBack({ fail: () => wx.switchTab({ url: '/pages/profile/profile' }) })
        }
      }, 500)
    } finally {
      this.setData({ loading: false })
    }
  }
})
