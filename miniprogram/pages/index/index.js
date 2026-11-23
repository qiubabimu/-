const api = require('../../api/index')
const { ensureLogin, getUser } = require('../../utils/auth')
const { formatMoney, today } = require('../../utils/format')

Page({
  data: {
    name: '',
    workNo: '',
    summary: { totalGood: 0, totalBad: 0, totalPriceText: '0.00' }
  },
  onShow() {
    if (!ensureLogin()) return
    const user = getUser() || {}
    this.setData({ name: user.name || '', workNo: user.workNo || '' })
    this.loadSummary()
  },
  async loadSummary() {
    try {
      const d = today()
      const data = await api.getWorkerSummary({ start: d, end: d })
      this.setData({
        summary: {
          totalGood: data.totalGood || 0,
          totalBad: data.totalBad || 0,
          totalPriceText: formatMoney(data.totalPrice)
        }
      })
    } catch (e) {}
  },
  goEntry() {
    wx.navigateTo({ url: '/pages/workEntry/workEntry' })
  },
  goRecords() {
    wx.switchTab({ url: '/pages/records/records' })
  },
  goStats() {
    wx.switchTab({ url: '/pages/statistics/statistics' })
  }
})
