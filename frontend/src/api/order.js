import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 接单（创建订单）
export const createOrder = (requirementId, userId) => {
  return request.post('/orders', null, {
    params: { requirementId },
    headers: { 'X-User-Id': userId }
  })
}

// 接单者确认完成
export const confirmByTaker = (orderId, userId) => {
  return request.post(`/orders/${orderId}/confirm-taker`, null, {
    headers: { 'X-User-Id': userId }
  })
}

// 发布者确认完成
export const confirmByPublisher = (orderId, userId) => {
  return request.post(`/orders/${orderId}/confirm-publisher`, null, {
    headers: { 'X-User-Id': userId }
  })
}

// 评价订单
export const rateOrder = (orderId, userId, rating, comment, role) => {
  return request.post(`/orders/${orderId}/rate`, null, {
    params: { rating, comment, role },
    headers: { 'X-User-Id': userId }
  })
}

// 获取我发布的订单
export const getMyPublishedOrders = (userId, page = 0, size = 10) => {
  return request.get('/orders/my-published', {
    params: { page, size },
    headers: { 'X-User-Id': userId }
  })
}

// 获取我接单的订单
export const getMyTakenOrders = (userId, page = 0, size = 10) => {
  return request.get('/orders/my-taken', {
    params: { page, size },
    headers: { 'X-User-Id': userId }
  })
}

export const cancelOrder = (orderId, userId) => {
  return request.post(`/orders/${orderId}/cancel`, null, {
    headers: { 'X-User-Id': userId }
  })
}