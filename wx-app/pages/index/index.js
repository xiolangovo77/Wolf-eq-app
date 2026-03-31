// index.js
const app = getApp()

Page({
  data: {
    loading: false
  },

  onShow() {
    const token = wx.getStorageSync('token')
    if (token) {
      wx.switchTab({
        url: '/pages/home/home'
      })
    }
  },

  async onTapAuthLogin() {
    if (this.data.loading) return
    this.setData({ loading: true })

    try {
      const { code } = await this.wxLogin()
      const loginRes = await this.requestLogin(code)
      const profile = await this.getUserProfileSafe()

      const { token = '' } = (loginRes && loginRes.data) || {}

      if (token) {
        wx.setStorageSync('token', token)
      }
      wx.setStorageSync('profile', (profile && profile.userInfo) || {})

      wx.switchTab({
        url: '/pages/home/home'
      })
    } catch (error) {
      const msg = (error && error.message) || '授权或登录失败'
      wx.showToast({
        title: msg,
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  getUserProfile() {
    return new Promise((resolve, reject) => {
      wx.getUserProfile({
        desc: '用于完善会员资料',
        success: resolve,
        fail: reject
      })
    })
  },

  async getUserProfileSafe() {
    // 资料授权在不同基础库/隐私配置下可能被拦截，登录不应依赖它。
    try {
      return await this.getUserProfile()
    } catch (e) {
      return { userInfo: {} }
    }
  },

  wxLogin() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: (res) => {
          if (!res.code) {
            reject(new Error('未获取到登录 code'))
            return
          }
          resolve(res)
        },
        fail: reject
      })
    })
  },

  requestLogin(code) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/user/login`,
        method: 'POST',
        header: {
          'content-type': 'application/json'
        },
        data: { code },
        success: (res) => {
          if (res.statusCode !== 200) {
            reject(new Error(`请求失败: ${res.statusCode}`))
            return
          }
          if (!res.data || res.data.code !== 1) {
            reject(new Error((res.data && res.data.msg) || '后端登录失败'))
            return
          }
          resolve(res.data)
        },
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  }
})
