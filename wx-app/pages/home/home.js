Page({
  data: {
    nickName: '修炼者'
  },

  onShow() {
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.redirectTo({
        url: '/pages/index/index'
      })
      return
    }

    const profile = wx.getStorageSync('profile') || {}
    this.setData({
      nickName: profile.nickName || '修炼者'
    })
  },

  goDiagnosis() {
    wx.navigateTo({
      url: '/pages/diagnosis/form'
    })
  },

  goSandbox() {
    wx.navigateTo({
      url: '/pages/sandbox/setup'
    })
  },

  onLogout() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('profile')
    wx.redirectTo({
      url: '/pages/index/index'
    })
  }
})
