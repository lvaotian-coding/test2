import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/manager/home' },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      children: [
        { path: 'home', meta: { name: '系统首页' }, component: () => import('@/views/manager/Home.vue'),  },
        { path: 'admin', meta: { name: '管理员信息' }, component: () => import('@/views/manager/Admin.vue'), },
        { path: 'notice', meta: { name: '系统公告' }, component: () => import('@/views/manager/Notice.vue'), },
        { path: 'person', meta: { name: '个人资料' }, component: () => import('@/views/manager/Person.vue'), },
        { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/manager/Password.vue'), },
        { path: 'user', meta: { name: '学生信息' }, component: () => import('@/views/manager/User.vue'), },
        { path: 'repairer', meta: { name: '维修员信息' }, component: () => import('@/views/manager/Repairer.vue'), },
        { path: 'category', meta: { name: '设备分类' }, component: () => import('@/views/manager/Category.vue'), },
        { path: 'device', meta: { name: '设备信息' }, component: () => import('@/views/manager/Device.vue'), },
        { path: 'deviceUser', meta: { name: '设备信息' }, component: () => import('@/views/manager/DeviceUser.vue'), },
        { path: 'apply', meta: { name: '设备申请' }, component: () => import('@/views/manager/Apply.vue'), },
        { path: 'fix', meta: { name: '设备报修' }, component: () => import('@/views/manager/Fix.vue'), },
        { path: 'fixRecord', meta: { name: '维修记录' }, component: () => import('@/views/manager/FixRecord.vue'), },
        { path: 'feedback', meta: { name: '维修反馈' }, component: () => import('@/views/manager/Feedback.vue'), },
        { path: 'info', meta: { name: '校园资讯' }, component: () => import('@/views/manager/Info.vue'), },
        { path: 'info2', meta: { name: '校园资讯' }, component: () => import('@/views/manager/Info2.vue'), },
        { path: 'infoDetail', meta: { name: '资讯详情' }, component: () => import('@/views/manager/InfoDetail.vue'), },
        { path: 'comment', meta: { name: '交流反馈' }, component: () => import('@/views/manager/Comment.vue'), },
        { path: 'comment2', meta: { name: '交流反馈' }, component: () => import('@/views/manager/Comment2.vue'), },
        { path: 'statistics', meta: { name: '数据统计' }, component: () => import('@/views/manager/Statistics.vue'), },
      ]
    },

    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
    { path: '/404', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)', redirect: '/404' }
  ]
})

export default router
