const { request, ensureOpenid } = require('../../../utils/request')

Page({
  data: { list: [] },

  onShow() {
    this.load()
  },

  async load() {
    const openid = await ensureOpenid()
    if (!openid) return
    const list = await request({ url: `/elders?openid=${openid}` })
    this.setData({ list: list || [] })
  },

  add() {
    wx.navigateTo({ url: '/pages/elder/edit/index' })
  }
})
