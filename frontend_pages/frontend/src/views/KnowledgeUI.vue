<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createKnowledge, deleteKnowledge, listKnowledge, updateKnowledge } from '../api'

const items = ref([])
const dialog = ref(false)
const editingId = ref(null)
const draft = reactive({ question: '', answer: '', keywords: '', categoryId: null })
const route = useRoute()

async function load() {
  items.value = await listKnowledge()
}

function openCreate() {
  editingId.value = null
  Object.assign(draft, { question: '', answer: '', keywords: '', categoryId: null })
  dialog.value = true
}

function openEdit(item) {
  editingId.value = item.kbId
  Object.assign(draft, {
    question: item.question, answer: item.answer,
    keywords: item.keywords, categoryId: item.categoryId,
  })
  dialog.value = true
}

async function save() {
  if (!draft.question.trim() || !draft.answer.trim()) {
    ElMessage.warning('问题与答案不能为空')
    return
  }
  const payload = { question: draft.question.trim(), answer: draft.answer.trim(), keywords: draft.keywords.trim(), categoryId: draft.categoryId }
  if (editingId.value) await updateKnowledge(editingId.value, payload)
  else await createKnowledge(payload)
  dialog.value = false
  ElMessage.success(editingId.value ? '已更新' : '已新增')
  await load()
}

async function remove(item) {
  await ElMessageBox.confirm(`确认删除「${item.question}」？`, '提示', { type: 'warning' })
  await deleteKnowledge(item.kbId)
  ElMessage.success('已删除')
  await load()
}

// 从统计页“沉淀为知识条目”跳转过来时，用 query 里的标题预填新增表单
onMounted(async () => {
  await load()
  const preset = route.query.q
  if (typeof preset === 'string' && preset.trim()) {
    openCreate()
    draft.question = preset.trim()
  }
})
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <strong>知识库维护</strong>
      <el-button type="primary" size="small" style="float: right" @click="openCreate">新增条目</el-button>
    </template>
    <el-table :data="items" size="small">
      <el-table-column prop="kbId" label="编号" width="70" />
      <el-table-column prop="question" label="问题" />
      <el-table-column prop="answer" label="答案" show-overflow-tooltip />
      <el-table-column prop="keywords" label="关键词" width="180" />
      <el-table-column prop="useCount" label="采纳次数" width="90" />
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button link @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog" :title="editingId ? '编辑条目' : '新增条目'" width="560">
    <el-form label-width="80px">
      <el-form-item label="问题"><el-input v-model="draft.question" maxlength="200" /></el-form-item>
      <el-form-item label="答案"><el-input v-model="draft.answer" type="textarea" :rows="4" /></el-form-item>
      <el-form-item label="关键词"><el-input v-model="draft.keywords" placeholder="用英文逗号分隔" /></el-form-item>
      <el-form-item label="分类编号"><el-input v-model.number="draft.categoryId" placeholder="可留空" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog = false">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>
