<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router';

const router = useRouter();
const goToLogin = () => router.push('/login');
const goToRegister = () => router.push('/register');
const goToHome = () => router.push('/');



</script>

<template>
  <div class="navbar">
    <div class="left-section">
      <div class="nav-links">
        <RouterLink to="/"><button @click="goToHome"></button>
          Home
        </RouterLink>
        <RouterLink to="/login"><button @click="goToLogin"></button>
          Login
        </RouterLink>
        <RouterLink to="/register"><button @click="goToRegister"></button>
          Register
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-surface);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.12);
  margin-bottom: 1rem;
}

.nav-links {
  display: flex;
  gap: 2px;
}

.nav-links a {
  text-decoration: none;
  color: #000;
  font-size: 18px;
  padding: 6px 12px;
  border-radius: 1rem;
  transition: all 0.2s ease;
}

.nav-links a:hover {
  color: var(--color-text-alt);
  background-color: var(--color-primary-hover);
}

</style>
