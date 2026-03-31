const app = getApp()

Page({
  data: {
    loading: false,
    mode: 'random',
    form: {
      scenarioDescription: '',
      opponentIdentity: '',
      relationship: ''
    }
  },

  onModeChange(e) {
    const mode = e.currentTarget.dataset.mode
    this.setData({ mode })
  },

  onInput(e) {
    const { key } = e.currentTarget.dataset
    this.setData({
      [`form.${key}`]: e.detail.value
    })
  },

  onBackHome() {
    wx.switchTab({
      url: '/pages/home/home',
      fail: () => {
        wx.reLaunch({
          url: '/pages/home/home'
        })
      }
    })
  },

  async onCreate() {
    if (this.data.loading) return
    this.setData({ loading: true })
    try {
      let sandTable
      if (this.data.mode === 'random') {
        sandTable = await this.requestRandom()
      } else {
        const form = this.data.form
        if (!form.scenarioDescription || !form.opponentIdentity || !form.relationship) {
          wx.showToast({ title: '请填写完整配置', icon: 'none' })
          this.setData({ loading: false })
          return
        }
        sandTable = await this.requestCustom()
      }

      app.globalData.currentSandTable = sandTable || {}
      wx.navigateTo({
        url: '/pages/sandbox/chat'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '创建失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  requestRandom() {
    return new Promise((resolve, reject) => {
      const chatRoomId = Date.now()
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sandtable/randomize?chatRoomId=${chatRoomId}`,
        method: 'GET',
        header: {
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        success: (res) => this.resolveResult(res, resolve, reject),
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  },

  requestCustom() {
    return new Promise((resolve, reject) => {
      const payload = {
        ...this.data.form,
        chatRoomId: Date.now()
      }
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sandtable/customize`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: payload,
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
