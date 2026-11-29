<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api'

const router = useRouter()
const mode = ref('login')
const loading = ref(false)
const form = reactive({ username: '', password: '' })
// 与后端 RegisterRequest 保持一致：账号字母数字区分大小写，密码可见 ASCII 且须含字母和数字
const NAME_RE = /^[A-Za-z0-9]{4,32}$/
const PASSWORD_RE = /^(?=.*[A-Za-z])(?=.*\d)[\x21-\x7E]{8,32}$/

async function submit() {
  if (!form.username.trim() || !form.password) {
    ElMessage.warning('请填写账号与密码')
    return
  }
  // 仅注册时校验格式，登录不做限制，避免历史账号被新规则挡住
  if (mode.value === 'register') {
    if (!NAME_RE.test(form.username.trim())) {
      ElMessage.warning('账号需为 4～32 位字母或数字')
      return
    }
    if (!PASSWORD_RE.test(form.password)) {
      ElMessage.warning('密码需为 8～32 位，须含字母和数字，可使用特殊符号，不能含空格或中文')
      return
    }
  }
  loading.value = true
  try {
    const data = mode.value === 'login' ? await login(form) : await register(form)
    localStorage.setItem('token', data.accessToken)
    // role 由后端返回，前端按角色跳转到对应工作台
    localStorage.setItem('user', JSON.stringify({ id: data.user.id, username: data.user.username, role: data.user.roles[0] }))
    ElMessage.success(mode.value === 'login' ? '登录成功' : '注册成功')
    const role = data.user.roles[0]
    router.push({ name: role === 'USER' ? 'user' : role === 'CS' ? 'agent' : 'stat' })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <h2>{{ mode === 'login' ? '登录' : '注册' }}</h2>
      <el-form label-width="40px" label-position="left" @submit.prevent="submit">
        <el-form-item label="账号">
          <el-input v-model="form.username" maxlength="32" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password
                    :maxlength="mode === 'register' ? 32 : 72" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label-width="0">
          <el-button type="primary" :loading="loading" style="width: 100%" @click="submit">
            {{ mode === 'login' ? '登录' : '注册并登录' }}
          </el-button>
        </el-form-item>
        <el-form-item label-width="0">
          <div class="switch-row">
            <el-button link @click="mode = mode === 'login' ? 'register' : 'login'">
              {{ mode === 'login' ? '没有账号？去注册' : '已有账号？去登录' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 100px);
}
.login-card { width: 420px; max-width: 92vw; }
.login-card :deep(.el-form-item__label) { padding-right: 8px; }
.login-card h2 { text-align: center; margin: 0 0 24px; }
.switch-row { display: flex; justify-content: flex-end; width: 100%; }
</style>
