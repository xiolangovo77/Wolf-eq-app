const app = getApp()

const STORAGE_KEY = 'datemanus_msgs'

function normalizeSsePayload(raw) {
  if (raw == null) return ''
  const t = String(raw).trim()
  if (!t) return ''
  if ((t.startsWith('"') && t.endsWith('"')) || (t.startsWith('{') && t.endsWith('}'))) {
    try {
      return JSON.parse(t)
    } catch (e) {
      return raw
    }
  }
  return raw
}

function extractSseData(part) {
  if (!part || !String(part).trim()) return ''
  const lines = String(part).replace(/\r\n/g, '\n').split('\n')
  const datas = []
  for (const line of lines) {
    if (line.startsWith(':')) continue
    if (line.startsWith('data:')) {
      const v = line.slice(5)
      datas.push(v.startsWith(' ') ? v.slice(1) : v)
    }
  }
  return datas.join('\n')
}

/** 按完整 SSE 事件块（\n\n）切分，返回未拼完的后缀 */
function pumpSseBuffer(buffer, onPayload) {
  const normalized = String(buffer).replace(/\r\n/g, '\n')
  const parts = normalized.split('\n\n')
  const remainder = parts.pop() || ''
  for (const part of parts) {
    const payload = extractSseData(part)
    if (payload) onPayload(normalizeSsePayload(payload))
  }
  return remainder
}

Page({
  data: {
    inputText: '',
    sending: false,
    messages: [],
    scrollTop: 0
  },

  onLoad() {
    wx.setNavigationBarTitle({ title: '约会特工' })
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.redirectTo({ url: '/pages/index/index' })
      return
    }
    const messages = this.readLocalMessages()
    this.setData({ messages })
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
    try {
      wx.setStorageSync(STORAGE_KEY, JSON.stringify(this.data.messages))
    } catch (e) {
      /* ignore quota */
    }
  },

  readLocalMessages() {
    const raw = wx.getStorageSync(STORAGE_KEY)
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
          if (!inner.height && this.data.messages.length > 0) {
            set(999999)
            return
          }
          const raw = Math.max(0, inner.height - sv.height)
          if (raw <= 0) return
          const maxScroll = Math.ceil(raw) + 4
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
    const userMsg = { role: 'user', content }
    const prevLen = this.data.messages.length
    const coachIdx = prevLen + 1
    const nextMessages = [...this.data.messages, userMsg, { role: 'coach', content: '' }]
    this.setData({
      inputText: '',
      sending: true,
      messages: nextMessages
    }, () => {
      this.persistMessages()
      this.scrollToBottom()
    })

    try {
      await this.requestDateManusStream(content, coachIdx)
      const msgs = this.data.messages.slice()
      const coach = msgs[coachIdx]
      if (coach && coach.role === 'coach' && !(coach.content || '').trim()) {
        msgs[coachIdx] = { role: 'coach', content: '（暂无回复）' }
        this.setData({ messages: msgs }, () => {
          this.persistMessages()
          this.scrollToBottom()
        })
      }
    } catch (error) {
      const msgs = this.data.messages.slice(0, -2)
      this.setData({ messages: msgs }, () => this.persistMessages())
      wx.showToast({
        title: error.message || '发送失败',
        icon: 'none'
      })
    } finally {
      this.setData({ sending: false })
    }
  },

  /**
   * POST /user/ai/datemanus/stream ，SSE 分块推送；需基础库 ≥ 2.20.2（enableChunked）
   */
  requestDateManusStream(userMessage, coachIdx) {
    const page = this
    return new Promise((resolve, reject) => {
      let settled = false
      let sseRemainder = ''
      const byteDecoder = new TextDecoder('utf-8')
      let coachAcc = ''

      const finish = (fn) => {
        if (settled) return
        settled = true
        fn()
      }

      const applyCoachDelta = (delta) => {
        if (!delta) return
        coachAcc = coachAcc ? `${coachAcc}\n\n${delta}` : String(delta)
        const msgs = page.data.messages.slice()
        if (msgs[coachIdx] && msgs[coachIdx].role === 'coach') {
          msgs[coachIdx] = { role: 'coach', content: coachAcc }
          page.setData({ messages: msgs }, () => {
            page.persistMessages()
            page.scrollToBottom()
          })
        }
      }

      const onPayload = (text) => applyCoachDelta(text)

      const requestTask = wx.request({
        url: `${app.globalData.baseUrl}/user/ai/datemanus/stream`,
        method: 'POST',
        enableChunked: true,
        timeout: 600000,
        header: {
          'content-type': 'application/json',
          Accept: 'text/event-stream',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: JSON.stringify(userMessage),
        success(res) {
          if (res.statusCode !== 200) {
            finish(() => reject(new Error(`请求失败: ${res.statusCode}`)))
            return
          }
          finish(() => {
            try {
              const tail = byteDecoder.decode()
              if (tail) sseRemainder += tail
              sseRemainder = pumpSseBuffer(sseRemainder, onPayload)
              if (sseRemainder.trim()) {
                const last = extractSseData(sseRemainder)
                if (last) onPayload(normalizeSsePayload(last))
              }
              resolve()
            } catch (e) {
              reject(e instanceof Error ? e : new Error(String(e)))
            }
          })
        },
        fail(err) {
          finish(() => {
            const msg = (err && err.errMsg) || ''
            if (/timeout|超时/i.test(msg)) {
              reject(new Error('请求超时，请稍后再试'))
              return
            }
            reject(new Error('网络异常，请检查后端服务'))
          })
        }
      })

      requestTask.onChunkReceived((res) => {
        if (settled) return
        try {
          const chunk = byteDecoder.decode(new Uint8Array(res.data), { stream: true })
          sseRemainder += chunk
          sseRemainder = pumpSseBuffer(sseRemainder, onPayload)
        } catch (e) {
          finish(() => reject(e instanceof Error ? e : new Error(String(e))))
        }
      })
    })
  }
})
