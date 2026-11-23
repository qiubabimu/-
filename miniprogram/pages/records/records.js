const api = require('../../api/index')
const { ensureLogin } = require('../../utils/auth')
const { formatMoney } = require('../../utils/format')

Page({
  data: {
    list: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },
  onShow() {
    if (!ensureLogin()) return
    this.reload()
  },
  onPullDownRefresh() {
    this.reload().finally(() => wx.stopPullDownRefresh())
  },
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore()
    }
  },
  async reload() {
    this.setData({ page: 1, list: [], hasMore: true })
    await this.loadMore()
  },
  async loadMore() {
    if (this.data.loading) return
    this.setData({ loading: true })
    try {
      const data = await api.getMyRecords({ page: this.data.page, size: this.data.size })
      const records = (data.records || []).map((i) => ({
        ...i,
        totalPriceText: formatMoney(i.totalPrice)
      }))
      const list = this.data.page === 1 ? records : this.data.list.concat(records)
      const hasMore = list.length < (data.total || 0)
      this.setData({
        list,
        hasMore,
        page: this.data.page + 1
      })
    } finally {
      this.setData({ loading: false })
    }
  }
})
