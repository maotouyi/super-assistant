import axios from 'axios'
import { ElLoading, ElMessage } from 'element-plus'

let loadingCount = 0
let loadingInstance = null

function showLoading() {
  if (loadingCount === 0) {
    loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.25)'
    })
  }
  loadingCount += 1
}

function hideLoading() {
  loadingCount = Math.max(0, loadingCount - 1)
  if (loadingCount === 0 && loadingInstance) {
    loadingInstance.close()
    loadingInstance = null
  }
}

const http = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 15000
})

http.interceptors.request.use(
  (config) => {
    showLoading()
    return config
  },
  (error) => {
    hideLoading()
    return Promise.reject(error)
  }
)

http.interceptors.response.use(
  (response) => {
    hideLoading()
    const res = response.data
    if (res && res.success) {
      return res.data
    }
    ElMessage.error(res?.message || '请求失败')
    return Promise.reject(new Error(res?.message || 'Request failed'))
  },
  (error) => {
    hideLoading()
    ElMessage.error(error?.response?.data?.message || error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default http
