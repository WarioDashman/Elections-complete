<template>
  <footer class="bg-[var(--primary-deep)] text-white px-6 py-5 mt-auto">
    <div class="max-w-6xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-4">

      <!-- Brand + copyright -->
      <div class="flex items-center gap-3">
        <span class="text-white font-bold text-sm tracking-wide">Democratie?</span>
        <span class="text-white/20 text-xs hidden sm:inline">|</span>
        <p class="text-white/30 text-xs">© {{ new Date().getFullYear() }} — Schoolproject</p>
      </div>

      <!-- Nav links -->
      <div class="flex flex-wrap items-center justify-center gap-x-5 gap-y-1">
        <RouterLink
          v-for="link in [
            { to: '/', label: 'Home' },
            { to: '/partylist', label: 'Partijen' },
            { to: '/compare', label: 'Vergelijken' },
            { to: '/stemwijzer', label: 'Stemwijzer' },
            { to: '/forums', label: 'Forums' },
            { to: '/nieuws', label: 'Nieuws' },
          ]"
          :key="link.to"
          :to="link.to"
          class="text-xs text-white/50 hover:text-white no-underline transition-colors duration-150"
        >
          {{ link.label }}
        </RouterLink>
      </div>

    </div>
  </footer>
</template>
