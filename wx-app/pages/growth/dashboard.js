const app = getApp()

Page({
  data: {
    loading: false,
    rangeType: '7d',
    trendList: [],
    radar: {
      scoreSelfAwareness: '0.00',
      scoreSelfManagement: '0.00',
      scoreSocialAwareness: '0.00',
      scoreRelationManagement: '0.00'
    }
  },

  onShow() {
    this.loadData()
  },

  onRangeChange(e) {
    const rangeType = e.currentTarget.dataset.type
    this.setData({ rangeType })
    this.loadData()
  },

  async loadData() {
    if (this.data.loading) return
    this.setData({ loading: true })
    try {
      const payload = this.buildDateRange()
      const [trend, radar] = await Promise.all([
        this.requestTrend(payload),
        this.requestRadar(payload)
      ])

      this.setData({
        trendList: (trend || []).map((item) => ({
          date: item.date,
          totalScore: this.formatNumber(item.totalScore)
        })),
        radar: {
          scoreSelfAwareness: this.formatNumber(radar.scoreSelfAwareness),
          scoreSelfManagement: this.formatNumber(radar.scoreSelfManagement),
          scoreSocialAwareness: this.formatNumber(radar.scoreSocialAwareness),
          scoreRelationManagement: this.formatNumber(radar.scoreRelationManagement)
        }
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  buildDateRange() {
    const endDate = new Date()
    let startDate = new Date(endDate)
    if (this.data.rangeType === '7d') {
      startDate.setDate(endDate.getDate() - 6)
    } else if (this.data.rangeType === '30d') {
      startDate.setDate(endDate.getDate() - 29)
    } else {
      startDate.setFullYear(1970, 0, 1)
      startDate.setDate(1)
    }
    return {
      startDate: this.formatDate(startDate),
      endDate: this.formatDate(endDate)
    }
  },

  formatDate(date) {
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${d}`
  },

  formatNumber(value) {
    const num = Number(value || 0)
    return num.toFixed(2)
  },

  requestTrend(data) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/eq/growth/trend`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data,
        success: (res) => this.resolveResult(res, resolve, reject),
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  },

  requestRadar(data) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/eq/growth/radar`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data,
        success: (res) => this.resolveResult(res, resolve, reject),
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  },

  resolveResult(res, resolve, reject) {
    if (res.statusCode !== 200) {
      reject(new Error(`请求失败: ${res.statusCode}`))
      return
    }
    const body = res.data || {}
    if (body.code !== 1) {
      reject(new Error(body.msg || '后端返回失败'))
      return
    }
    resolve(body.data || {})
  }
})
