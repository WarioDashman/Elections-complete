import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import LoginPage from './LoginPage.vue'
import RegisterPage from './RegisterPage.vue'
import HomePage from './HomePage.vue'

const routes = [
    { path: '/', name: 'Home', component: HomePage },
    { path: '/login', name: 'LoginPage', component: LoginPage },
    { path: '/register', name: 'RegisterPage', component: RegisterPage },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes as RouteRecordRaw[],
})

router.beforeEach(async (to, _from, next) => {
    const requiresAdmin = to.meta.requiresAdmin

    if (!requiresAdmin) {
        return next()
    }

    return next('/')
})

export default router
