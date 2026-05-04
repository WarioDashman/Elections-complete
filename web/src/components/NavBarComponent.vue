<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router';
import { useAuthStore } from '../stores/authStore';
import { logout } from '../services/accountService';

const router = useRouter();
const goToLogin = () => router.push('/login');
const goToHome = () => router.push('/');
const goToCompare = () => router.push('/compare');
const authStore = useAuthStore();

async function handleLogout() {
  await logout();
  authStore.clearAccount();
  router.push('/login');
}
</script>

<template>
  <div class="flex items-center justify-end mb-4 px-6 py-4 bg-[#15365F] border-b border-white">
    <div class="flex items-center gap-16">
      <RouterLink
        to="/"
        class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
      >
        Home
      </RouterLink>
        <RouterLink to="/compare"><button @click="goToCompare"></button>
          Compare
        </RouterLink>
      <RouterLink
        to="/forums"
        class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
      >
        Forums
      </RouterLink>

      <template v-if="authStore.isLoggedIn">
        <span class="text-white text-lg">Hi, {{ authStore.account?.name }}</span>
        <button
          @click="handleLogout"
          class="bg-transparent border border-white text-white text-lg px-3 py-1.5 rounded-2xl cursor-pointer transition-all duration-200 hover:bg-[var(--color-primary-hover)] hover:text-[var(--color-text-alt)]"
        >
          Logout
        </button>
      </template>

      <template v-else>
        <RouterLink
          to="/login"
          class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
        >
          Login
        </RouterLink>
        <RouterLink
          to="/register"
          class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
        >
          Register
        </RouterLink>
      </template>
    </div>
  </div>
</template>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-bottom: 1rem;
  padding: 1rem;
  background-color: #15365F;
  border-bottom: 1px solid #ffff;
}

.nav-links {
  display: flex;
  gap: 6rem;
}

.nav-links a {
  text-decoration: none;
  color: #fff;
  font-size: 18px;
  padding: 6px 12px;
  border-radius: 1rem;
  transition: all 0.2s ease;
}

.nav-links a:hover {
  color: var(--color-text-alt);
  background-color: var(--color-primary-hover);
}

@media (max-width: 600px) {
  .navbar {
    justify-content: center;
    gap: 1rem;
  }

  .nav-links {
    gap: 1rem;
  }

  .nav-links a {
    font-size: 14px;
    padding: 4px 8px;
  }
}

</style>
