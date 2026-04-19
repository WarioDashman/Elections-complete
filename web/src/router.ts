import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import LoginPage from "./pages/LoginPage.vue";
import RegisterPage from "./pages/RegisterPage.vue";
import HomePage from "./pages/HomePage.vue";
import MapPage from "./pages/MapPage.vue";


const routes = [
  { path: '/', name: 'Home', component: HomePage },
  { path: '/login', name: 'LoginPage', component: LoginPage },
  { path: '/register', name: 'RegisterPage', component: RegisterPage },
  { path: '/map', name: 'MapPage', component: MapPage },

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
