function saveLogin(data) {
  wx.setStorageSync('token', data.token)
  const userInfo = {
    workerId: data.workerId,
    workNo: data.workNo,
    name: data.name,
    isAdmin: data.isAdmin,
    firstLogin: data.firstLogin
  }
  wx.setStorageSync('userInfo', userInfo)
  getApp().globalData.userInfo = userInfo
  return userInfo
}

function logout() {
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
  getApp().globalData.userInfo = null
}

function getUser() {
  return wx.getStorageSync('userInfo') || getApp().globalData.userInfo
}

function ensureLogin() {
  const token = wx.getStorageSync('token')
  if (!token) {
    wx.reLaunch({ url: '/pages/login/login' })
    return false
  }
  return true
}

module.exports = { saveLogin, logout, getUser, ensureLogin }
