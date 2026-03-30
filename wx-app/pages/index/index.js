// index.js
const BASE_URL = 'http://127.0.0.1:8080'

Page({
  data: {
    nickName: '',
    avatarUrl: '',
    openid: '',
    token: '',
    loading: false
  },

  async onTapAuthLogin() {
    if (this.data.loading) return
    this.setData({ loading: true })

    try {
      const profile = await this.getUserProfile()
      const { code } = await this.wxLogin()
      const loginRes = await this.requestLogin(code)

      const { openid = '', token = '' } = (loginRes && loginRes.data) || {}

      this.setData({
        nickName: profile.userInfo.nickName || '',
        avatarUrl: profile.userInfo.avatarUrl || '',
        openid,
        token
      })

      if (token) {
        wx.setStorageSync('token', token)
      }

      wx.showToast({
        title: '登录成功',
        icon: 'success'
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
        url: `${BASE_URL}/user/user/login`,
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
