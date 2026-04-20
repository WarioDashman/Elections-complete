import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import LoginPage from "@/views/LoginPage.vue";
import RegisterPage from '@/views/RegisterPage.vue'
import HomePage from '@/views/HomePage.vue'
import PartyMenu from '@/views/PartyMenu.vue'
import PartyDetail from '@/views/PartyDetail.vue'

const routes = [
  { path: '/', name: 'Home', component: HomePage },
  { path: '/login', name: 'LoginPage', component: LoginPage },
  { path: '/register', name: 'RegisterPage', component: RegisterPage },
  { path: '/partylist', name: 'PartyMenu', component: PartyMenu },
  { path: '/parties/:id', name: 'PartyDetail', component: PartyDetail, props: true },
];

const router = createRouter({
  history: createWebHistory(),
  routes: routes as unknown as RouteRecordRaw[],
});

router.beforeEach(async (to, _from, next) => {
  const requiresAdmin = to.meta.requiresAdmin;

  if (!requiresAdmin) {
    return next();
  }

  return next('/');
});

export default router;
