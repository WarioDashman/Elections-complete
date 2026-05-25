import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

declare module 'vue-router' {
    interface RouteMeta {
        requiresAuth?: boolean   // must be logged in
        requiresGuest?: boolean  // must NOT be logged in (login/register pages)
        requiresAdmin?: boolean  // must be ADMIN or DEV role
    }
}

const routes = [
    { path: '/',                                   name: 'LandingPage',         component: () => import('@/views/LandingView.vue') },
    { path: '/login',                              name: 'LoginPage',           component: () => import('@/views/LoginView.vue'),             meta: { requiresGuest: true } },
    { path: '/register',                           name: 'RegisterPage',        component: () => import('@/views/RegisterView.vue'),          meta: { requiresGuest: true } },
    { path: '/partylist',                          name: 'PartyMenu',           component: () => import('@/views/PartyMenuView.vue') },
    { path: '/parties/:id',                        name: 'PartyDetail',         component: () => import('@/views/PartyDetailView.vue'),       props: true },
    { path: '/forums',                             name: 'ForumPage',           component: () => import('@/views/ForumView.vue') },
    { path: '/forums/new',                         name: 'ForumCreatePage',     component: () => import('@/views/ForumCreateView.vue'),       meta: { requiresAuth: true } },
    { path: '/forums/:id/edit',                    name: 'ForumEditPage',       component: () => import('@/views/ForumEditView.vue'),         meta: { requiresAuth: true } },
    { path: '/forums/:id',                         name: 'ForumDetailPage',     component: () => import('@/views/ForumDetailView.vue') },
    { path: '/stemwijzer',                         name: 'VotingGuide',         component: () => import('@/views/StemwijzerView.vue') },
    { path: '/nieuws',                             name: 'NewsPage',            component: () => import('@/views/NewsView.vue') },
    { path: '/account',                            name: 'MyAccount',           component: () => import('@/views/MyAccountView.vue'),         meta: { requiresAuth: true } },
    { path: '/candidates/:electionId/:id',         name: 'CandidateDetail',     component: () => import('@/views/CandidateDetailView.vue'),   props: true },
    { path: '/compare',                            name: 'ComparePage',         component: () => import('@/views/CompareView.vue') },
    { path: '/debattenkalender',                   name: 'DebattenkalenderPage', component: () => import('@/views/DebattenkalenderView.vue') },
    { path: '/partijprogramma',                    name: 'PartijprogrammaPage', component: () => import('@/views/PartijprogrammaView.vue') },
    { path: '/search',                             name: 'SearchPage',          component: () => import('@/views/SearchView.vue') },
    { path: '/democratie',                         name: 'DemocratieLes',       component: () => import('@/views/DemocratieLesView.vue') },
    { path: '/peilingen',                          name: 'Peilingen',           component: () => import('@/views/PeilingenView.vue') },
    { path: '/map',                                name: 'Map',                 component: () => import('@/views/MapView.vue') },
    { path: '/users/:id',                          name: 'UserProfile',         component: () => import('@/views/UserProfileView.vue'),       props: true },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes as RouteRecordRaw[],
    scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
    const authStore = useAuthStore()

    if (to.meta.requiresGuest && authStore.isLoggedIn) return '/'
    if (to.meta.requiresAuth && !authStore.isLoggedIn) return '/login'
    if (to.meta.requiresAdmin && !authStore.isAdmin) return '/'

    return true
})

export default router
