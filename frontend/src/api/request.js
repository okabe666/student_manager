import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 10000,
})

request.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response
    }
    return response.data
  },
  (error) => {
    const status = error.response?.status
    const url = error.config?.url || ''
    const message = error.response?.data?.message || '请求失败，请稍后再试'

    if (url.includes('/auth/me')) {
      return Promise.reject(error)
    }

    if (url.includes('/auth/login')) {
      ElMessage.error(message)
      return Promise.reject(error)
    }

    if (status === 401) {
      router.push('/login')
    } else if (status === 403) {
      router.push('/403')
    }

    ElMessage.error(message)
    return Promise.reject(error)
  },
)

export default request
