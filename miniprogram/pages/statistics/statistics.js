const api = require('../../api/index')
const { ensureLogin } = require('../../utils/auth')
const { formatMoney, today, startOfWeek, startOfMonth } = require('../../utils/format')

Page({
  data: {
    period: 'day',
    summary: { totalGood: 0, totalBad: 0, totalPriceText: '0.00' },
    byProcess: [],
    daily: []
  },
  onShow() {
    if (!ensureLogin()) return
    this.loadAll()
  },
  switchPeriod(e) {
    this.setData({ period: e.currentTarget.dataset.period })
    this.loadAll()
  },
  range() {
    const end = today()
    if (this.data.period === 'week') return { start: startOfWeek(), end }
    if (this.data.period === 'month') return { start: startOfMonth(), end }
    return { start: end, end }
  },
  async loadAll() {
    const params = this.range()
    try {
      const [summary, byProcess, daily] = await Promise.all([
        api.getWorkerSummary(params),
        api.getWorkerByProcess(params),
        api.getWorkerDaily(params)
      ])
      this.setData({
        summary: {
          totalGood: summary.totalGood || 0,
          totalBad: summary.totalBad || 0,
          totalPriceText: formatMoney(summary.totalPrice)
        },
        byProcess: (byProcess || []).map((i) => ({
          ...i,
          totalPriceText: formatMoney(i.totalPrice)
        })),
        daily: (daily || []).map((i) => ({
          ...i,
          totalPriceText: formatMoney(i.totalPrice)
        }))
      })
    } catch (e) {}
  }
})
