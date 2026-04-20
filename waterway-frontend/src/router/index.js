import Vue from 'vue'
import VueRouter from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '数据总览', icon: 'el-icon-data-analysis' }
      },
      {
        path: 'scene',
        name: 'Scene',
        component: () => import('@/views/scene/SceneList.vue'),
        meta: { title: '场景管理', icon: 'el-icon-location' }
      },
      {
        path: 'optical',
        name: 'Optical',
        component: () => import('@/views/optical/OpticalList.vue'),
        meta: { title: '光学数据', icon: 'el-icon-camera' }
      },
      {
        path: 'acoustic',
        name: 'Acoustic',
        component: () => import('@/views/acoustic/AcousticList.vue'),
        meta: { title: '声学数据', icon: 'el-icon-headset' }
      },
      {
        path: 'analysis',
        name: 'Analysis',
        component: () => import('@/views/analysis/AnalysisList.vue'),
        meta: { title: '分析结果', icon: 'el-icon-data-line' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user', admin: true }
      }
    ]
  },
  { path: '*', redirect: '/' }
]

const router = new VueRouter({ mode: 'history', routes })

NProgress.configure({ showSpinner: false })

router.beforeEach((to, from, next) => {
  NProgress.start()
  const isLoggedIn = store.getters.isLoggedIn

  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
  } else if (to.meta.guest && isLoggedIn) {
    next('/')
  } else if (to.meta.admin && !store.getters.isAdmin) {
    next('/')
  } else {
    next()
  }
})

router.afterEach(() => NProgress.done())

// 捕获导航守卫重定向错误（Vue Router 将 next('/path') 视为导航中断）
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    // 忽略重定向错误
    if (err.name !== 'NavigationDuplicated' && !err.message?.includes('Redirected')) {
      throw err
    }
  })
}

const originalReplace = VueRouter.prototype.replace
VueRouter.prototype.replace = function replace(location) {
  return originalReplace.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated' && !err.message?.includes('Redirected')) {
      throw err
    }
  })
}

export default router
