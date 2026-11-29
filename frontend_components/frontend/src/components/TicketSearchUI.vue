<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { searchTickets } from '../api'

// 边界类 TicketSearchUI：E5 只记得问题内容时的历史工单检索，点击结果行可打开该工单
const emit = defineEmits(['open'])
const hits = ref([])
const keyword = ref('')
const loading = ref(false)

async function search() {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入检索关键词')
    return
  }
  loading.value = true
  try {
    hits.value = await searchTickets(keyword.value.trim())
    if (!hits.value.length) ElMessage.info('未找到相似工单')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-card shadow="never">
    <template #header><strong>历史工单检索</strong></template>
    <div class="row">
      <el-input v-model="keyword" placeholder="请输入关键词检索" @keyup.enter="search" />
      <el-button :loading="loading" @click="search">检索</el-button>
    </div>
    <el-table :data="hits" size="small" highlight-current-row style="margin-top: 8px"
      empty-text="未找到相似工单"
      @row-click="(row) => emit('open', row)">
      <el-table-column prop="ticketNo" label="工单号" width="150" />
      <el-table-column prop="title" label="标题" show-overflow-tooltip />
      <el-table-column prop="score" label="得分" width="70" />
      <el-table-column label="命中关键词" width="180">
        <template #default="{ row }">{{ row.hits.join('、') }}</template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.row { display: flex; gap: 8px; }
</style>
