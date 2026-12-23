const { request, ensureOpenid } = require('../../../utils/request')

Page({
  data: { list: [] },

  onShow() {
    this.load()
  },

  async load() {
    const openid = await ensureOpenid()
    if (!openid) return
    const list = await request({ url: `/messages?openid=${openid}` })
    this.setData({ list: list || [] })
  },

  async open(e) {
    const id = e.currentTarget.dataset.id
    const orderNo = e.currentTarget.dataset.no
    await request({ url: `/messages/${id}/read`, method: 'POST' })
    if (orderNo) {
      wx.navigateTo({ url: `/pages/order/detail/index?orderNo=${orderNo}` })
    } else {
      this.load()
    }
  }
})
