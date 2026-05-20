import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes = [
    { path: '/',                                   name: 'LandingPage',         component: () => import('@/views/LandingView.vue') },
    { path: '/login',                              name: 'LoginPage',           component: () => import('@/views/LoginView.vue') },
    { path: '/register',                           name: 'RegisterPage',        component: () => import('@/views/RegisterView.vue') },
    { path: '/partylist',                          name: 'PartyMenu',           component: () => import('@/views/PartyMenuView.vue') },
    { path: '/parties/:id',                        name: 'PartyDetail',         component: () => import('@/views/PartyDetailView.vue'), props: true },
    { path: '/forums',                             name: 'ForumPage',           component: () => import('@/views/ForumView.vue') },
    { path: '/forums/new',                         name: 'ForumCreatePage',     component: () => import('@/views/ForumCreateView.vue') },
    { path: '/forums/:id/edit',                    name: 'ForumEditPage',       component: () => import('@/views/ForumEditView.vue') },
    { path: '/forums/:id',                         name: 'ForumDetailPage',     component: () => import('@/views/ForumDetailView.vue') },
    { path: '/stemwijzer',                         name: 'VotingGuide',         component: () => import('@/views/StemwijzerView.vue') },
    { path: '/nieuws',                             name: 'NewsPage',            component: () => import('@/views/NewsView.vue') },
    { path: '/account',                            name: 'MyAccount',           component: () => import('@/views/MyAccountView.vue') },
    { path: '/candidates/:electionId/:id',         name: 'CandidateDetail',     component: () => import('@/views/CandidateDetailView.vue'), props: true },
    { path: '/compare',                            name: 'ComparePage',         component: () => import('@/views/CompareView.vue') },
    { path: '/debattenkalender',                   name: 'DebattenkalenderPage', component: () => import('@/views/DebattenkalenderView.vue') },
    { path: '/partijprogramma',                    name: 'PartijprogrammaPage', component: () => import('@/views/PartijprogrammaView.vue') },
    { path: '/search',                             name: 'SearchPage',          component: () => import('@/views/SearchView.vue') },
    { path: '/democratie',                         name: 'DemocratieLes',       component: () => import('@/views/DemocratieLesView.vue') },
    { path: '/peilingen',                          name: 'Peilingen',           component: () => import('@/views/PeilingenView.vue') },
    { path: '/map',                                name: 'Map',                 component: () => import('@/views/MapView.vue') },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes as RouteRecordRaw[],
    scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
    if (!to.meta.requiresAdmin) return true
    return '/'
})

export default router
