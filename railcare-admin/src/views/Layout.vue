<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">老年旅客看护</div>
      <el-menu :default-active="$route.path" router class="menu">
        <el-menu-item index="/dashboard">后台首页</el-menu-item>
        <el-menu-item index="/audit">订单审核</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <span class="title">高铁独自出行老年旅客看护服务系统</span>
        <span class="user">
          {{ name }}
          <el-button link type="primary" @click="logout">退出</el-button>
        </span>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const name = ref(localStorage.getItem('name') || '工作人员')

function logout() {
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #001529; }
.logo { color: #fff; font-size: 16px; font-weight: 600; padding: 18px 20px; }
.menu { border-right: none; background: #001529; }
.menu :deep(.el-menu-item) { color: #c0c4cc; }
.menu :deep(.el-menu-item.is-active) { color: #fff; background: #1677ff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #eee;
}
.title { font-size: 15px; color: #333; }
.user { color: #666; }
</style>
