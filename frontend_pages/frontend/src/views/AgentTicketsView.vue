<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { acceptTicket, getTicket, listTickets, ticketRecommends } from '../api'
import { formatTime } from '../utils/time'
import TicketTodoUI from '../components/TicketTodoUI.vue'
import TicketHandleUI from '../components/TicketHandleUI.vue'

// 客服工作台：组合 TicketTodoUI / TicketHandleUI（内含 MessagePanelUI）
const todo = ref([])
const mine = ref([])
const current = ref(null)
const recommends = ref([])
const me = computed(() => JSON.parse(localStorage.getItem('user') || 'null'))

async function load() {
  todo.value = await listTickets('todo')
  mine.value = await listTickets('mine')
}

// E7 推荐与工单绑定，统一按工单拉取，接单前后走同一条路径
async function loadRecommends(ticketId) {
  recommends.value = await ticketRecommends(ticketId)
}

// E6 接单：受影响行数为 0 时后端返回提示，前端直接展示错误消息
// 接单成功后必然加载 E7 推荐；推荐请求失败只降级为空列表，不阻断接单结果
async function accept(row) {
  const result = await acceptTicket(row.ticketId)
  current.value = result.ticket
  try {
    await loadRecommends(row.ticketId)
  } catch {
    recommends.value = []
  }
  ElMessage.success('接单成功')
  await load()
}

async function open(row) {
  current.value = await getTicket(row.ticketId)
  await loadRecommends(row.ticketId)
}

async function onClosed(closed) {
  current.value = closed
  ElMessage.success('工单已关闭')
  await load()
}

onMounted(load)
</script>

<template>
  <TicketTodoUI :tickets="todo" @accept="accept" />

  <el-card shadow="never" style="margin-top: 16px">
    <template #header><strong>我的处理中（{{ mine.length }}）</strong></template>
    <el-table :data="mine" size="small" highlight-current-row @row-click="open">
      <el-table-column prop="ticketNo" label="工单号" width="150" />
      <el-table-column prop="title" label="标题" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="status" label="状态" width="90" />
      <el-table-column prop="lastReplyTime" label="最近回复" width="160">
        <template #default="{ row }">{{ formatTime(row.lastReplyTime) }}</template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!mine.length" description="还没有处理中的工单" />
  </el-card>

  <TicketHandleUI v-if="current" :ticket="current" :recommends="recommends"
    :current-user-id="me?.id" style="margin-top: 16px" @closed="onClosed" />
</template>
