import request from '@/utils/request'

// ===== 认证 =====
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (user, password) => request.post('/auth/register', user, { params: { password } }),
  changePassword: (oldPassword, newPassword) =>
      request.post('/auth/change-password', null, { params: { oldPassword, newPassword } })
}

// ===== 用户管理 =====
export const userApi = {
  list: () => request.get('/admin/users'),
  getById: (id) => request.get(`/admin/users/${id}`),
  update: (id, data) => request.put(`/admin/users/${id}`, data),
  toggleStatus: (id, status) => request.put(`/admin/users/${id}/status`, null, { params: { status } }),
  delete: (id) => request.delete(`/admin/users/${id}`),
  uploadAvatar: (id, formData) => request.post(`/admin/users/${id}/avatar`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ===== 场景管理 =====
export const sceneApi = {
  list: () => request.get('/scenes'),
  listAll: () => request.get('/scenes/all'),
  getById: (id) => request.get(`/scenes/${id}`),
  create: (data) => request.post('/scenes', data),
  update: (id, data) => request.put(`/scenes/${id}`, data),
  delete: (id) => request.delete(`/scenes/${id}`)
}

// ===== 光学数据 =====
export const opticalApi = {
  list: (params) => request.get('/optical', { params }),
  getById: (id) => request.get(`/optical/${id}`),
  upload: (formData, onProgress) => request.post('/optical/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress
  }),
  update: (id, data) => {
    const isFormData = data instanceof FormData
    return request.post(`/optical/${id}/update`, data, {
      headers: isFormData ? { 'Content-Type': 'multipart/form-data' } : {}
    })
  },
  delete: (id) => request.delete(`/optical/${id}`),
  // ★ 修复：responseType 必须是 'blob'，这样拦截器才能正确跳过业务码判断
  download: (ids) => request({
    url: '/optical/download',
    method: 'post',
    data: ids,
    responseType: 'blob'
  }),
  statistics: () => request.get('/optical/statistics')
}

// ===== 声学数据 =====
export const acousticApi = {
  list: (params) => request.get('/acoustic', { params }),
  getById: (id) => request.get(`/acoustic/${id}`),
  upload: (formData, onProgress) => request.post('/acoustic/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress
  }),
  update: (id, data) => {
    const isFormData = data instanceof FormData
    return request.post(`/acoustic/${id}/update`, data, {
      headers: isFormData ? { 'Content-Type': 'multipart/form-data' } : {}
    })
  },
  delete: (id) => request.delete(`/acoustic/${id}`),
  // ★ 修复：同上
  download: (ids) => request({
    url: '/acoustic/download',
    method: 'post',
    data: ids,
    responseType: 'blob'
  }),
  statistics: () => request.get('/acoustic/statistics')
}

// ===== 分析结果 =====
export const analysisApi = {
  list: (params) => request.get('/analysis', { params }),
  getByData: (dataId, dataType) => request.get('/analysis/by-data', { params: { dataId, dataType } }),
  getByScene: (sceneId) => request.get(`/analysis/by-scene/${sceneId}`),
  getById: (id) => request.get(`/analysis/${id}`),
  create: (data) => request.post('/analysis', data),
  update: (id, data) => request.put(`/analysis/${id}`, data),
  delete: (id) => request.delete(`/analysis/${id}`),
  statistics: () => request.get('/analysis/statistics'),
  dashboard: () => request.get('/analysis/dashboard')
}