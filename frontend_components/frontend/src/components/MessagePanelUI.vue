<script setup>
import { onUnmounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { listMessages, sendMessage } from '../api'
import { formatTime } from '../utils/time'

// 边界类 MessagePanelUI：会话消息展示与发送，0.5 秒轮询拉取新消息
const props = defineProps({
  ticketId: { type: Number, required: true },
  status: { type: String, default: '' },
  currentUserId: { type: Number, default: null },
})

const messages = ref([])
const content = ref('')
let timer = null

async function refresh() {
  if (!props.ticketId || document.hidden) return
  try {
    messages.value = await listMessages(props.ticketId)
  } catch { /* 静默，下一轮继续 */ }
}

function start() {
  stop()
  refresh()
  timer = setInterval(refresh, 500)
}

function stop() {
  if (timer) { clearInterval(timer); timer = null }
}

// 发送人展示：优先用后端回填的账号名，缺失时退回 #id
function senderLabel(message) {
  return message.senderName || `#${message.senderId}`
}

async function send() {
  const text = content.value.trim()
  if (!text) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  await sendMessage(props.ticketId, text)
  content.value = ''
  await refresh()
}

watch(() => props.ticketId, start, { immediate: true })
onUnmounted(stop)
</script>

<template>
  <div class="panel">
    <div class="messages">
      <p v-for="message in messages" :key="message.msgId" :class="{ mine: message.senderId === currentUserId }">
        <strong>{{ senderLabel(message) }}</strong><span class="time">{{ formatTime(message.sendTime) }}</span>
        <br />{{ message.content }}
      </p>
      <el-empty v-if="!messages.length" description="暂无消息" />
    </div>
    <div v-if="status === '处理中'">
      <el-input v-model="content" type="textarea" :rows="3" maxlength="1000" show-word-limit
        placeholder="输入内容（≤1000 字，Enter 换行）" @keyup.enter.ctrl="send" />
      <div class="send-row">
        <el-button type="primary" @click="send">发送</el-button>
      </div>
    </div>
    <el-alert v-else :title="status === '新建' ? '工单尚未接单，会话暂不可用' : '工单已关闭，会话只读'" type="info" :closable="false" />
  </div>
</template>

<style scoped>
.time { color: #909399; font-size: 12px; margin-left: 8px; }
.send-row { display: flex; justify-content: flex-end; margin-top: 8px; }
.messages p { border-bottom: 1px dashed #ebeef5; padding: 6px 0; }
.mine { color: #2b5d66; }
</style>
