const BASE = 'http://10.23.34.125:8081/api'

App({
  globalData: {
    openid: '',
    token: '',
    base: BASE
  },

  onLaunch() {
    const phone = wx.getStorageSync('phone') || '13900001111'
    wx.setStorageSync('phone', phone)
    this.login(phone)
  },

  login(phone) {
    wx.request({
      url: BASE + '/auth/family/login',
      method: 'POST',
      header: { 'content-type': 'application/json' },
      data: { phone },
      success: (res) => {
        if (res.data && res.data.code === 0) {
          const { openid, token } = res.data.data
          this.globalData.openid = openid
          this.globalData.token = token
          wx.setStorageSync('openid', openid)
          wx.setStorageSync('token', token)
        }
      }
    })
  }
})
