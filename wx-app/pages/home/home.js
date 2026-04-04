Page({
  data: {
    nickName: '修炼者',
    avatarUrl: '',
    showAvatarMenu: false
  },

  onShow() {
    this.updateTabBarSelected()
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.redirectTo({
        url: '/pages/index/index'
      })
      return
    }

    const profile = wx.getStorageSync('profile') || {}
    this.setData({
      nickName: profile.nickName || '修炼者',
      avatarUrl: profile.avatarUrl || profile.headImgUrl || profile.headimgurl || '',
      showAvatarMenu: false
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

  goMoments() {
    wx.navigateTo({
      url: '/pages/moments/form'
    })
  },

  goEqCoach() {
    wx.navigateTo({
      url: '/pages/eqcoach/list'
    })
  },

  goDateManus() {
    wx.navigateTo({
      url: '/pages/datemanus/index'
    })
  },

  onLogout() {
    this.setData({ showAvatarMenu: false })
    wx.removeStorageSync('token')
    wx.removeStorageSync('profile')
    wx.redirectTo({
      url: '/pages/index/index'
    })
  },

  onToggleAvatarMenu() {
    this.setData({
      showAvatarMenu: !this.data.showAvatarMenu
    })
  },

  onHideAvatarMenu() {
    if (!this.data.showAvatarMenu) return
    this.setData({ showAvatarMenu: false })
  },

  updateTabBarSelected() {
    if (typeof this.getTabBar !== 'function') return
    const tabBar = this.getTabBar()
    if (!tabBar || typeof tabBar.setData !== 'function') return
    tabBar.setData({ selected: 0, hidden: false })
  }
})
