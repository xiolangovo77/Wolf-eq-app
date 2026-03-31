const app = getApp()

Page({
  data: {
    source: 'diagnosis',
    report: {},
    scoreItems: [],
    ringImageUrl: '',
    pendingRingImageUrl: '',
    ringImageReady: false
  },

  onLoad(options) {
    const report = app.globalData.latestReport || {}
    this.setData({
      source: options.source || 'diagnosis',
      report,
      scoreItems: this.buildScoreItems(report),
      ringImageUrl: '',
      pendingRingImageUrl: '',
      ringImageReady: false
    })
  },

  onReady() {
    if (this.data.report && this.data.report.totalScore !== undefined) {
      // 先绘制可见 canvas，确保首屏快速看到圆环；再异步转换图片。
      wx.nextTick(() => {
        this.drawScoreRing(this.data.report.totalScore)
      })
    }
  },

  buildScoreItems(report) {
    const clamp = (v) => Math.max(0, Math.min(25, Number(v || 0)))
    const toPercent = (v) => (clamp(v) / 25) * 100
    return [
      { label: '自我认知', score: clamp(report.scoreSelfAwareness), percent: toPercent(report.scoreSelfAwareness), color: '#7fe489' },
      { label: '自我管理', score: clamp(report.scoreSelfManagement), percent: toPercent(report.scoreSelfManagement), color: '#f2ce09' },
      { label: '社会认知', score: clamp(report.scoreSocialAwareness), percent: toPercent(report.scoreSocialAwareness), color: '#71bdf5' },
      { label: '关系管理', score: clamp(report.scoreRelationManagement), percent: toPercent(report.scoreRelationManagement), color: '#f4a385' }
    ]
  },

  drawScoreRing(totalScore) {
    const score = Math.max(0, Math.min(100, Number(totalScore || 0)))
    const query = this.createSelectorQuery()
    query.select('#scoreRing').fields({ node: true, size: true }).exec((res) => {
      const result = res && res[0]
      if (!result || !result.node) return

      const canvas = result.node
      const ctx = canvas.getContext('2d')
      const dpr = wx.getWindowInfo ? wx.getWindowInfo().pixelRatio : (wx.getSystemInfoSync().pixelRatio || 1)
      const cssSize = result.width || 140
      const size = Math.round(cssSize * dpr)
      canvas.width = size
      canvas.height = size

      const center = size / 2
      const radius = size * 0.33
      const lineWidth = Math.max(8, size * 0.05)
      const start = -Math.PI / 2
      const end = start + (Math.PI * 2 * score) / 100

      ctx.clearRect(0, 0, size, size)

      // 画底圈
      ctx.beginPath()
      ctx.lineWidth = lineWidth
      ctx.strokeStyle = '#ececf1'
      ctx.arc(center, center, radius, 0, Math.PI * 2)
      ctx.stroke()

      // 画进度圈
      ctx.beginPath()
      ctx.lineWidth = lineWidth
      ctx.strokeStyle = '#f565b7'
      ctx.lineCap = 'round'
      ctx.arc(center, center, radius, start, end)
      ctx.stroke()

      // 画文字
      const text = `${Math.round(score)}分`
      ctx.fillStyle = '#f565b7'
      ctx.textAlign = 'center'
      ctx.textBaseline = 'middle'
      ctx.font = `700 ${Math.round(size * 0.19)}px sans-serif`
      ctx.fillText(text, center, center)

      // 保留转换图片流程，但延后执行，避免首屏圆环显示被转换过程拖慢。
      setTimeout(() => {
        this.convertRingCanvasToImage(canvas)
      }, 180)
    })
  },

  convertRingCanvasToImage(canvas) {
    wx.canvasToTempFilePath({
      canvas,
      success: (res) => {
        this.setData({
          pendingRingImageUrl: res.tempFilePath,
          ringImageReady: false
        })
      },
      fail: (err) => {
        console.error('Canvas转图片失败', err)
      }
    })
  },

  onRingImageLoad() {
    if (!this.data.pendingRingImageUrl) return
    this.setData({
      ringImageUrl: this.data.pendingRingImageUrl,
      pendingRingImageUrl: '',
      ringImageReady: true
    })
  },

  goBackBySource() {
    wx.switchTab({
      url: '/pages/home/home'
    })
  }
})