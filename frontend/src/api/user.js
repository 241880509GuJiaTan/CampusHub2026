import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 注册
export const register = (data) => request.post('/users/register', data)
// 登录
export const login = (data) => request.post('/users/login', data)
// 获取用户信息
export const getUser = (id) => request.get(`/users/${id}`)
// 更新用户信息
export const updateUser = (id, data) => request.put(`/users/${id}`, data)