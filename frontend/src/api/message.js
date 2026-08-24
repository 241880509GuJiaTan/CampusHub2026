import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 获取消息列表（支持分页、类型筛选）
export const getMessages = (userId, type = '', page = 0, size = 10) => {
  let url = `/messages?page=${page}&size=${size}`
  if (type) url += `&type=${type}`
  return request.get(url, {
    headers: { 'X-User-Id': userId }
  })
}

// 获取私聊对话（与某用户的聊天记录）
export const getConversation = (userId, otherUserId, page = 0, size = 20) => {
  return request.get('/messages/conversation', {
    params: { otherUserId, page, size },
    headers: { 'X-User-Id': userId }
  })
}

// 发送私聊消息
export const sendPrivateMessage = (fromUserId, toUserId, content) => {
  return request.post('/messages/private', null, {
    params: { toUserId, content },
    headers: { 'X-User-Id': fromUserId }
  })
}

// 标记消息为已读
export const markMessageAsRead = (messageId, userId) => {
  return request.put(`/messages/${messageId}/read`, null, {
    headers: { 'X-User-Id': userId }
  })
}

// 获取未读消息数量
export const getUnreadCount = (userId) => {
  return request.get('/messages/unread-count', {
    headers: { 'X-User-Id': userId }
  })
}