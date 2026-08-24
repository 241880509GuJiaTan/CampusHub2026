import { createRouter, createWebHashHistory } from 'vue-router'
import WelcomePage from '../components/WelcomePage.vue'
import AuthPage from '../components/AuthPage.vue'
import AppLayout from '../components/AppLayout.vue'
import ProfilePage from '../components/ProfilePage.vue'
import RequirementPublish from '../components/RequirementPublish.vue'
import RequirementList from '../components/RequirementList.vue'
import MyOrders from '../components/MyOrders.vue'
import MessageCenter from '../components/MessageCenter.vue'

const routes = [
  { path: '/', component: WelcomePage },        // 欢迎页
  { path: '/auth', component: AuthPage },       // 登录/注册页
  {
    path: '/',
    component: AppLayout,
    meta: { requiresAuth: true },
    children: [
      { path: 'profile', component: ProfilePage },
      { path: 'publish', component: RequirementPublish },
      { path: 'requirements', component: RequirementList },
      { path: 'my-orders', component: MyOrders },
      { path: '', redirect: '/requirements' },
      { path: 'messages', component: MessageCenter }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫：需要登录的页面跳转到 /auth
router.beforeEach((to, from, next) => {
  const userId = localStorage.getItem('userId')
  if (to.meta.requiresAuth && !userId) {
    next('/auth')
  } else {
    next()
  }
})

export default router