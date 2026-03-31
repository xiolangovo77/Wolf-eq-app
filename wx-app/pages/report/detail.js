const app = getApp()

Page({
  data: {
    source: 'diagnosis',
    report: {}
  },

  onLoad(options) {
    this.setData({
      source: options.source || 'diagnosis',
      report: app.globalData.latestReport || {}
    })
  },

  goBackBySource() {
    wx.switchTab({
      url: '/pages/home/home'
    })
  }
})
