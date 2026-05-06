import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// HTTP状态码默认消息映射
const HTTP_STATUS_MESSAGES = {
  400: '请求参数错误',
  401: '登录已过期，请重新登录',
  403: '没有权限访问此资源',
  404: '请求的资源不存在',
  500: '服务器错误，请稍后重试',
  502: '网关错误，请稍后重试',
  503: '服务暂时不可用，请稍后重试'
}

// ============================================
// 错误消息去重机制（2秒内相同消息只显示一次）
// ============================================
const recentMessages = new Set()
const MESSAGE_DEDUP_DURATION = 2000 // 2秒

/**
 * 显示错误消息（带去重 + grouping）
 * @param {string} message 错误消息
 */
const showErrorMessage = (message) => {
  // 检查是否2秒内已显示过
  if (recentMessages.has(message)) {
    return
  }
  
  // 记录消息并设置过期清除
  recentMessages.add(message)
  setTimeout(() => {
    recentMessages.delete(message)
  }, MESSAGE_DEDUP_DURATION)
  
  // 使用 grouping: true 自动合并相同消息
  ElMessage.error({ message, grouping: true })
}

/**
 * 获取错误消息（单一错误原则）
 * 优先级：后端业务消息 > HTTP状态码消息 > 网络错误消息
 */
const getErrorMessage = (error) => {
  // 1. 优先使用后端返回的业务消息
  if (error.response?.data?.message) {
    return error.response.data.message
  }
  
  // 2. 根据HTTP状态码返回默认消息
  if (error.response?.status) {
    return HTTP_STATUS_MESSAGES[error.response.status] || `请求失败 (${error.response.status})`
  }
  
  // 3. 网络错误（真正断网或超时）
  if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
    return '请求超时，请检查网络连接'
  }
  
  if (!error.response) {
    return '网络错误，请检查网络连接'
  }
  
  return '请求失败，请稍后重试'
}

// ============================================
// 响应拦截器（统一错误处理）
// ============================================
api.interceptors.response.use(
  response => {
    const { code, message, data } = response.data
    if (code === 200) {
      return data
    } else {
      // 业务错误（HTTP 200 但 code !== 200）
      const errorMsg = message || '请求失败'
      showErrorMessage(errorMsg)
      // 标记为业务错误，防止错误拦截器重复显示
      const err = new Error(errorMsg)
      err._isBusinessError = true
      return Promise.reject(err)
    }
  },
  error => {
    // 如果是业务错误（已在成功拦截器中处理），直接跳过
    if (error._isBusinessError) {
      return Promise.reject(error)
    }
    
    console.error('API Error:', error)
    // 获取单一错误消息并显示
    const errorMsg = getErrorMessage(error)
    showErrorMessage(errorMsg)
    // 标记错误已处理
    error._isBusinessError = true
    return Promise.reject(error)
  }
)

// 楼栋API
export const buildingApi = {
  // 获取所有楼栋
  getList: () => api.get('/buildings'),
  // 获取楼栋详情
  getById: (id) => api.get(`/buildings/${id}`)
}

// 楼层API
export const floorApi = {
  // 获取所有楼层
  getList: (buildingId) => api.get('/floors', { params: { buildingId } }),
  // 获取楼层详情
  getById: (id) => api.get(`/floors/${id}`)
}

// 房间API
export const roomApi = {
  // 获取所有房间
  getList: (floorId) => api.get('/rooms', { params: { floorId } }),
  // 获取房间详情
  getById: (id) => api.get(`/rooms/${id}`)
}

// 人员API
export const personApi = {
  // 获取所有人员
  getList: (roomId) => api.get('/persons', { params: { roomId } }),
  // 获取人员详情
  getById: (id) => api.get(`/persons/${id}`)
}

export default api
