const { request, ensureOpenid } = require('../../../utils/request')

Page({
  data: {
    mobilityOptions: ['可自理', '需搀扶', '轮椅'],
    form: {
      name: '',
      idCard: '',
      gender: 0,
      birthDate: '',
      phone: '',
      mobility: '可自理',
      medicalHistory: '',
      allergy: ''
    }
  },

  onGender(e) {
    this.setData({ 'form.gender': Number(e.detail.value) })
  },
  onBirth(e) {
    this.setData({ 'form.birthDate': e.detail.value })
  },
  onMobility(e) {
    this.setData({ 'form.mobility': this.data.mobilityOptions[e.detail.value] })
  },

  async save() {
    const { form } = this.data
    if (!form.name.trim()) {
      wx.showToast({ title: '请填写姓名', icon: 'none' })
      return
    }
    if (!/^\d{17}[\dXx]$/.test(form.idCard)) {
      wx.showToast({ title: '身份证号格式不正确', icon: 'none' })
      return
    }
    const openid = await ensureOpenid()
    await request({
      url: '/elders',
      method: 'POST',
      data: { ...form, familyOpenid: openid }
    })
    wx.showToast({ title: '保存成功' })
    setTimeout(() => wx.navigateBack(), 600)
  }
})
