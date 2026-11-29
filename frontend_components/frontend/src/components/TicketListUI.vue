<script setup>
import { computed, ref } from 'vue'

// 边界类 TicketListUI：E4 我的工单列表，支持按状态筛选，点击行通知容器加载详情
const props = defineProps({ tickets: { type: Array, default: () => [] } })
const emit = defineEmits(['open'])

// 与后端 TicketStatus 取值保持一致的三态中文
const STATUS_OPTIONS = ['全部', '新建', '处理中', '已关闭']
const status = ref('全部')

const visibleTickets = computed(() =>
  status.value === '全部' ? props.tickets : props.tickets.filter((item) => item.status === status.value)
)
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="header-row">
        <strong>我的工单（共 {{ tickets.length }} 条）</strong>
        <el-select v-model="status" size="small" style="width: 120px">
          <el-option v-for="item in STATUS_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
      </div>
    </template>
    <el-table v-if="visibleTickets.length" :data="visibleTickets" size="small" highlight-current-row
      @row-click="(row) => emit('open', row)">
      <el-table-column prop="ticketNo" label="工单号" width="150" />
      <el-table-column prop="title" label="标题" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="status" label="状态" width="90" />
      <el-table-column prop="handlerName" label="处理人" width="100" />
    </el-table>
    <el-empty v-else description="暂无工单记录" />
  </el-card>
</template>

<style scoped>
.header-row { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
</style>
