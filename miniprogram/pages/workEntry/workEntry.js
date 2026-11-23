const api = require('../../api/index')
const { ensureLogin } = require('../../utils/auth')
const { formatMoney, today } = require('../../utils/format')

Page({
  data: {
    step: 1,
    parts: [],
    batches: [],
    processes: [],
    myProcessIds: [],
    selectedPart: null,
    selectedBatch: null,
    selectedProcess: null,
    goodCount: '',
    badCount: '0',
    estimateText: '0.00',
    submitting: false
  },
  async onLoad() {
    if (!ensureLogin()) return
    await this.loadParts()
    await this.loadMyProcesses()
  },
  async loadParts() {
    const parts = (await api.getParts(1)) || []
    this.setData({ parts })
  },
  async loadMyProcesses() {
    const list = (await api.getMyProcesses()) || []
    this.setData({ myProcessIds: list.map((i) => i.processId) })
  },
  async pickPart(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      selectedPart: item,
      selectedBatch: null,
      selectedProcess: null,
      step: 2
    })
    const batches = (await api.getAvailableBatches(item.id)) || []
    this.setData({
      batches: batches.map((b) => ({
        ...b,
        completionRateText: Number(b.completionRate || 0).toFixed(1)
      }))
    })
  },
  async pickBatch(e) {
    const item = e.currentTarget.dataset.item
    this.setData({ selectedBatch: item, selectedProcess: null, step: 3 })
    const partProcesses = (await api.getPartProcesses(this.data.selectedPart.id)) || []
    const allowed = new Set(this.data.myProcessIds)
    // 管理员 myProcessIds 会包含全部；工人只保留授权工序
    const processes = partProcesses
      .filter((p) => allowed.has(p.processId))
      .map((p) => ({
        processId: p.processId,
        processName: p.processName,
        unitPrice: p.unitPrice,
        sortOrder: p.sortOrder
      }))
    this.setData({ processes })
  },
  pickProcess(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      selectedProcess: item,
      step: 4,
      goodCount: '',
      badCount: '0',
      estimateText: '0.00'
    })
  },
  prev() {
    const step = Math.max(1, this.data.step - 1)
    this.setData({ step })
  },
  onGood(e) {
    this.setData({ goodCount: e.detail.value })
    this.calc()
  },
  onBad(e) {
    this.setData({ badCount: e.detail.value })
  },
  calc() {
    const good = Number(this.data.goodCount || 0)
    const price = Number(this.data.selectedProcess?.unitPrice || 0)
    this.setData({ estimateText: formatMoney(good * price) })
  },
  async onSubmit() {
    const good = Number(this.data.goodCount || 0)
    const bad = Number(this.data.badCount || 0)
    if (good < 0 || bad < 0 || good + bad <= 0) {
      wx.showToast({ title: '请填写有效数量', icon: 'none' })
      return
    }
    this.setData({ submitting: true })
    try {
      const res = await api.submitRecord({
        batchId: this.data.selectedBatch.id,
        processId: this.data.selectedProcess.processId,
        goodCount: good,
        badCount: bad,
        workDate: today()
      })
      wx.showModal({
        title: '报工成功',
        content: `金额 ¥${formatMoney(res.totalPrice)}`,
        showCancel: false,
        success: () => wx.navigateBack()
      })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
