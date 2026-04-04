Page({
  onShow() {
    wx.setNavigationBarTitle({ title: '约会特工' })
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.redirectTo({ url: '/pages/index/index' })
    }
  },

  onEnterChat() {
    wx.navigateTo({ url: '/pages/datemanus/chat' })
  }
})
