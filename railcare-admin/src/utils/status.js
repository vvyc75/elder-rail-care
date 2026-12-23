export const STATUS = {
  PENDING_REVIEW: { text: '待审核', type: 'warning' },
  APPROVED: { text: '审核通过', type: 'primary' },
  IN_STATION: { text: '站内看护中', type: 'success' },
  IN_TRIP: { text: '行程进行中', type: 'success' },
  COMPLETED: { text: '行程完成', type: 'info' },
  TERMINATED: { text: '异常终止', type: 'danger' }
}

export const EVENT_LABEL = {
  SUBMIT: '提交申请',
  APPROVED: '审核通过',
  PENDING_REVIEW: '待审核',
  IN_STATION: '进站确认',
  IN_TRIP: '行程开始',
  COMPLETED: '到站交接',
  TERMINATED: '异常终止',
  PATROL: '巡视记录',
  ABNORMAL: '异常事件'
}

export const STATUS_OPTIONS = Object.entries(STATUS).map(([value, s]) => ({
  value,
  label: s.text
}))
