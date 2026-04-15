<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router';

const router = useRouter();
const goToLogin = () => router.push('/login');
const goToRegister = () => router.push('/register');
const goToHome = () => router.push('/');

</script>

<template>
  <div class="footer">
    <div class="left-section">
      <div class="footer-links">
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
.footer {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  background-color: #15365F;
}

.footer-links {
  display: flex;
  gap: 2px;
}

.footer-links a {
  text-decoration: none;
  color: #000;
  font-size: 18px;
  padding: 6px 12px;
  border-radius: 1rem;
  transition: all 0.2s ease;
}

.footer-links a:hover {
  color: var(--color-text-alt);
  background-color: var(--color-primary-hover);
}

@media (max-width: 600px) {
  .footer {
    justify-content: center;
    gap: 1rem;
  }

  .footer-links {
    gap: 1rem;
  }

  .footer-links a {
    font-size: 14px;
    padding: 4px 8px;
  }
}

</style>
