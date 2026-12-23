const { request, ensureOpenid } = require('../../../utils/request')

Page({
  data: {
    steps: ['选择档案', '出行信息', '联系人', '预览提交'],
    step: 0,
    today: '',
    elders: [],
    elderName: '',
    errorField: '',
    submitting: false,
    form: {
      elderId: null,
      trainNo: '',
      departStation: '',
      arriveStation: '',
      travelDate: '',
      seatNo: '',
      contactName: '',
      contactPhone: ''
    }
  },

  onLoad() {
    const now = new Date()
    const y = now.getFullYear()
    const m = String(now.getMonth() + 1).padStart(2, '0')
    const d = String(now.getDate()).padStart(2, '0')
    this.setData({ today: `${y}-${m}-${d}` })
    this.loadElders()
  },

  async loadElders() {
    const openid = await ensureOpenid()
    if (!openid) return
    const elders = await request({ url: `/elders?openid=${openid}` })
    this.setData({ elders: elders || [] })
  },

  selectElder(e) {
    const id = Number(e.currentTarget.dataset.id)
    const elder = this.data.elders.find((x) => x.id === id)
    this.setData({
      'form.elderId': id,
      elderName: elder ? elder.name : '',
      'form.contactName': this.data.form.contactName || (elder ? '家属' : ''),
      'form.contactPhone': this.data.form.contactPhone || (elder && elder.phone ? elder.phone : '')
    })
  },

  goCreate() {
    wx.navigateTo({ url: '/pages/elder/edit/index' })
  },

  onDate(e) {
    this.setData({ 'form.travelDate': e.detail.value })
  },

  clearError() {
    this.setData({ errorField: '' })
  },

  next() {
    const { step, form } = this.data
    if (step === 0 && !form.elderId) {
      wx.showToast({ title: '请先选择老人档案', icon: 'none' })
      return
    }
    if (step === 1) {
      if (!/^[GD]\d{1,4}$/.test(form.trainNo)) {
        wx.showToast({ title: '车次格式不正确，如 G1234', icon: 'none' })
        return
      }
      if (!form.departStation || !form.arriveStation) {
        wx.showToast({ title: '请填写出发站和到达站', icon: 'none' })
        return
      }
      if (!form.travelDate) {
        wx.showToast({ title: '请选择出行日期', icon: 'none' })
        return
      }
    }
    if (step === 2) {
      if (!form.contactName) {
        wx.showToast({ title: '请填写联系人姓名', icon: 'none' })
        return
      }
      if (!/^1[3-9]\d{9}$/.test(form.contactPhone)) {
        this.setData({ errorField: 'contactPhone' })
        wx.showToast({ title: '手机号格式不正确', icon: 'none' })
        return
      }
    }
    this.setData({ step: step + 1 })
  },

  prev() {
    this.setData({ step: this.data.step - 1 })
  },

  async submit() {
    if (this.data.submitting) return
    this.setData({ submitting: true })
    try {
      const openid = await ensureOpenid()
      const orderNo = (await request({
        url: '/orders',
        method: 'POST',
        data: { ...this.data.form, openid }
      })).orderNo
      wx.showToast({ title: '提交成功' })
      setTimeout(() => {
        wx.redirectTo({ url: `/pages/order/detail/index?orderNo=${orderNo}` })
      }, 700)
    } finally {
      this.setData({ submitting: false })
    }
  }
})
