import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
// import LoginPage from "./LoginPage.vue";
// import RegisterPage from "./RegisterPage.vue";
import HomePage from "./HomePage.vue";
import LandingPage from "@/pages/LandingPage.vue";

const routes = [
  { path: '/', name: 'Home', component: HomePage },
  // { path: '/login', name: 'LoginPage', component: LoginPage },
  // { path: '/register', name: 'RegisterPage', component: RegisterPage },
  { path: '/Welcome', name: 'LandingPage', component: LandingPage }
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
