const { request, ensureOpenid } = require('../../utils/request')

Page({
  data: { urgent: null },

  onShow() {
    this.loadUrgent()
  },

  async loadUrgent() {
    const openid = await ensureOpenid()
    if (!openid) return
    const list = await request({ url: `/messages?openid=${openid}` })
    const urgent = (list || []).find((m) => m.level === 1 && m.readFlag === 0)
    this.setData({ urgent })
  },

  goApply() {
    wx.navigateTo({ url: '/pages/apply/step/index' })
  },
  goOrders() {
    wx.switchTab({ url: '/pages/order/list/index' })
  },
  goMessages() {
    wx.switchTab({ url: '/pages/message/list/index' })
  },
  goElders() {
    wx.navigateTo({ url: '/pages/elder/list/index' })
  }
})
