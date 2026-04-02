const app = getApp()

/** 与后端 AiService.CANNOT_RETRIEVAL 一致：未检索到文案时的占位，不应按「生成结果」展示 */
const MOMENTS_EMPTY_RETRIEVAL =
  '灵感由于太害羞，躲起来不见人了。换个词试试？'

function isEmptyRetrievalResponse(list) {
  return (
    Array.isArray(list) &&
    list.length === 1 &&
    String(list[0]).trim() === MOMENTS_EMPTY_RETRIEVAL
  )
}

Page({
  data: {
    loading: false,
    userMessage: '',
    suggestions: [],
    emptyRetrievalTip: ''
  },

  onShow() {
    wx.setNavigationBarTitle({
      title: '朋友圈嘴替'
    })
  },

  onInput(e) {
    const { key } = e.currentTarget.dataset
    const value = e.detail.value
    this.setData({
      [key]: value
    })
  },

  async onSubmit() {
    if (this.data.loading) return
    const msg = (this.data.userMessage || '').trim()
    if (!msg) {
      wx.showToast({ title: '请先描述心情或场景', icon: 'none' })
      return
    }

    this.setData({ loading: true, emptyRetrievalTip: '' })
    try {
      const list = await this.requestMoments(msg)
      const arr = Array.isArray(list) ? list : []
      if (isEmptyRetrievalResponse(arr)) {
        this.setData({
          suggestions: [],
          emptyRetrievalTip: MOMENTS_EMPTY_RETRIEVAL
        })
        return
      }
      this.setData({ suggestions: arr, emptyRetrievalTip: '' })
      if (!arr.length) {
        wx.showToast({ title: '暂无生成结果', icon: 'none' })
      }
    } catch (error) {
      wx.showToast({
        title: error.message || '请求失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  onCopy(e) {
    const idx = e.currentTarget.dataset.index
    const text = this.data.suggestions[idx]
    if (!text) return
    wx.setClipboardData({
      data: String(text),
      success: () => {
        wx.showToast({ title: '已复制', icon: 'success' })
      }
    })
  },

  requestMoments(userMessage) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/momentsproxy`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: {
          userMessage
        },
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
          resolve(body.data || [])
        },
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  }
})
