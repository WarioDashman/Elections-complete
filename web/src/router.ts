import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

declare module 'vue-router' {
    interface RouteMeta {
        requiresAuth?: boolean   // must be logged in
        requiresGuest?: boolean  // must NOT be logged in (login/register pages)
        requiresAdmin?: boolean  // must be ADMIN or DEV role
        title?: string           // browser tab title
    }
}

const APP_NAME = 'TK Verkiezingen'

const routes = [
    { path: '/',                                   name: 'LandingPage',          component: () => import('@/views/LandingView.vue'),           meta: { title: APP_NAME } },
    { path: '/login',                              name: 'LoginPage',            component: () => import('@/views/LoginView.vue'),              meta: { requiresGuest: true,  title: `Inloggen — ${APP_NAME}` } },
    { path: '/register',                           name: 'RegisterPage',         component: () => import('@/views/RegisterView.vue'),           meta: { requiresGuest: true,  title: `Registreren — ${APP_NAME}` } },
    { path: '/partylist',                          name: 'PartyMenu',            component: () => import('@/views/PartyMenuView.vue'),          meta: { title: `Politieke Partijen — ${APP_NAME}` } },
    { path: '/parties/:id',                        name: 'PartyDetail',          component: () => import('@/views/PartyDetailView.vue'),        meta: { title: `Partij — ${APP_NAME}` },                           props: true },
    { path: '/forums',                             name: 'ForumPage',            component: () => import('@/views/ForumView.vue'),              meta: { title: `Politieke Discussies — ${APP_NAME}` } },
    { path: '/forums/new',                         name: 'ForumCreatePage',      component: () => import('@/views/ForumCreateView.vue'),        meta: { requiresAuth: true,   title: `Nieuw onderwerp — ${APP_NAME}` } },
    { path: '/forums/:id/edit',                    name: 'ForumEditPage',        component: () => import('@/views/ForumEditView.vue'),          meta: { requiresAuth: true,   title: `Onderwerp bewerken — ${APP_NAME}` } },
    { path: '/forums/:id',                         name: 'ForumDetailPage',      component: () => import('@/views/ForumDetailView.vue'),        meta: { title: `Discussie — ${APP_NAME}` } },
    { path: '/stemwijzer',                         name: 'VotingGuide',          component: () => import('@/views/StemwijzerView.vue'),         meta: { title: `Stemwijzer — ${APP_NAME}` } },
    { path: '/nieuws',                             name: 'NewsPage',             component: () => import('@/views/NewsView.vue'),               meta: { title: `Politiek Nieuws — ${APP_NAME}` } },
    { path: '/account',                            name: 'MyAccount',            component: () => import('@/views/MyAccountView.vue'),          meta: { requiresAuth: true,   title: `Mijn Account — ${APP_NAME}` } },
    { path: '/candidates/:electionId/:id',         name: 'CandidateDetail',      component: () => import('@/views/CandidateDetailView.vue'),    meta: { title: `Kandidaat — ${APP_NAME}` },                        props: true },
    { path: '/compare',                            name: 'ComparePage',          component: () => import('@/views/CompareView.vue'),            meta: { title: `Vergelijk Resultaten — ${APP_NAME}` } },
    { path: '/debattenkalender',                   name: 'DebattenkalenderPage', component: () => import('@/views/DebattenkalenderView.vue'),   meta: { title: `Debattenkalender — ${APP_NAME}` } },
    { path: '/partijprogramma',                    name: 'PartijprogrammaPage',  component: () => import('@/views/PartijprogrammaView.vue'),    meta: { title: `Partijprogramma Vergelijker — ${APP_NAME}` } },
    { path: '/search',                             name: 'SearchPage',           component: () => import('@/views/SearchView.vue'),             meta: { title: `Zoeken — ${APP_NAME}` } },
    { path: '/democratie',                         name: 'DemocratieLes',        component: () => import('@/views/DemocratieLesView.vue'),      meta: { title: `Democratieles — ${APP_NAME}` } },
    { path: '/peilingen',                          name: 'Peilingen',            component: () => import('@/views/PeilingenView.vue'),          meta: { title: `Peilingen — ${APP_NAME}` } },
    { path: '/map',                                name: 'Map',                  component: () => import('@/views/MapView.vue'),                meta: { title: `Stemmenkaart — ${APP_NAME}` } },
    { path: '/users/:id',                          name: 'UserProfile',          component: () => import('@/views/UserProfileView.vue'),        meta: { title: `Profiel — ${APP_NAME}` },                          props: true },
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
