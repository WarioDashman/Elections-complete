<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router'

const router = useRouter()
const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToHome = () => router.push('/')
const goToPartymenu = () => router.push('/parties')
</script>

<template>
  <div class="footer">
    <div class="left-section">
      <div class="footer-links">
        <RouterLink to="/"
          ><button @click="goToHome"></button>
          Home
        </RouterLink>
        <RouterLink to="/parties"
          ><button @click="goToPartymenu"></button>
          Parties
        </RouterLink>
        <RouterLink to="/login"
          ><button @click="goToLogin"></button>
          Login
        </RouterLink>
        <RouterLink to="/register"
          ><button @click="goToRegister"></button>
          Register
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<style scoped>
.footer {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  background-color: #15365f;
}

.footer-links {
    display: flex;
    gap: 2px;
}

.footer-links a {
    text-decoration: none;
    color: #ffffff;
    font-size: 18px;
    padding: 6px 12px;
    border-radius: 1rem;
    transition: all 0.2s ease;
}

.footer-links a:hover {
    color: var(--color-text-alt);
    background-color: var(--color-primary-hover);
}
</style>
