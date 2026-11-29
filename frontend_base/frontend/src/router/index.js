import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  { path: '/user', name: 'user', component: () => import('../views/UserTicketsView.vue'), meta: { roles: ['USER'] } },
  { path: '/agent', name: 'agent', component: () => import('../views/AgentTicketsView.vue'), meta: { roles: ['CS'] } },
  { path: '/stat', name: 'stat', component: () => import('../views/StatUI.vue'), meta: { roles: ['ADMIN'] } },
  { path: '/knowledge', name: 'knowledge', component: () => import('../views/KnowledgeUI.vue'), meta: { roles: ['ADMIN'] } },
  { path: '/', redirect: '/login' },
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach((to) => {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.meta.public) return true
  if (!user) return { name: 'login' }
  if (to.meta.roles && !to.meta.roles.includes(user.role)) {
    return { name: user.role === 'USER' ? 'user' : user.role === 'CS' ? 'agent' : 'stat' }
  }
  return true
})

export default router
