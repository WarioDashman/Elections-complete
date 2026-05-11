import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import LandingView from '@/views/LandingView.vue'
import LoginView from '@/views/LoginView.vue'
import RegisterView from '@/views/RegisterView.vue'
import PartyMenuView from '@/views/PartyMenuView.vue'
import PartyDetailView from '@/views/PartyDetailView.vue'
import ForumView from '@/views/ForumView.vue'
import ForumDetailView from '@/views/ForumDetailView.vue'
import ForumCreateView from '@/views/ForumCreateView.vue'
import ForumEditView from '@/views/ForumEditView.vue'
import StemwijzerView from '@/views/StemwijzerView.vue'
import NewsView from '@/views/NewsView.vue'
import MyAccountView from '@/views/MyAccountView.vue'
import CandidateDetailView from '@/views/CandidateDetailView.vue'
import CompareView from '@/views/CompareView.vue'
import DebattenkalenderView from '@/views/DebattenkalenderView.vue'
import PartijprogrammaView from '@/views/PartijprogrammaView.vue'

const routes = [
    { path: '/', name: 'LandingPage', component: LandingView },
    { path: '/login', name: 'LoginPage', component: LoginView },
    { path: '/register', name: 'RegisterPage', component: RegisterView },
    { path: '/partylist', name: 'PartyMenu', component: PartyMenuView },
    { path: '/parties/:id', name: 'PartyDetail', component: PartyDetailView, props: true },
    { path: '/forums', name: 'ForumPage', component: ForumView },
    { path: '/forums/new', name: 'ForumCreatePage', component: ForumCreateView },
    { path: '/forums/:id/edit', name: 'ForumEditPage', component: ForumEditView },
    { path: '/forums/:id', name: 'ForumDetailPage', component: ForumDetailView },
    { path: '/stemwijzer', name: 'VotingGuide', component: StemwijzerView },
    { path: '/nieuws', name: 'NewsPage', component: NewsView },
    { path: '/account', name: 'MyAccount', component: MyAccountView },
    { path: '/candidates/:electionId/:id', name: 'CandidateDetail', component: CandidateDetailView, props: true },
    { path: '/compare', name: 'ComparePage', component: CompareView },
    { path: '/debattenkalender', name: 'DebattenkalenderPage', component: DebattenkalenderView },
    { path: '/partijprogramma', name: 'PartijprogrammaPage', component: PartijprogrammaView },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes as RouteRecordRaw[],
})

router.beforeEach(async (to, _from, next) => {
    const requiresAdmin = to.meta.requiresAdmin
    if (!requiresAdmin) return next()
    return next('/')
})

export default router
