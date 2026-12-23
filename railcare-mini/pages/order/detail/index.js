const { request, ensureOpenid, STATUS_MAP, EVENT_LABEL } = require('../../../utils/request')

Page({
  data: {
    order: {},
    elder: {},
    events: [],
    statusLabel: '',
    statusCls: '',
    EVENT_LABEL
  },

  onLoad(options) {
    this.orderNo = options.orderNo
    this.load()
  },

  onPullDownRefresh() {
    this.load().then(() => wx.stopPullDownRefresh())
  },

  async load() {
    const data = await request({ url: `/orders/${this.orderNo}` })
    const st = STATUS_MAP[data.order.status]
    this.setData({
      order: data.order,
      elder: data.elder || {},
      events: data.events || [],
      statusLabel: st.text,
      statusCls: st.cls
    })
  },

  callStaff() {
    wx.showModal({
      title: '联系车站工作人员',
      content: '演示版：可拨打车站服务电话 12306，或由工作人员在后台主动联系您。',
      showCancel: false
    })
  }
})
