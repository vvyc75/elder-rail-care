<template>
  <div v-if="order">
    <el-card shadow="never" class="head">
      <div class="head-top">
        <div>
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag :type="STATUS[order.status].type" size="large" class="status">
            {{ STATUS[order.status].text }}
          </el-tag>
        </div>
        <el-button @click="$router.back()">返回列表</el-button>
      </div>

      <el-descriptions :column="2" border class="desc">
        <el-descriptions-item label="老人姓名">{{ elder.name }}</el-descriptions-item>
        <el-descriptions-item label="身份证">{{ elder.idCard }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ elder.phone }}</el-descriptions-item>
        <el-descriptions-item label="行动能力">{{ elder.mobility }}</el-descriptions-item>
        <el-descriptions-item label="病史">{{ elder.medicalHistory }}</el-descriptions-item>
        <el-descriptions-item label="过敏史">{{ elder.allergy }}</el-descriptions-item>
        <el-descriptions-item label="车次">{{ order.trainNo }}</el-descriptions-item>
        <el-descriptions-item label="出行日期">{{ order.travelDate }}</el-descriptions-item>
        <el-descriptions-item label="区间">{{ order.departStation }} → {{ order.arriveStation }}</el-descriptions-item>
        <el-descriptions-item label="座位">{{ order.seatNo }}</el-descriptions-item>
        <el-descriptions-item label="家属联系人">{{ order.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ order.contactPhone }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-row :gutter="16" class="body">
      <el-col :span="15">
        <el-card shadow="never">
          <template #header><b>看护时间线</b></template>
          <el-timeline>
            <el-timeline-item
              v-for="e in events"
              :key="e.id"
              :timestamp="e.createdAt"
              :type="e.level === 1 ? 'danger' : 'primary'"
            >
              <div :class="{ danger: e.level === 1 }">
                <b>{{ EVENT_LABEL[e.eventType] || e.eventType }}</b>
                <div class="event-content">{{ e.content }}</div>
                <div class="operator">{{ e.operator }}</div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :span="9">
        <el-card shadow="never">
          <template #header><b>可执行操作</b></template>
          <div class="actions">
            <template v-if="order.status === 'PENDING_REVIEW'">
              <el-button type="primary" class="full" @click="openReview">审核</el-button>
            </template>
            <template v-else-if="order.status === 'APPROVED'">
              <el-button type="primary" class="full" @click="checkIn">进站确认</el-button>
            </template>
            <template v-else-if="order.status === 'IN_STATION'">
              <el-button type="primary" class="full" @click="patrol">登记巡视（转行程中）</el-button>
              <el-button type="danger" class="full" @click="abnormal">登记异常</el-button>
            </template>
            <template v-else-if="order.status === 'IN_TRIP'">
              <el-button class="full" @click="patrol">登记巡视</el-button>
              <el-button type="danger" class="full" @click="abnormal">登记异常</el-button>
              <el-button type="primary" class="full" @click="handover">到站交接</el-button>
            </template>
            <template v-else>
              <el-alert :title="`流程已结束（${STATUS[order.status].text}），不可再操作`" type="info" :closable="false" />
            </template>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="reviewVisible" title="审核看护申请" width="420px">
      <el-radio-group v-model="review.pass">
        <el-radio :value="true">通过</el-radio>
        <el-radio :value="false">驳回</el-radio>
      </el-radio-group>
      <el-input
        v-if="!review.pass"
        v-model="review.reason"
        type="textarea"
        :rows="3"
        placeholder="请填写驳回原因（必填）"
        class="reason"
      />
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../utils/http'
import { STATUS, EVENT_LABEL } from '../utils/status'

const route = useRoute()
const orderNo = route.params.orderNo
const order = ref(null)
const elder = ref({})
const events = ref([])
const reviewVisible = ref(false)
const review = reactive({ pass: true, reason: '' })

async function load() {
  const data = await http.get(`/orders/${orderNo}`)
  order.value = data.order
  elder.value = data.elder || {}
  events.value = data.events
}

function openReview() {
  review.pass = true
  review.reason = ''
  reviewVisible.value = true
}

async function submitReview() {
  if (!review.pass && !review.reason.trim()) {
    ElMessage.warning('驳回必须填写原因')
    return
  }
  await http.post(`/admin/orders/${orderNo}/review`, review)
  ElMessage.success(review.pass ? '已审核通过' : '已驳回')
  reviewVisible.value = false
  load()
}

async function sendEvent(type, content) {
  await http.post(`/admin/orders/${orderNo}/events`, { type, content, operator: '工作人员' })
  ElMessage.success('操作成功')
  load()
}

async function checkIn() {
  await ElMessageBox.confirm('确认老人已到站并完成进站核验？', '进站确认')
  sendEvent('CHECK_IN', '进站确认，老人已到站候车')
}

async function patrol() {
  const { value } = await ElMessageBox.prompt('登记巡视情况', '巡视记录', {
    inputValue: '巡视正常，老人状态良好',
    inputPlaceholder: '如：已安置座位，老人状态良好'
  })
  sendEvent('PATROL', value)
}

async function abnormal() {
  const { value } = await ElMessageBox.prompt('请描述异常情况（将立即推送家属）', '登记异常', {
    inputPlaceholder: '如：老人自述胸闷，已联系列车长',
    inputValidator: (v) => (v && v.trim() ? true : '异常描述不能为空')
  })
  sendEvent('ABNORMAL', value)
}

async function handover() {
  await ElMessageBox.confirm('确认已与到达站工作人员完成交接？', '到站交接')
  sendEvent('HANDOVER', '到站交接完成，行程结束')
}

onMounted(load)
</script>

<style scoped>
.head-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.order-no { font-size: 18px; font-weight: 600; margin-right: 10px; }
.status { vertical-align: middle; }
.body { margin-top: 16px; }
.event-content { color: #555; margin-top: 4px; }
.operator { color: #999; font-size: 12px; margin-top: 2px; }
.danger b { color: #f56c6c; }
.actions .full { width: 100%; margin: 0 0 12px 0; }
.reason { margin-top: 12px; }
</style>
