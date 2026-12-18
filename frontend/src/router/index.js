import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import { storage } from '@/utils/storage'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/user/Home.vue'), meta: { title: '首页' } },
      { path: 'services', name: 'Services', component: () => import('@/views/user/Services.vue'), meta: { title: '服务列表' } },
      { path: 'services/:id', name: 'ServiceDetail', component: () => import('@/views/user/ServiceDetail.vue'), meta: { title: '服务详情' } },
      { path: 'packages/:id', name: 'PackageDetail', component: () => import('@/views/user/PackageDetail.vue'), meta: { title: '套餐详情' } },
      { path: 'memorials', name: 'Memorials', component: () => import('@/views/user/Memorials.vue'), meta: { title: '纪念馆' } },
      { path: 'memorials/:id', name: 'MemorialDetail', component: () => import('@/views/user/MemorialDetail.vue'), meta: { title: '纪念馆详情' } },
      { path: 'memorials/create', name: 'MemorialCreate', component: () => import('@/views/user/MemorialCreate.vue'), meta: { title: '创建纪念馆', requireAuth: true } },
      { path: 'pets', name: 'Pets', component: () => import('@/views/user/Pets.vue'), meta: { title: '宠物管理', requireAuth: true } },
      { path: 'appointment', name: 'Appointment', component: () => import('@/views/user/Appointment.vue'), meta: { title: '预约服务', requireAuth: true } },
      { path: 'orders', name: 'Orders', component: () => import('@/views/user/Orders.vue'), meta: { title: '我的订单', requireAuth: true } },
      { path: 'orders/:id', name: 'OrderDetail', component: () => import('@/views/user/OrderDetail.vue'), meta: { title: '订单详情', requireAuth: true } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { title: '个人中心', requireAuth: true } },
      { path: 'guide', name: 'Guide', component: () => import('@/views/user/Guide.vue'), meta: { title: '善后指南' } },
      { path: 'price', name: 'Price', component: () => import('@/views/user/Price.vue'), meta: { title: '服务价格' } },
      { path: 'contact', name: 'Contact', component: () => import('@/views/user/Contact.vue'), meta: { title: '联系我们' } },
      { path: 'quick-appointment', name: 'QuickAppointment', component: () => import('@/views/user/QuickAppointment.vue'), meta: { title: '一键预约', requireAuth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('@/views/user/Login.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'Register', component: () => import('@/views/user/Register.vue'), meta: { title: '注册' } },
  { path: '/admin/login', name: 'AdminLogin', component: () => import('@/views/admin/Login.vue'), meta: { title: '管理员登录' } },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requireAdmin: true },
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '仪表盘' } },
      { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/Users.vue'), meta: { title: '用户管理' } },
      { path: 'pets', name: 'AdminPets', component: () => import('@/views/admin/Pets.vue'), meta: { title: '宠物管理' } },
      { path: 'categories', name: 'AdminCategories', component: () => import('@/views/admin/Categories.vue'), meta: { title: '分类管理' } },
      { path: 'packages', name: 'AdminPackages', component: () => import('@/views/admin/Packages.vue'), meta: { title: '套餐管理' } },
      { path: 'orders', name: 'AdminOrders', component: () => import('@/views/admin/Orders.vue'), meta: { title: '订单管理' } },
      { path: 'appointments', name: 'AdminAppointments', component: () => import('@/views/admin/Appointments.vue'), meta: { title: '预约管理' } },
      { path: 'memorials', name: 'AdminMemorials', component: () => import('@/views/admin/Memorials.vue'), meta: { title: '纪念馆管理' } },
      { path: 'statistics', name: 'AdminStatistics', component: () => import('@/views/admin/Statistics.vue'), meta: { title: '数据统计' } },
      { path: 'logs', name: 'AdminLogs', component: () => import('@/views/admin/Logs.vue'), meta: { title: '操作日志' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 宠物殡葬` : '宠物殡葬管理系统'

  // 用户端需登录校验
  if (to.meta.requireAuth && !storage.getToken()) {
    NProgress.done()
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  // 管理端登录校验
  if (to.meta.requireAdmin && !storage.getAdminToken()) {
    NProgress.done()
    return next('/admin/login')
  }
  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router
