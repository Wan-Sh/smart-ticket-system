<script setup>
// 边界类 TicketTodoUI：E6 客服待办列表，接单动作交由容器处理
import { formatTime } from '../utils/time'

defineProps({ tickets: { type: Array, default: () => [] } })
const emit = defineEmits(['accept'])
</script>

<template>
  <el-card shadow="never">
    <template #header><strong>待办工单（新建 {{ tickets.length }}）</strong></template>
    <el-table :data="tickets" size="small">
      <el-table-column prop="ticketNo" label="工单号" width="150" />
      <el-table-column prop="title" label="标题" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="createTime" label="提交时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="emit('accept', row)">接单</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!tickets.length" description="暂无待办工单" />
  </el-card>
</template>
