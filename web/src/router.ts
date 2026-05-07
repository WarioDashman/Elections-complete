import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import LoginPage from '@/pages/LoginPage.vue'
import RegisterPage from '@/pages/RegisterPage.vue'
import HomePage from '@/views/HomePage.vue'
import LandingPage from './pages/LandingPage.vue'
import PartyMenu from '@/views/PartyMenu.vue'
import PartyDetail from '@/views/PartyDetail.vue'
import ForumView from './routes/ForumView.vue'
import ForumDetailView from './routes/ForumDetailView.vue'
import ForumCreateView from './routes/ForumCreateView.vue'
import ForumEditView from './routes/ForumEditView.vue'
import VotingGuide from '@/components/Election/VotingGuide.vue'
import NewsView from '@/views/NewsView.vue'

const routes = [
    { path: '/', name: 'LandingPage', component: LandingPage },
    { path: '/welcome', name: 'Home', component: HomePage },
    { path: '/login', name: 'LoginPage', component: LoginPage },
    { path: '/register', name: 'RegisterPage', component: RegisterPage },
    { path: '/partylist', name: 'PartyMenu', component: PartyMenu },
    { path: '/parties/:id', name: 'PartyDetail', component: PartyDetail, props: true },
    { path: '/forums', name: 'ForumPage', component: ForumView },
    { path: '/forums/new', name: 'ForumCreatePage', component: ForumCreateView },
    { path: '/forums/:id/edit', name: 'ForumEditPage', component: ForumEditView },
    { path: '/forums/:id', name: 'ForumDetailPage', component: ForumDetailView },
    { path: '/stemwijzer', name: 'VotingGuide', component: VotingGuide },
    { path: '/nieuws', name: 'NewsPage', component: NewsView },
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
