<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router';
import { useAuthStore } from '@/stores/authStore';
import { logout } from '@/services/accountService';

const router = useRouter();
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

      <RouterLink
        to="/partylist"
        class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
      >
        Parties
      </RouterLink>

      <RouterLink
        to="/forums"
        class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
      >
        Forums
      </RouterLink>

      <RouterLink
        to="/stemwijzer"
        class="text-white text-lg px-3 py-1.5 rounded-2xl no-underline transition-all duration-200 hover:text-[var(--color-text-alt)] hover:bg-[var(--color-primary-hover)]"
      >
        Stemwijzer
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
