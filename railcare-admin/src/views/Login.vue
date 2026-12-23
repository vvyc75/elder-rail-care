<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>工作人员后台登录</h2>
      <p class="sub">高铁独自出行老年旅客看护服务系统</p>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" class="btn" :loading="loading" @click="submit">登 录</el-button>
      </el-form>
      <p class="tip">演示账号：admin / 123456</p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../utils/http'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await http.post('/auth/staff/login', form)
    localStorage.setItem('token', data.token)
    localStorage.setItem('name', data.name)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #e8f1ff, #f7fbff);
}
.login-card { width: 380px; padding: 10px 16px 24px; }
h2 { margin: 10px 0 4px; }
.sub { color: #888; font-size: 13px; margin-bottom: 18px; }
.btn { width: 100%; height: 40px; margin-top: 6px; }
.tip { color: #999; font-size: 12px; margin-top: 14px; text-align: center; }
</style>
