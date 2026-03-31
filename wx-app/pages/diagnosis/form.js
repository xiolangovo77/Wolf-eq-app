const app = getApp()

Page({
  data: {
    loading: false,
    form: {
      scenarioDescription: '',
      opponentIdentity: '',
      relationship: '',
      opponentSay: '',
      selfSay: ''
    }
  },

  onShow() {
    wx.setNavigationBarTitle({
      title: '扫地雷'
    })
  },

  onInput(e) {
    const { key } = e.currentTarget.dataset
    const value = e.detail.value
    this.setData({
      [`form.${key}`]: value
    })
  },

  async onSubmit() {
    if (this.data.loading) return
    const form = this.data.form
    if (!form.scenarioDescription || !form.opponentIdentity || !form.relationship || !form.opponentSay || !form.selfSay) {
      wx.showToast({ title: '请先填写完整', icon: 'none' })
      return
    }

    this.setData({ loading: true })
    try {
      const report = await this.requestDiagnosis(form)
      app.globalData.latestReport = report
      wx.navigateTo({
        url: '/pages/report/detail?source=diagnosis'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '提交失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  onBackHome() {
    wx.switchTab({
      url: '/pages/home/home'
    })
  },

  onNavBack() {
    const pages = getCurrentPages()
    if (pages.length > 1) {
      wx.navigateBack({
        delta: 1
      })
      return
    }
    this.onBackHome()
  },

  requestDiagnosis(data) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sweepmines`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data,
        success: (res) => {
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
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  }
})
