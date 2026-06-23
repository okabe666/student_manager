import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'students', component: () => import('../views/students/StudentsView.vue') },
      { path: 'classes', component: () => import('../views/classes/ClassesView.vue'), meta: { roles: ['ADMIN', 'TEACHER'] } },
      { path: 'courses', component: () => import('../views/courses/CoursesView.vue') },
      { path: 'scores', component: () => import('../views/scores/ScoresView.vue') },
      { path: 'users', component: () => import('../views/users/UsersView.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'logs', component: () => import('../views/logs/LogsView.vue'), meta: { roles: ['ADMIN'] } },
      { path: '403', component: () => import('../views/Forbidden.vue') },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    return true
  }
  const user = await auth.loadMe()
  if (!user) {
    return '/login'
  }
  if (to.meta.roles && !to.meta.roles.includes(user.role)) {
    return '/403'
  }
  return true
})

export default router
