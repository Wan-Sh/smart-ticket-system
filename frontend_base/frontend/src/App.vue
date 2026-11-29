<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
// 依赖当前路由，登录跳转后自动重新读取本地登录态
const user = computed(() => {
  router.currentRoute.value.name
  return JSON.parse(localStorage.getItem('user') || 'null')
})

const menus = computed(() => {
  if (!user.value) return []
  if (user.value.role === 'USER') return [{ name: 'user', label: '我的工单' }]
  if (user.value.role === 'CS') return [{ name: 'agent', label: '待办工单' }]
  return [{ name: 'stat', label: '工单统计' }, { name: 'knowledge', label: '知识库维护' }]
})

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push({ name: 'login' })
}
</script>

<template>
  <el-container class="app-shell">
    <el-header class="app-header">
      <strong>智能客服工单管理与溯源系统</strong>
      <div v-if="user" class="app-nav">
        <el-button v-for="menu in menus" :key="menu.name" link class="nav-link" @click="router.push({ name: menu.name })">
          {{ menu.label }}
        </el-button>
        <span class="app-user">{{ user.username }}（{{ user.role }}）</span>
        <el-button link type="danger" @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.app-shell { min-height: 100vh; }
.app-header { display: flex; align-items: center; justify-content: space-between; background: #2b5d66; color: #fff; }
.app-nav { display: flex; align-items: center; gap: 12px; }
/* 深色头部上的菜单文字：浅色以保证对比度，悬停变纯白 */
.app-nav :deep(.nav-link) { color: #dbebed !important; }
.app-nav :deep(.nav-link:hover) { color: #ffffff !important; }
.app-user { font-size: 13px; opacity: 0.9; }
</style>
