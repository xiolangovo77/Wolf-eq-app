const app = getApp()

Page({
  data: {
    sceneTitle: '',
    scenarioDescription: '',
    opponentIdentity: '',
    relationship: '',
    inputText: '',
    sending: false,
    reportLoading: false,
    isGameOver: false,
    npcEmotionScore: 0,
    chatRoomId: null,
    sandMeta: {},
    messages: []
  },

  onLoad() {
    const sandTable = app.globalData.currentSandTable || {}
    const initialMessages = []
    if (sandTable.opponentSay) {
      initialMessages.push({
        roundNum: 1,
        role: 'npc',
        content: sandTable.opponentSay
      })
    }
    this.setData({
      sceneTitle: sandTable.sceneTitle || '沙盘对话',
      scenarioDescription: sandTable.scenarioDescription || '',
      opponentIdentity: sandTable.opponentIdentity || '',
      relationship: sandTable.relationship || '',
      npcEmotionScore: sandTable.npcEmotionScore || 0,
      chatRoomId: sandTable.chatRoomId || Date.now(),
      sandMeta: sandTable,
      messages: initialMessages
    })
  },

  onInput(e) {
    this.setData({ inputText: e.detail.value })
  },

  async onSend() {
    if (this.data.sending || this.data.reportLoading || this.data.isGameOver) return
    const content = (this.data.inputText || '').trim()
    if (!content) return

    const roundNum = this.data.messages.length + 1
    const userMsg = { roundNum, role: 'user', content }
    this.setData({
      inputText: '',
      sending: true,
      messages: [...this.data.messages, userMsg]
    })

    try {
      await this.saveUserMessage(userMsg)
      const aiAnswer = await this.requestAiReply()
      const aiMessage = { ...((aiAnswer && aiAnswer.message) || {}) }
      const nextMessages = [...this.data.messages]
      const isGameOver = this.checkGameOver(aiMessage.content)
      if (aiMessage.content) {
        aiMessage.content = this.stripGameOverTag(aiMessage.content)
        nextMessages.push(aiMessage)
      }
      this.setData({
        messages: nextMessages,
        npcEmotionScore: aiAnswer.npcEmotionScore || this.data.npcEmotionScore,
        isGameOver
      })
      if (isGameOver) {
        wx.showToast({
          title: '对话结束，生成报告中',
          icon: 'none'
        })
        await this.onSettle()
      }
    } catch (error) {
      wx.showToast({
        title: error.message || '发送失败',
        icon: 'none'
      })
    } finally {
      this.setData({ sending: false })
    }
  },

  async onSettle() {
    if (this.data.reportLoading) return
    this.setData({ reportLoading: true })
    try {
      const report = await this.requestReport()
      app.globalData.latestReport = report
      wx.navigateTo({
        url: '/pages/report/detail?source=sandbox'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '生成报告失败',
        icon: 'none'
      })
    } finally {
      this.setData({ reportLoading: false })
    }
  },

  buildChatPayload() {
    const meta = this.data.sandMeta
    return {
      chatRoomId: this.data.chatRoomId,
      sceneTitle: meta.sceneTitle || '',
      scenarioDescription: meta.scenarioDescription || '',
      opponentIdentity: meta.opponentIdentity || '',
      relationship: meta.relationship || '',
      opponentSay: meta.opponentSay || '',
      npcEmotionScore: this.data.npcEmotionScore,
      messages: this.data.messages
    }
  },

  requestAiReply() {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sandtable/chat/ai`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: this.buildChatPayload(),
        success: (res) => this.resolveResult(res, resolve, reject),
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  },

  requestReport() {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sandtable/report`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: this.buildChatPayload(),
        success: (res) => this.resolveResult(res, resolve, reject),
        fail: () => reject(new Error('网络异常，请检查后端服务'))
      })
    })
  },

  saveUserMessage(message) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/ai/sandtable/chat/user`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: {
          chatRoomId: this.data.chatRoomId,
          roundNum: message.roundNum,
          content: message.content,
          npcEmotionScore: this.data.npcEmotionScore
        },
        success: () => resolve(),
        fail: () => reject(new Error('保存用户消息失败'))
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
  },

  checkGameOver(content) {
    if (!content) return false
    return String(content).includes('[GAME_OVER]')
  },

  stripGameOverTag(content) {
    if (!content) return ''
    return String(content).replace(/\s*\[GAME_OVER\]\s*/g, '').trim()
  }
})
