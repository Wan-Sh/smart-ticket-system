<script setup>
import { ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adoptKnowledge, closeTicket } from '../api'
import { formatTime } from '../utils/time'
import MessagePanelUI from './MessagePanelUI.vue'

// 边界类 TicketHandleUI：E7 推荐方案展示与采纳 + E8 会话 + E9 关闭工单
const props = defineProps({
  ticket: { type: Object, required: true },
  recommends: { type: Array, default: () => [] },
  currentUserId: { type: Number, default: null },
})
const emit = defineEmits(['closed'])

// 已采纳过的条目按账号记在本地，刷新或切换工单后仍保持“已采纳”
function adoptKey() {
  return `adopted-kb:${props.currentUserId ?? 'anon'}`
}
function storedAdopted() {
  try {
    return JSON.parse(localStorage.getItem(adoptKey()) || '[]')
  } catch {
    return []
  }
}
const adopted = ref(storedAdopted())
watch(() => props.currentUserId, () => { adopted.value = storedAdopted() })

// E7 第 6～7 步：客服采纳某条方案，累加该条目使用次数并写 KB_EDIT 日志
async function adopt(row) {
  await adoptKnowledge(row.kbId)
  const next = [...new Set([...adopted.value, row.kbId])]
  adopted.value = next
  localStorage.setItem(adoptKey(), JSON.stringify(next))
  ElMessage.success('已采纳该方案')
}

// E9：关闭前二次确认，取消则留在处理中
async function close() {
  try {
    await ElMessageBox.confirm('关闭后会话转为只读、不能再发送消息，确认关闭该工单？', '关闭工单', {
      type: 'warning',
      confirmButtonText: '确认关闭',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  const closed = await closeTicket(props.ticket.ticketId)
  emit('closed', closed)
}
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <strong>{{ ticket.ticketNo }} · {{ ticket.title }}</strong>
      <el-tag size="small" style="margin-left: 8px">{{ ticket.status }}</el-tag>
    </template>
    <p class="desc">{{ ticket.description }}</p>
    <el-descriptions :column="3" size="small" border>
      <el-descriptions-item label="分类">{{ ticket.categoryName }}</el-descriptions-item>
      <el-descriptions-item label="处理人">{{ ticket.handlerName }}</el-descriptions-item>
      <el-descriptions-item label="最近回复">{{ formatTime(ticket.lastReplyTime) || '—' }}</el-descriptions-item>
    </el-descriptions>

    <el-card shadow="never" class="reco">
      <template #header><strong>推荐方案</strong></template>
      <el-table v-if="recommends.length" :data="recommends" size="small">
        <el-table-column prop="question" label="问题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="answer" label="解决方案" min-width="240" show-overflow-tooltip />
        <el-table-column prop="score" label="得分" width="70" />
        <el-table-column label="命中关键词" width="140">
          <template #default="{ row }">{{ row.hits.join('、') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button size="small" type="primary" link :disabled="adopted.includes(row.kbId)"
              @click="adopt(row)">{{ adopted.includes(row.kbId) ? '已采纳' : '采纳' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无匹配方案" :image-size="60" />
    </el-card>

    <el-divider>会话记录</el-divider>
    <MessagePanelUI :ticket-id="ticket.ticketId" :status="ticket.status" :current-user-id="currentUserId" />

    <div v-if="ticket.status === '处理中'" class="close-row">
      <el-button type="danger" @click="close">关闭工单</el-button>
    </div>
  </el-card>
</template>

<style scoped>
.desc { color: #606266; }
.reco { margin: 12px 0; }
.close-row { display: flex; justify-content: flex-end; margin-top: 12px; }
</style>
