import http from './http'

export const authApi = {
  sendCode: (email, scene = 'LOGIN') => http.post('/auth/send-code', { email, scene }),
  sendSmsCode: (phone, scene = 'LOGIN') => http.post('/auth/send-sms-code', { phone, scene }),
  loginByPhone: (data) => http.post('/auth/login/phone', data),
  loginByEmail: (data) => http.post('/auth/login/email', data),
  loginByPassword: (data) => http.post('/auth/login/password', data),
  // 管理后台入口：只需要管理口令，后端校验后签发 ADMIN 角色 token
  loginAsAdmin: (data) => http.post('/auth/login/admin', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me'),
  updateProfile: (data) => http.put('/auth/profile', data)
}

export const publicApi = {
  announcements: () => http.get('/public/announcements'),
  summary: () => http.get('/public/summary'),
  apply: (data) => http.post('/public/registrations', data),
  jobs: (params) => http.get('/public/jobs', { params }),
  jobOptions: (params) => http.get('/public/jobs/options', { params })
}

export const practiceApi = {
  questions: (params) => http.get('/practice/questions', { params }),
  answer: (data) => http.post('/practice/answer', data),
  wrongBook: (params) => http.get('/practice/wrong-book', { params }),
  stats: () => http.get('/practice/stats'),
  modules: () => http.get('/practice/modules')
}

export const pkApi = {
  create: (maxPlayers = 5) => http.post('/pk/create', { maxPlayers }),
  join: (code) => http.post('/pk/join', { code }),
  start: (code) => http.post(`/pk/${code}/start`),
  state: (code) => http.get(`/pk/${code}`),
  answer: (code, data) => http.post(`/pk/${code}/answer`, data)
}

export const registrationApi = {
  submit: (data) => http.post('/registrations', data),
  my: () => http.get('/registrations/my'),
  audit: (id) => http.get(`/registrations/${id}/audit`)
}

export const adminApi = {
  dashboard: () => http.get('/admin/stats/dashboard'),
  registrations: (params) => http.get('/admin/registrations', { params }),
  colleges: () => http.get('/admin/registrations/colleges'),
  review: (id, data) => http.post(`/admin/registrations/${id}/review`, data),
  exportExcel: (params) => http.get('/admin/registrations/export', { params, responseType: 'blob' }),
  users: (params) => http.get('/admin/users', { params }),
  questions: (params) => http.get('/admin/questions', { params }),
  createQuestion: (data) => http.post('/admin/questions', data),
  updateQuestion: (id, data) => http.put(`/admin/questions/${id}`, data),
  deleteQuestion: (id) => http.delete(`/admin/questions/${id}`),
  publishAnnouncement: (data) => http.post('/admin/announcements', data)
}
