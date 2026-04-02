const app = getApp()

function storageKey(conversationId) {
  return `eqcoach_msgs_${conversationId}`
}

Page({
  data: {
    conversationId: '',
    inputText: '',
    sending: false,
    messages: [],
    scrollIntoView: ''
  },

  onLoad(options) {
    const conversationId = options.conversationId ? decodeURIComponent(options.conversationId) : ''
    const title = options.title ? decodeURIComponent(options.title) : '情商教练'
    if (!conversationId) {
      wx.showToast({ title: '缺少会话参数', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
      return
    }
    wx.setNavigationBarTitle({ title })
    const raw = wx.getStorageSync(storageKey(conversationId))
    let messages = []
    try {
      if (raw) {
        const parsed = typeof raw === 'string' ? JSON.parse(raw) : raw
        if (Array.isArray(parsed)) messages = parsed
      }
    } catch (e) {
      messages = []
    }
    this.setData({ conversationId, messages }, () => this.scrollToBottom())
  },

  onInput(e) {
    this.setData({ inputText: e.detail.value })
  },

  persistMessages() {
    const { conversationId, messages } = this.data
    try {
      wx.setStorageSync(storageKey(conversationId), JSON.stringify(messages))
    } catch (e) {
      /* ignore quota */
    }
  },

  scrollToBottom() {
    const n = this.data.messages.length
    this.setData({ scrollIntoView: n ? `msg-${n - 1}` : 'msg-bottom' })
    setTimeout(() => {
      this.setData({ scrollIntoView: 'msg-bottom' })
    }, 80)
  },

  async onSend() {
    if (this.data.sending) return
    const content = (this.data.inputText || '').trim()
    if (!content) {
      wx.showToast({ title: '请输入内容', icon: 'none' })
      return
    }
    const { conversationId } = this.data
    const userMsg = { role: 'user', content }
    this.setData({
      inputText: '',
      sending: true,
      messages: [...this.data.messages, userMsg]
    }, () => {
      this.persistMessages()
      this.scrollToBottom()
    })

    try {
      const answer = await this.requestEqCoach(content, conversationId)
      const text = answer != null ? String(answer) : ''
      const coachMsg = { role: 'coach', content: text || '（暂无回复）' }
      this.setData({
        messages: [...this.data.messages, coachMsg]
      }, () => {
        this.persistMessages()
        this.scrollToBottom()
      })
    } catch (error) {
      const msgs = [...this.data.messages]
      msgs.pop()
      this.setData({ messages: msgs }, () => this.persistMessages())
      wx.showToast({
        title: error.message || '发送失败',
        icon: 'none'
      })
    } finally {
      this.setData({ sending: false })
    }
  },

  requestEqCoach(content, conversationId) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/eqcoach`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: { content, conversationId },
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
          resolve(body.data)
        },
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  }
})
