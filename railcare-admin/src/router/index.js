import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '../views/Layout.vue'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import AuditList from '../views/AuditList.vue'
import OrderDetail from '../views/OrderDetail.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: Dashboard, meta: { title: '后台首页' } },
      { path: 'audit', component: AuditList, meta: { title: '订单审核' } },
      { path: 'order/:orderNo', component: OrderDetail, meta: { title: '工单详情' } }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) {
    return '/login'
  }
  return true
})

export default router
