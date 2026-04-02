const app = getApp()

function formatRoomTime(iso) {
  if (!iso) return '暂无消息'
  let d
  if (Array.isArray(iso) && iso.length >= 6) {
    d = new Date(iso[0], iso[1] - 1, iso[2], iso[3] || 0, iso[4] || 0, iso[5] || 0)
  } else {
    d = new Date(iso)
  }
  if (Number.isNaN(d.getTime())) return ''
  const now = new Date()
  const pad = (n) => (n < 10 ? `0${n}` : `${n}`)
  if (now.toDateString() === d.toDateString()) {
    return `今天 ${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
  return `${d.getMonth() + 1}月${d.getDate()}日 ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

Page({
  data: {
    loading: true,
    creating: false,
    rooms: []
  },

  onShow() {
    wx.setNavigationBarTitle({ title: '情商大师' })
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.redirectTo({ url: '/pages/index/index' })
      return
    }
    this.loadRooms()
  },

  async loadRooms() {
    this.setData({ loading: true })
    try {
      const list = await this.requestRoomList()
      const rooms = (Array.isArray(list) ? list : []).map((r) => ({
        ...r,
        displayTitle: (r.title && String(r.title).trim()) || '未命名会话',
        timeText: formatRoomTime(r.lastMessageTime || r.createTime)
      }))
      this.setData({ rooms })
    } catch (e) {
      wx.showToast({ title: e.message || '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  requestRoomList() {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/chat/room/list`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: { chatType: 1 },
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
        fail: () => reject(new Error('网络异常'))
      })
    })
  },

  async onCreateRoom() {
    if (this.data.creating) return
    this.setData({ creating: true })
    try {
      const room = await this.requestCreateRoom()
      const cid = room && room.conversationId
      if (!cid) {
        throw new Error('创建失败：无会话 ID')
      }
      wx.navigateTo({
        url: `/pages/eqcoach/chat?conversationId=${encodeURIComponent(cid)}&title=${encodeURIComponent(
          room.title || '情商教练'
        )}`
      })
    } catch (e) {
      wx.showToast({ title: e.message || '创建失败', icon: 'none' })
    } finally {
      this.setData({ creating: false })
    }
  },

  requestCreateRoom() {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/chat/room/create`,
        method: 'POST',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: { chatType: 1 },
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
        fail: () => reject(new Error('网络异常'))
      })
    })
  },

  onOpenRoom(e) {
    const { conversationId, displayTitle } = e.currentTarget.dataset
    if (!conversationId) return
    const navTitle = displayTitle || '情商教练'
    wx.navigateTo({
      url: `/pages/eqcoach/chat?conversationId=${encodeURIComponent(conversationId)}&title=${encodeURIComponent(
        navTitle
      )}`
    })
  },

  onRenameRoom(e) {
    const id = e.currentTarget.dataset.id
    const raw = e.currentTarget.dataset.currentTitle || ''
    const initial = raw === '未命名会话' ? '' : raw
    wx.showModal({
      title: '修改会话名称',
      editable: true,
      placeholderText: '例如：和领导沟通涨薪',
      content: initial,
      confirmText: '保存',
      confirmColor: '#e63946',
      success: async (res) => {
        if (!res.confirm) return
        const name = typeof res.content === 'string' ? res.content.trim() : ''
        try {
          await this.requestUpdateTitle(id, name)
          wx.showToast({ title: '已保存', icon: 'success' })
          this.loadRooms()
        } catch (err) {
          wx.showToast({ title: err.message || '保存失败', icon: 'none' })
        }
      }
    })
  },

  requestUpdateTitle(id, title) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/chat/room/update`,
        method: 'PUT',
        header: {
          'content-type': 'application/json',
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
        },
        data: { id, title: title || '' },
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
          resolve()
        },
        fail: () => reject(new Error('网络异常'))
      })
    })
  },

  onDeleteRoom(e) {
    const id = e.currentTarget.dataset.id
    const conversationId = e.currentTarget.dataset.conversationId
    if (!id) return
    wx.showModal({
      title: '删除会话',
      content: '将删除本会话及聊天记录，确定吗？',
      confirmColor: '#e63946',
      success: async (res) => {
        if (!res.confirm) return
        try {
          await this.requestDeleteRoom(id)
          if (conversationId) {
            try {
              wx.removeStorageSync(`eqcoach_msgs_${conversationId}`)
            } catch (err) {
              /* ignore */
            }
          }
          wx.showToast({ title: '已删除', icon: 'success' })
          this.loadRooms()
        } catch (err) {
          wx.showToast({ title: err.message || '删除失败', icon: 'none' })
        }
      }
    })
  },

  requestDeleteRoom(id) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${app.globalData.baseUrl}/user/chat/room/${id}`,
        method: 'DELETE',
        header: {
          authentication: wx.getStorageSync('token') || '',
          token: wx.getStorageSync('token') || ''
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
          resolve()
        },
        fail: () => reject(new Error('网络异常'))
      })
    })
  }
})
