import http from './http'

// E1 注册登录
export const login = (data) => http.post('/auth/login', data)
export const register = (data) => http.post('/auth/register', data)

// E2/E3 提交工单（后端同步返回分类结果）、E4 列表与详情、E5 检索
export const submitTicket = (data) => http.post('/tickets', data)
export const listTickets = (scope) => http.get('/tickets', { params: { scope } })
export const getTicket = (id) => http.get(`/tickets/${id}`)
export const searchTickets = (keyword) => http.get('/tickets/search', { params: { keyword } })

// E6 接单（返回接单后的工单）、E9 关闭
export const acceptTicket = (id) => http.post(`/tickets/${id}/accept`)
export const closeTicket = (id) => http.post(`/tickets/${id}/close`)

// E7 方案推荐：按工单取，返回带答案的知识条目，进入工单即可查看
export const ticketRecommends = (id) => http.get(`/tickets/${id}/recommends`)

// E8 会话：加载与发送
export const listMessages = (ticketId) => http.get(`/tickets/${ticketId}/messages`)
export const sendMessage = (ticketId, content) => http.post(`/tickets/${ticketId}/messages`, { content })

// E11 知识库维护、E7 采纳
export const listKnowledge = () => http.get('/knowledge')
export const createKnowledge = (data) => http.post('/knowledge', data)
export const updateKnowledge = (id, data) => http.put(`/knowledge/${id}`, data)
export const deleteKnowledge = (id) => http.delete(`/knowledge/${id}`)
export const adoptKnowledge = (id) => http.post(`/knowledge/${id}/adopt`)

// E10 统计
export const getStat = () => http.get('/stat')
