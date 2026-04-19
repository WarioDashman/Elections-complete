import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import LoginPage from "../src/Pages/LoginPage.vue";
import RegisterPage from '../src/Pages/RegisterPage.vue'
import HomePage from '../src/Pages/HomePage.vue'

const routes = [
  { path: '/', name: 'Home', component: HomePage },
  { path: '/login', name: 'LoginPage', component: LoginPage },
  { path: '/register', name: 'RegisterPage', component: RegisterPage },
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
