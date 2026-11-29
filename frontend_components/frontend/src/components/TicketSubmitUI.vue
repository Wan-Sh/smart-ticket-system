<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { submitTicket } from '../api'

// 边界类 TicketSubmitUI：E2 提交工单，成功后把分类结果回传给容器
const emit = defineEmits(['submitted'])
const form = reactive({ title: '', description: '' })

async function submit() {
  if (!form.title.trim()) {
    ElMessage.warning('工单标题不能为空')
    return
  }
  if (!form.description.trim()) {
    ElMessage.warning('问题描述不能为空')
    return
  }
  const created = await submitTicket({ title: form.title.trim(), description: form.description.trim() })
  ElMessage.success(`提交成功：${created.ticketNo}，分类为${created.categoryName}`)
  form.title = ''
  form.description = ''
  emit('submitted', created)
}
</script>

<template>
  <el-card shadow="never">
    <template #header><strong>提交工单</strong></template>
    <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="工单标题（必填，≤100 字）" />
    <el-input v-model="form.description" type="textarea" :rows="4" maxlength="2000" show-word-limit
      placeholder="问题描述（必填，1～2000 字）" style="margin-top: 8px" />
    <el-button type="primary" style="margin-top: 8px" @click="submit">提交</el-button>
  </el-card>
</template>
