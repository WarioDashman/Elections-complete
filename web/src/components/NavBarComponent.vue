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
  padding-right: 1rem;
  background: var(--color-surface);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.12);
  margin-bottom: 1rem;
}

.left-section {
  display: flex;
  align-items: center;
}

.logo {
  max-height: 4rem;
  width: auto;
  cursor: pointer;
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

.nav-actions {
  display: flex;
  gap: 12px;
}

.login {
  background: #3f43ff;
  color: #fff;
  border: none;
  border-radius: 20px;
  padding: 8px 24px;
  font-size: 16px;
  cursor: pointer;
}
.register {
  background: #fff;
  color: #000;
  border: none;
  border-radius: 20px;
  padding: 8px 24px;
  font-size: 16px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  cursor: pointer;
}
</style>
