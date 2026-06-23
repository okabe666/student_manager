import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  me: () => request.get('/auth/me'),
}

export const dashboardApi = {
  stats: () => request.get('/dashboard/stats'),
}

export const userApi = {
  list: () => request.get('/users'),
  create: (data) => request.post('/users', data),
  update: (id, data) => request.put(`/users/${id}`, data),
  remove: (id) => request.delete(`/users/${id}`),
}

export const classApi = {
  list: () => request.get('/classes'),
  create: (data) => request.post('/classes', data),
  update: (id, data) => request.put(`/classes/${id}`, data),
  remove: (id) => request.delete(`/classes/${id}`),
}

export const studentApi = {
  list: (params) => request.get('/students', { params }),
  create: (data) => request.post('/students', data),
  update: (id, data) => request.put(`/students/${id}`, data),
  remove: (id) => request.delete(`/students/${id}`),
}

export const courseApi = {
  list: (params) => request.get('/courses', { params }),
  create: (data) => request.post('/courses', data),
  update: (id, data) => request.put(`/courses/${id}`, data),
  remove: (id) => request.delete(`/courses/${id}`),
}

export const scoreApi = {
  list: (params) => request.get('/scores', { params }),
  create: (data) => request.post('/scores', data),
  update: (id, data) => request.put(`/scores/${id}`, data),
  remove: (id) => request.delete(`/scores/${id}`),
}

export const logApi = {
  list: () => request.get('/logs'),
}

export const exportApi = {
  download: (url) => request.get(url, { responseType: 'blob' }),
}
