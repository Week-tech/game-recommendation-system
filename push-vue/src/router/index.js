import Vue from 'vue'
import Router from 'vue-router'
import { getRole, getToken } from '../utils/auth'

import FrontLayout from '../layout/FrontLayout.vue'

Vue.use(Router)

const router = new Router({
  mode: 'history',
  routes: [
    { path: '/', redirect: '/home' },

    { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
    { path: '/register', component: () => import('../views/Register.vue'), meta: { public: true } },
    { path: '/forgot-password', component: () => import('../views/ForgotPassword.vue'), meta: { public: true } },

    {
      path: '/',
      component: FrontLayout,
      children: [
        { path: 'home', name: 'home', component: () => import('../views/Home.vue') },
        { path: 'games', name: 'games', component: () => import('../views/GameList.vue') },
        { path: 'game/:id', name: 'gameDetail', component: () => import('../views/GameDetail.vue'), props: true },

        { path: 'center', name: 'center', component: () => import('../views/Center.vue'), meta: { requiresAuth: true } },

        {
          path: 'admin',
          component: () => import('../views/admin/AdminLayout.vue'),
          meta: { requiresAuth: true, requiresRole: 'ADMIN' },
          children: [
            { path: 'tags', component: () => import('../views/admin/AdminTags.vue') },
            { path: 'games', component: () => import('../views/admin/AdminGames.vue') },
            { path: 'users', component: () => import('../views/admin/AdminUsers.vue') },
            { path: 'banners', component: () => import('../views/admin/AdminBanners.vue') }
          ]
        }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  if (to.meta && to.meta.requiresAuth) {
    if (!getToken()) return next('/login')
    // role check
    if (to.meta.requiresRole) {
      if (getRole() !== to.meta.requiresRole) return next('/home')
    }
  }
  next()
})

export default router

