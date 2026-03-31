Component({
  data: {
    selected: 0,
    hidden: false
  },
  methods: {
    goHome() {
      this.setData({ selected: 0 })
      wx.switchTab({ url: '/pages/home/home' })
    },
    goGrowth() {
      this.setData({ selected: 1 })
      wx.switchTab({ url: '/pages/growth/dashboard' })
    }
  }
})
