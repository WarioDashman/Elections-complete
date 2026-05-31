import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

declare module 'vue-router' {
    interface RouteMeta {
        requiresAuth?: boolean
        requiresGuest?: boolean
        requiresAdmin?: boolean
        title?: string
    }
}

const APP_NAME = 'Democratie?'

const routes = [
    { path: '/',                                   name: 'LandingPage',          component: () => import('@/views/LandingView.vue'),            meta: { title: APP_NAME } },
    { path: '/login',                              name: 'LoginPage',            component: () => import('@/views/LoginView.vue'),              meta: { requiresGuest: true,  title: `Inloggen` } },
    { path: '/register',                           name: 'RegisterPage',         component: () => import('@/views/RegisterView.vue'),           meta: { requiresGuest: true,  title: `Registreren` } },
    { path: '/partylist',                          name: 'PartyMenu',            component: () => import('@/views/PartyMenuView.vue'),          meta: { title: `Politieke Partijen` } },
    { path: '/parties/:id',                        name: 'PartyDetail',          component: () => import('@/views/PartyDetailView.vue'),        meta: { title: `Partij` }, props: true },
    { path: '/forums',                             name: 'ForumPage',            component: () => import('@/views/ForumView.vue'),              meta: { title: `Politieke Discussies` } },
    { path: '/forums/new',                         name: 'ForumCreatePage',      component: () => import('@/views/ForumCreateView.vue'),        meta: { requiresAuth: true,   title: `Nieuw onderwerp` } },
    { path: '/forums/:id/edit',                    name: 'ForumEditPage',        component: () => import('@/views/ForumEditView.vue'),          meta: { requiresAuth: true,   title: `Onderwerp bewerken` } },
    { path: '/forums/:id',                         name: 'ForumDetailPage',      component: () => import('@/views/ForumDetailView.vue'),        meta: { title: `Discussie` } },
    { path: '/stemwijzer',                         name: 'VotingGuide',          component: () => import('@/views/StemwijzerView.vue'),         meta: { title: `Stemwijzer` } },
    { path: '/nieuws',                             name: 'NewsPage',             component: () => import('@/views/NewsView.vue'),               meta: { title: `Politiek Nieuws` } },
    { path: '/account',                            name: 'MyAccount',            component: () => import('@/views/MyAccountView.vue'),          meta: { requiresAuth: true,   title: `Mijn Account` } },
    { path: '/candidates/:electionId/:id',         name: 'CandidateDetail',      component: () => import('@/views/CandidateDetailView.vue'),    meta: { title: `Kandidaat` }, props: true },
    { path: '/compare',                            name: 'ComparePage',          component: () => import('@/views/CompareView.vue'),            meta: { title: `Vergelijk Resultaten` } },
    { path: '/debattenkalender',                   name: 'DebattenkalenderPage', component: () => import('@/views/DebattenkalenderView.vue'),   meta: { title: `Debattenkalender` } },
    { path: '/partijprogramma',                    name: 'PartijprogrammaPage',  component: () => import('@/views/PartijprogrammaView.vue'),    meta: { title: `Vergelijker` } },
    { path: '/search',                             name: 'SearchPage',           component: () => import('@/views/SearchView.vue'),             meta: { title: `Zoeken` } },
    { path: '/democratie',                         name: 'DemocratieLes',        component: () => import('@/views/DemocratieLesView.vue'),      meta: { title: `Democratieles` } },
    { path: '/peilingen',                          name: 'Peilingen',            component: () => import('@/views/PeilingenView.vue'),          meta: { title: `Peilingen` } },
    { path: '/map',                                name: 'Map',                  component: () => import('@/views/MapView.vue'),                meta: { title: `Stemmenkaart` } },
    { path: '/zetelverdeling',                     name: 'Zetelverdeling',       component: () => import('@/views/ZetelverdelingView.vue'),     meta: { title: `Zetelverdeling` } },
    { path: '/users/:id',                          name: 'UserProfile',          component: () => import('@/views/UserProfileView.vue'),        meta: { title: `Profiel` }, props: true },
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

router.afterEach((to) => {
    document.title = (to.meta.title as string | undefined) ?? APP_NAME
})

export default router
