const { request, ensureOpenid, STATUS_MAP } = require('../../../utils/request')

Page({
  data: {
    tabs: [
      { label: '全部', value: '' },
      { label: '待审核', value: 'PENDING_REVIEW' },
      { label: '审核通过', value: 'APPROVED' },
      { label: '站内看护', value: 'IN_STATION' },
      { label: '行程中', value: 'IN_TRIP' },
      { label: '已完成', value: 'COMPLETED' }
    ],
    current: '',
    orders: [],
    list: [],
    STATUS_MAP
  },

  onShow() {
    this.load()
  },

  async load() {
    const openid = await ensureOpenid()
    if (!openid) return
    const status = this.data.current
    const url = `/orders?openid=${openid}` + (status ? `&status=${status}` : '')
    const orders = await request({ url })
    this.setData({ orders: orders || [], list: orders || [] })
  },

  switchTab(e) {
    this.setData({ current: e.currentTarget.dataset.value })
    this.load()
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/order/detail/index?orderNo=${e.currentTarget.dataset.no}` })
  },

  goApply() {
    wx.navigateTo({ url: '/pages/apply/step/index' })
  }
})
