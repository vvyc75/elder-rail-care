<template>
  <el-card shadow="never">
    <template #header>
      <el-form :inline="true" :model="query" class="filters">
        <el-form-item label="车次">
          <el-input v-model="query.trainNo" placeholder="G1234" clearable style="width: 130px" />
        </el-form-item>
        <el-form-item label="身份证">
          <el-input v-model="query.idCard" placeholder="老人身份证号" clearable style="width: 190px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 150px">
            <el-option v-for="s in STATUS_OPTIONS" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <el-table :data="rows" border>
      <el-table-column label="工单号" width="200">
        <template #default="{ row }">{{ row.order.orderNo }}</template>
      </el-table-column>
      <el-table-column label="老人" width="120">
        <template #default="{ row }">{{ row.elderName }}</template>
      </el-table-column>
      <el-table-column label="车次" width="100">
        <template #default="{ row }">{{ row.order.trainNo }}</template>
      </el-table-column>
      <el-table-column label="行程" min-width="180">
        <template #default="{ row }">
          {{ row.order.departStation }} → {{ row.order.arriveStation }}
          <span class="date">{{ row.order.travelDate }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="STATUS[row.order.status].type">{{ STATUS[row.order.status].text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/order/${row.order.orderNo}`)">查看</el-button>
          <el-button v-if="row.order.status === 'PENDING_REVIEW'" link type="warning"
                     @click="$router.push(`/order/${row.order.orderNo}`)">审核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.size"
      :current-page="query.page"
      @current-change="changePage"
    />
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../utils/http'
import { STATUS, STATUS_OPTIONS } from '../utils/status'

const rows = ref([])
const total = ref(0)
const query = reactive({ trainNo: '', idCard: '', status: '', page: 1, size: 10 })

async function load() {
  const data = await http.get('/admin/orders', { params: query })
  rows.value = data.records
  total.value = data.total
}

function reset() {
  Object.assign(query, { trainNo: '', idCard: '', status: '', page: 1 })
  load()
}

function changePage(p) {
  query.page = p
  load()
}

onMounted(load)
</script>

<style scoped>
.date { color: #999; margin-left: 8px; font-size: 12px; }
.pager { margin-top: 16px; justify-content: flex-end; }
.filters { margin-bottom: -10px; }
</style>
