const app = getApp()

Page({
  data: {
    loading: false,
    rangeType: '7d',
    rangeIndex: 0,
    rangeLabels: ['近 7 天', '近 30 天', '全部'],
    rangeValues: ['7d', '30d', 'all'],
    trendList: [],
    radar: {
      scoreSelfAwareness: '0.00',
      scoreSelfManagement: '0.00',
      scoreSocialAwareness: '0.00',
      scoreRelationManagement: '0.00'
    }
  },

  onShow() {
    this.updateTabBarSelected()
    this.loadData()
  },

  onRangePickerChange(e) {
    const rangeIndex = Number(e.detail.value || 0)
    const rangeType = this.data.rangeValues[rangeIndex] || '7d'
    this.setData({ rangeIndex, rangeType })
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

      const trendList = (trend || []).map((item) => ({
        date: item.date,
        totalScore: this.formatNumber(item.totalScore)
      }))
      const radarData = {
        scoreSelfAwareness: this.formatNumber(radar.scoreSelfAwareness),
        scoreSelfManagement: this.formatNumber(radar.scoreSelfManagement),
        scoreSocialAwareness: this.formatNumber(radar.scoreSocialAwareness),
        scoreRelationManagement: this.formatNumber(radar.scoreRelationManagement)
      }

      this.setData({
        trendList,
        radar: radarData
      }, () => {
        this.drawTrendChart(trendList)
        this.drawRadarChart(radarData)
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

  drawTrendChart(trendList) {
    if (!Array.isArray(trendList) || trendList.length === 0) return
    const ctx = wx.createCanvasContext('trendCanvas', this)
    const width = 300
    const height = 180
    const padding = { top: 18, right: 10, bottom: 28, left: 28 }
    const chartWidth = width - padding.left - padding.right
    const chartHeight = height - padding.top - padding.bottom

    const values = trendList.map((item) => Number(item.totalScore) || 0)
    const yMin = 0
    const yMax = 100
    const yRange = yMax - yMin

    ctx.setFillStyle('#ffffff')
    ctx.fillRect(0, 0, width, height)

    ctx.setStrokeStyle('rgba(130, 120, 255, 0.15)')
    ctx.setLineWidth(1)
    for (let i = 0; i <= 4; i += 1) {
      const y = padding.top + (chartHeight / 4) * i
      ctx.beginPath()
      ctx.moveTo(padding.left, y)
      ctx.lineTo(width - padding.right, y)
      ctx.stroke()
    }

    ctx.setFontSize(10)
    ctx.setFillStyle('#8a80bd')
    for (let i = 0; i <= 4; i += 1) {
      const val = 100 - 25 * i
      const y = padding.top + (chartHeight / 4) * i + 4
      ctx.fillText(val.toFixed(0), 8, y)
    }

    const points = values.map((v, i) => {
      const x = padding.left + (chartWidth * i) / Math.max(values.length - 1, 1)
      const safeValue = Math.max(yMin, Math.min(yMax, v))
      const y = padding.top + ((yMax - safeValue) / yRange) * chartHeight
      return { x, y, value: v }
    })

    ctx.beginPath()
    points.forEach((p, i) => {
      if (i === 0) ctx.moveTo(p.x, p.y)
      else ctx.lineTo(p.x, p.y)
    })
    ctx.setStrokeStyle('#7c7aff')
    ctx.setLineWidth(2)
    ctx.stroke()

    points.forEach((p) => {
      ctx.beginPath()
      ctx.arc(p.x, p.y, 2.5, 0, 2 * Math.PI)
      ctx.setFillStyle('#ff67ba')
      ctx.fill()
    })

    ctx.setFillStyle('#756ca9')
    ctx.setFontSize(9)
    points.forEach((p, i) => {
      if (i % Math.ceil(points.length / 4) === 0 || i === points.length - 1) {
        const date = trendList[i].date.slice(5)
        ctx.fillText(date, p.x - 14, height - 8)
      }
    })

    ctx.draw()
  },

  drawRadarChart(radarData) {
    const ctx = wx.createCanvasContext('radarCanvas', this)
    const width = 300
    const height = 200
    const centerX = width / 2
    const centerY = height / 2 + 2
    const radius = 62
    const labels = ['自我认知', '自我管理', '社会认知', '关系管理']
    const values = [
      Number(radarData.scoreSelfAwareness) || 0,
      Number(radarData.scoreSelfManagement) || 0,
      Number(radarData.scoreSocialAwareness) || 0,
      Number(radarData.scoreRelationManagement) || 0
    ]
    const maxVal = 25

    ctx.setFillStyle('#ffffff')
    ctx.fillRect(0, 0, width, height)

    for (let level = 1; level <= 5; level += 1) {
      const ratio = level / 5
      ctx.beginPath()
      for (let i = 0; i < 4; i += 1) {
        const angle = (-Math.PI / 2) + (Math.PI / 2) * i
        const x = centerX + Math.cos(angle) * radius * ratio
        const y = centerY + Math.sin(angle) * radius * ratio
        if (i === 0) ctx.moveTo(x, y)
        else ctx.lineTo(x, y)
      }
      ctx.closePath()
      ctx.setStrokeStyle('rgba(130, 120, 255, 0.15)')
      ctx.setLineWidth(1)
      ctx.stroke()
    }

    for (let i = 0; i < 4; i += 1) {
      const angle = (-Math.PI / 2) + (Math.PI / 2) * i
      const x = centerX + Math.cos(angle) * radius
      const y = centerY + Math.sin(angle) * radius
      ctx.beginPath()
      ctx.moveTo(centerX, centerY)
      ctx.lineTo(x, y)
      ctx.setStrokeStyle('rgba(130, 120, 255, 0.22)')
      ctx.stroke()
    }

    ctx.beginPath()
    values.forEach((val, i) => {
      const ratio = Math.max(0, Math.min(1, val / maxVal))
      const angle = (-Math.PI / 2) + (Math.PI / 2) * i
      const x = centerX + Math.cos(angle) * radius * ratio
      const y = centerY + Math.sin(angle) * radius * ratio
      if (i === 0) ctx.moveTo(x, y)
      else ctx.lineTo(x, y)
    })
    ctx.closePath()
    ctx.setFillStyle('rgba(124, 122, 255, 0.25)')
    ctx.fill()
    ctx.setStrokeStyle('#7c7aff')
    ctx.setLineWidth(2)
    ctx.stroke()

    ctx.setFontSize(10)
    ctx.setFillStyle('#6f63a5')
    labels.forEach((label, i) => {
      const angle = (-Math.PI / 2) + (Math.PI / 2) * i
      const x = centerX + Math.cos(angle) * (radius + 22)
      const y = centerY + Math.sin(angle) * (radius + 22)
      ctx.fillText(label, x - 20, y + 4)
    })

    ctx.draw()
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
  },

  updateTabBarSelected() {
    if (typeof this.getTabBar !== 'function') return
    const tabBar = this.getTabBar()
    if (!tabBar || typeof tabBar.setData !== 'function') return
    tabBar.setData({ selected: 1, hidden: true })
  },

  goHomeTab() {
    wx.switchTab({
      url: '/pages/home/home'
    })
  }
})
