<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router'

const router = useRouter();
const goToLogin = () => router.push('/login');
const goToCompare = () => router.push('/compare');
const goToHome = () => router.push('/');

</script>

<template>
<div class="footer">
  <div class="footer-midden">
    <div class="footer-row1">
      <h1>Home</h1>
      <RouterLink to="/"><button @click="goToHome"></button>
        Home
      </RouterLink>
    </div>

    <div class="footer-row2">
      <h1>Resultaten</h1>
      <RouterLink to="/compare"><button @click="goToCompare"></button>
        Compare
      </RouterLink>
    </div>

    <div class="footer-row3">
      <h1>Contact</h1>
      <RouterLink to="/login"><button @click="goToLogin"></button>
        Login
      </RouterLink>
    </div>
  </div>
</div>
</template>

<style scoped>
body {
  height: 10rem;
}

.footer {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 3rem;
    background-color: #15365f;
}

.footer-midden {
  display: flex;
  flex-direction: row;
  gap: 6rem;
}

h1 {
  color: #fff;
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.footer-row1, .footer-row2, .footer-row3 {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}


.footer-midden a {
  text-decoration: none;
  color: #fff;
  font-size: 18px;
  padding: 6px 12px;
  border-radius: 1rem;
  transition: all 0.2s ease;
}

.footer-midden a:hover {
  color: var(--color-text-alt);
  background-color: var(--color-primary-hover);
}

@media (max-width: 600px) {
  .footer-midden {
    gap: 1rem;
  }

  .footer-midden a {
    font-size: 14px;
    padding: 4px 8px;
  }
}

</style>
