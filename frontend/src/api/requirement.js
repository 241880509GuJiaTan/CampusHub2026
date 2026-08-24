import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 发布需求（需要传入 userId）
export const publishRequirement = (data, userId) => {
  return request.post('/requirements', data, {
    headers: { 'X-User-Id': userId }
  })
}

// 获取需求列表（分页、可选分类）
export const getRequirements = (page = 0, size = 10, category = '') => {
  let url = `/requirements?page=${page}&size=${size}`
  if (category) url += `&category=${encodeURIComponent(category)}`
  return request.get(url)
}

// 获取单个需求详情
export const getRequirementDetail = (id) => request.get(`/requirements/${id}`)

// 接单
export const acceptRequirement = (id, userId) => {
  return request.post(`/requirements/${id}/accept`, null, {
    headers: { 'X-User-Id': userId }
  })
}

// 取消需求（发布者）
export const cancelRequirement = (id, userId) => {
  return request.delete(`/requirements/${id}`, {
    headers: { 'X-User-Id': userId }
  })
}