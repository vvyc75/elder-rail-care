Page({
  data: { phone: '', openid: '' },

  onShow() {
    this.setData({
      phone: wx.getStorageSync('phone'),
      openid: wx.getStorageSync('openid')
    })
  },

  changePhone() {
    wx.showModal({
      title: '切换演示手机号',
      editable: true,
      placeholderText: '输入 11 位手机号',
      success: (res) => {
        if (!res.confirm) return
        const phone = (res.content || '').trim()
        if (!/^1[3-9]\d{9}$/.test(phone)) {
          wx.showToast({ title: '手机号格式不正确', icon: 'none' })
          return
        }
        wx.setStorageSync('phone', phone)
        wx.removeStorageSync('openid')
        wx.removeStorageSync('token')
        getApp().login(phone)
        setTimeout(() => this.onShow(), 800)
      }
    })
  },

  about() {
    wx.showModal({
      title: '关于',
      content: '高铁独自出行老年旅客看护服务系统（家属端演示）\n后端：Spring Boot 3.2 + MySQL 8',
      showCancel: false
    })
  }
})
