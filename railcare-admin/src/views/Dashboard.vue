<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover"><div class="num">{{ stat.pendingReview }}</div><div class="label">待审核</div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="num">{{ stat.inStation }}</div><div class="label">站内看护中</div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="num">{{ stat.todayTrip }}</div><div class="label">行程进行中</div></el-card>
      </el-col>
    </el-row>

    <el-card class="alert-card" shadow="never">
      <template #header>
        <span class="alert-title">紧急告警</span>
        <span class="alert-tip">按发生时间倒序，点击可进入工单</span>
      </template>
      <el-table :data="stat.alerts" empty-text="暂无紧急告警" @row-click="goDetail">
        <el-table-column prop="orderNo" label="工单号" width="190" />
        <el-table-column prop="content" label="事件描述" />
        <el-table-column prop="createdAt" label="发生时间" width="180" />
        <el-table-column width="80">
          <template #default>
            <el-tag type="danger" effect="dark" size="small">紧急</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import http from '../utils/http'

const router = useRouter()
const stat = reactive({ pendingReview: 0, inStation: 0, todayTrip: 0, alerts: [] })

onMounted(async () => {
  const data = await http.get('/admin/dashboard')
  Object.assign(stat, data)
})

function goDetail(row) {
  router.push(`/order/${row.orderNo}`)
}
</script>

<style scoped>
.num { font-size: 30px; font-weight: 700; color: #1677ff; }
.label { color: #888; margin-top: 6px; }
.alert-card { margin-top: 18px; }
.alert-title { font-weight: 600; margin-right: 10px; }
.alert-tip { color: #999; font-size: 12px; }
</style>
