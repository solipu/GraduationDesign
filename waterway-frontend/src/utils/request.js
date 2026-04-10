import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'

const service = axios.create({
    baseURL: '/api',
    timeout: 30000
})

let isRedirecting = false

// 请求拦截 - 附加 JWT Token
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) config.headers['Authorization'] = 'Bearer ' + token
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截 - 统一错误处理
service.interceptors.response.use(
    response => {
        // ★ 关键修复：如果是 blob 类型（下载文件），直接返回整个 response，不走业务码判断
        if (response.config.responseType === 'blob') {
            return response
        }

        const res = response.data
        if (res.code === 200) return res
        Message.error(res.message || '请求失败')
        return Promise.reject(new Error(res.message))
    },
    error => {
        if (error.response?.status === 401) {
            if (!isRedirecting) {
                isRedirecting = true
                localStorage.removeItem('token')
                localStorage.removeItem('userInfo')
                router.push('/login').finally(() => { isRedirecting = false })
                Message.error('登录已过期，请重新登录')
            }
        } else if (error.response?.status === 403) {
            Message.error('权限不足')
        } else {
            Message.error(error.message || '网络错误')
        }
        return Promise.reject(error)
    }
)

export default service