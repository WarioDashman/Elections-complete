<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '../services/accountService';
import { useAuthStore } from '../stores/authStore';

const router = useRouter();
const authStore = useAuthStore();

const name = ref('');
const email = ref('');
const password = ref('');
const confirmPassword = ref('');
const errorMessage = ref('');
const isLoading = ref(false);

async function handleRegister() {
  errorMessage.value = '';

  if (password.value !== confirmPassword.value) {
    errorMessage.value = 'Wachtwoorden komen niet overeen.';
    return;
  }

  isLoading.value = true;
  try {
    const account = await register(name.value, email.value, password.value);
    authStore.setAccount(account);
    router.push('/');
  } catch {
    errorMessage.value = 'Registratie mislukt. Dit e-mailadres is mogelijk al in gebruik.';
  } finally {
    isLoading.value = false;
  }
}
</script>

<template>
  <div class="min-h-[calc(100svh-3.5rem)] flex flex-col md:flex-row">

    <!-- Left panel -->
    <div class="hidden md:flex flex-col bg-[var(--primary)] w-[52%] shrink-0 relative overflow-hidden px-14 py-14">

      <!-- Background rings -->
      <div class="absolute -top-32 -right-32 w-[480px] h-[480px] rounded-full border border-white/5"></div>
      <div class="absolute -top-20 -right-20 w-[340px] h-[340px] rounded-full border border-white/5"></div>
      <div class="absolute -bottom-40 -left-40 w-[520px] h-[520px] rounded-full border border-white/5"></div>

      <!-- Center content -->
      <div class="flex-1 flex flex-col justify-center gap-8 relative z-10 mt-12">
        <div class="flex flex-col gap-4">
          <p class="text-[var(--accent)] text-xs font-bold uppercase tracking-[0.2em]">Gratis account</p>
          <h2 class="text-white text-4xl font-bold leading-snug">
            Doe mee aan<br />het politieke<br />gesprek.
          </h2>
          <p class="text-white/40 text-sm leading-relaxed max-w-xs">
            Maak een gratis account aan en volg partijen, reageer op forums en ontdek jouw politieke match.
          </p>
        </div>

        <ul class="flex flex-col gap-3">
          <li v-for="item in ['Gratis & snel aangemeld', 'Stemwijzer & vergelijkingen', 'Reageer op forums']"
              :key="item"
              class="flex items-center gap-3 text-sm text-white/60">
            <span class="w-1.5 h-1.5 rounded-full bg-[var(--accent)] shrink-0"></span>
            {{ item }}
          </li>
        </ul>
      </div>

      <p class="text-white/20 text-xs relative z-10">© {{ new Date().getFullYear() }} — Schoolproject</p>
    </div>

    <!-- Right panel -->
    <div class="flex-1 flex flex-col items-center justify-center bg-[var(--surface-card)] px-8 py-12">
      <div class="w-full max-w-xs flex flex-col gap-7">

        <div>
          <h1 class="text-2xl font-bold text-[var(--color-heading)]">Account aanmaken</h1>
          <p class="text-[var(--color-text-muted)] text-sm mt-1">Vul je gegevens in om te beginnen</p>
        </div>

        <form @submit.prevent="handleRegister" class="flex flex-col gap-4">

          <div class="flex flex-col gap-1.5">
            <label for="name" class="text-xs font-semibold text-[var(--color-text-muted)] uppercase tracking-wider">Naam</label>
            <input
              id="name"
              v-model="name"
              type="text"
              required
              placeholder="Jouw naam"
              class="w-full border-0 border-b-2 border-[var(--input-border)] py-2.5 text-sm text-[var(--color-heading)] placeholder:text-[var(--color-text-muted)] bg-transparent focus:outline-none focus:border-[var(--accent)] transition-colors"
            />
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="email" class="text-xs font-semibold text-[var(--color-text-muted)] uppercase tracking-wider">E-mailadres</label>
            <input
              id="email"
              v-model="email"
              type="email"
              required
              placeholder="jouw@email.nl"
              class="w-full border-0 border-b-2 border-[var(--input-border)] py-2.5 text-sm text-[var(--color-heading)] placeholder:text-[var(--color-text-muted)] bg-transparent focus:outline-none focus:border-[var(--accent)] transition-colors"
            />
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="password" class="text-xs font-semibold text-[var(--color-text-muted)] uppercase tracking-wider">Wachtwoord</label>
            <input
              id="password"
              v-model="password"
              type="password"
              required
              placeholder="••••••••"
              class="w-full border-0 border-b-2 border-[var(--input-border)] py-2.5 text-sm text-[var(--color-heading)] placeholder:text-[var(--color-text-muted)] bg-transparent focus:outline-none focus:border-[var(--accent)] transition-colors"
            />
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="confirmPassword" class="text-xs font-semibold text-[var(--color-text-muted)] uppercase tracking-wider">Wachtwoord bevestigen</label>
            <input
              id="confirmPassword"
              v-model="confirmPassword"
              type="password"
              required
              placeholder="••••••••"
              class="w-full border-0 border-b-2 border-[var(--input-border)] py-2.5 text-sm text-[var(--color-heading)] placeholder:text-[var(--color-text-muted)] bg-transparent focus:outline-none focus:border-[var(--accent)] transition-colors"
            />
          </div>

          <div v-if="errorMessage" class="flex items-center gap-2 text-[var(--color-danger-text)] text-xs bg-[var(--danger-bg-hover)] border border-[var(--danger-border)] rounded-lg px-3 py-2">
            <i class="fas fa-circle-exclamation shrink-0"></i>
            {{ errorMessage }}
          </div>

          <button
            type="submit"
            :disabled="isLoading"
            class="w-full bg-[var(--primary)] text-white font-semibold py-3 rounded-xl hover:bg-[var(--primary-hover)] active:scale-[0.99] transition-all disabled:opacity-50 disabled:cursor-not-allowed text-sm mt-1"
          >
            {{ isLoading ? 'Account aanmaken…' : 'Registreren →' }}
          </button>

        </form>

        <p class="text-center text-sm text-[var(--color-text-muted)]">
          Al een account?
          <RouterLink to="/login" class="text-[var(--primary-text)] font-semibold hover:text-[var(--accent)] transition-colors">Log hier in</RouterLink>
        </p>

      </div>
    </div>

  </div>
</template>
