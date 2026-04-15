import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import LoginPage from "./LoginPage.vue";
import RegisterPage from "./RegisterPage.vue";
import HomePage from "./HomePage.vue";
import ComparePage from "./ComparePage.vue";

const routes = [
  { path: '/', name: 'Home', component: HomePage },
  { path: '/login', name: 'LoginPage', component: LoginPage },
  { path: '/register', name: 'RegisterPage', component: RegisterPage },
  { path: '/compare', name: 'ComparePage', component: ComparePage },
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
