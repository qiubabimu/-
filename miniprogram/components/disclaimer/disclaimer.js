const STORAGE_KEY = 'disclaimer_accepted_v1'

const DISCLAIMER_TEXT =
  '欢迎使用「泌阳县长盈电子有限公司」报工小程序。\n\n' +
  '一、本小程序仅供企业内部车间生产报工、计件统计与管理使用，不向不特定社会公众提供经营活动。工具数据仅作统计参考，不直接作为薪酬兑付依据。\n\n' +
  '二、用户应妥善保管本人工号与密码，不得将账号借给他人使用。因账号保管不善导致的数据异常或损失，由用户自行承担。\n\n' +
  '三、用户在报工时应如实填写成品数量、报废数量等信息。因虚假填报、误操作产生的统计偏差与责任，由填报人及相关责任人承担。\n\n' +
  '四、本小程序可能收集并处理与报工相关的必要信息（如工号、姓名、报工记录、设备信息、登录日志等），仅用于生产管理、工资核算与安全审计，不会用于与业务无关的用途。\n\n' +
  '五、系统按现有技术条件尽力保障服务稳定与数据安全，但不对因不可抗力、网络故障、第三方服务异常等造成的服务中断或数据影响作出额外承诺。\n\n' +
  '六、管理员有权对违规账号采取停用、重置密码等管理措施。\n\n' +
  '七、继续使用本小程序，即表示您已阅读并理解本声明内容。如不同意，请停止使用并联系管理员。\n\n' +
  '点击下方「已阅读」即表示已知悉上述内容。'

Component({
  data: {
    visible: false,
    content: DISCLAIMER_TEXT
  },
  lifetimes: {
    attached() {
      this.tryShow()
    }
  },
  pageLifetimes: {
    show() {
      this.tryShow()
    }
  },
  methods: {
    tryShow() {
      const accepted = wx.getStorageSync(STORAGE_KEY)
      this.setData({ visible: !accepted })
    },
    onAccept() {
      wx.setStorageSync(STORAGE_KEY, '1')
      this.setData({ visible: false })
      this.triggerEvent('accepted')
    },
    noop() {}
  }
})
