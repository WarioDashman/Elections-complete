import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import LoginPage from './pages/LoginPage.vue'
import RegisterPage from './pages/RegisterPage.vue'
import HomePage from './pages/HomePage.vue'
import ForumView from './routes/ForumView.vue'
import ForumDetailView from './routes/ForumDetailView.vue'
import ForumCreateView from './routes/ForumCreateView.vue'
import ForumEditView from './routes/ForumEditView.vue'
import LandingPage from './pages/LandingPage.vue'

const routes = [
    { path: '/welcome', name: 'LandingPage', component: LandingPage },
    { path: '/', name: 'Home', component: HomePage },
    { path: '/login', name: 'LoginPage', component: LoginPage },
    { path: '/register', name: 'RegisterPage', component: RegisterPage },
    { path: '/forums', name: 'ForumPage', component: ForumView },
    { path: '/forums/new', name: 'ForumCreatePage', component: ForumCreateView },
    { path: '/forums/:id/edit', name: 'ForumEditPage', component: ForumEditView },
    { path: '/forums/:id', name: 'ForumDetailPage', component: ForumDetailView },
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
