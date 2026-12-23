const BASE = 'http://10.23.34.125:8081/api'

function ensureOpenid() {
  return new Promise((resolve) => {
    const cached = wx.getStorageSync('openid')
    if (cached) {
      resolve(cached)
      return
    }
    let times = 0
    const timer = setInterval(() => {
      const id = getApp().globalData.openid || wx.getStorageSync('openid')
      if (id) {
        clearInterval(timer)
        resolve(id)
      } else if (++times > 25) {
        clearInterval(timer)
        resolve('')
      }
    }, 200)
  })
}

function request({ url, method = 'GET', data }) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE + url,
      method,
      data,
      header: {
        'content-type': 'application/json',
        token: wx.getStorageSync('token') || ''
      },
      success(res) {
        if (res.statusCode === 200 && res.data && res.data.code === 0) {
          resolve(res.data.data)
        } else {
          const msg = (res.data && res.data.msg) || '请求失败'
          wx.showToast({ title: msg, icon: 'none' })
          reject(res.data)
        }
      },
      fail(err) {
        wx.showToast({ title: '网络异常，请确认后端已启动', icon: 'none' })
        reject(err)
      }
    })
  })
}

const STATUS_MAP = {
  PENDING_REVIEW: { text: '待审核', cls: 't-pending' },
  APPROVED: { text: '审核通过', cls: 't-approved' },
  IN_STATION: { text: '站内看护中', cls: 't-station' },
  IN_TRIP: { text: '行程进行中', cls: 't-trip' },
  COMPLETED: { text: '行程完成', cls: 't-completed' },
  TERMINATED: { text: '异常终止', cls: 't-terminated' }
}

const EVENT_LABEL = {
  SUBMIT: '提交申请',
  APPROVED: '审核通过',
  IN_STATION: '进站候车',
  IN_TRIP: '行程开始',
  PATROL: '巡视记录',
  ABNORMAL: '异常事件',
  COMPLETED: '行程完成',
  TERMINATED: '异常终止'
}

module.exports = { ensureOpenid, request, STATUS_MAP, EVENT_LABEL }
