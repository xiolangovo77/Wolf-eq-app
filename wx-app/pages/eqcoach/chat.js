const app = getApp()

function storageKey(conversationId) {
  return `eqcoach_msgs_${conversationId}`
}

Page({
  data: {
    conversationId: '',
    inputText: '',
    sending: false,
    syncingHistory: false,
    messages: [],
    scrollTop: 0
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
    const messages = this.readLocalMessages(conversationId)
    this.setData({
      conversationId,
      messages,
      syncingHistory: !messages.length
    })
    this.loadRemoteHistory(conversationId)
  },

  onReady() {
    if (this.data.messages.length) {
      this.scrollToBottom()
    }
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

  readLocalMessages(conversationId) {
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
    return messages
  },

  mapServerMessages(rows) {
    if (!Array.isArray(rows)) return []
    return rows
      .map((item) => {
        const role = Number(item && item.role) === 1 ? 'user' : 'coach'
        const content = item && item.content != null ? String(item.content) : ''
        return { role, content }
      })
      .filter((x) => x.content.trim())
  },

  async loadRemoteHistory(conversationId) {
    try {
      const rows = await this.requestHistoryMessages(conversationId)
      const messages = this.mapServerMessages(rows)
      if (!messages.length) return
      this.setData({ messages }, () => {
        this.persistMessages()
        this.scrollToBottom()
      })
    } catch (e) {
      // 网络失败时保留本地缓存，不打断用户继续聊天
    } finally {
      if (this.data.syncingHistory) {
        this.setData({ syncingHistory: false })
      }
    }
  },

  scrollToBottom() {
    if (!this.data.messages.length) return
    const apply = () => {
      wx.createSelectorQuery()
        .in(this)
        .select('#chat-scroll')
        .boundingClientRect()
        .select('#chat-inner')
        .boundingClientRect()
        .exec((res) => {
          const sv = res && res[0]
          const inner = res && res[1]
          if (!sv || !inner) return
          const cur = this.data.scrollTop
          const set = (top) => this.setData({ scrollTop: top })
          // 布局未完成时 inner 高度可能为 0，用大值兜底仍能滚到底部
          if (!inner.height && this.data.messages.length > 0) {
            set(999999)
            return
          }
          // 向上取整并略加大滚动距离，避免最后几行亚像素裁切或被容器底边挡住
          const raw = Math.max(0, inner.height - sv.height)
          if (raw <= 0) return
          const maxScroll = Math.ceil(raw) + 4
          // 与当前值相同或接近时，部分基础库不会触发滚动，先微扰再设目标值
          if (Math.abs(cur - maxScroll) < 0.5) {
            set(maxScroll > 1 ? maxScroll - 1 : 0)
            wx.nextTick(() => set(maxScroll))
          } else {
            set(maxScroll)
          }
        })
    }
    wx.nextTick(apply)
    setTimeout(apply, 50)
    setTimeout(apply, 200)
    setTimeout(apply, 450)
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
  },

  requestHistoryMessages(conversationId) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/chat/message/list`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: { chatType: 1, conversationId },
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
          resolve(Array.isArray(body.data) ? body.data : [])
        },
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  }
})
