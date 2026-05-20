<template>
  <footer class="bg-[#0d2240] text-white px-6 py-10 mt-auto">
    <div class="max-w-6xl mx-auto flex flex-col md:flex-row items-start justify-between gap-8">

      <!-- Brand -->
      <div class="flex flex-col gap-2">
        <span class="text-white font-bold text-lg tracking-wide">Democratie?</span>
        <p class="text-blue-300 text-xs max-w-[220px] leading-relaxed">
          Verkiezingsdata inzichtelijk voor iedereen. Bekijk resultaten, vergelijk partijen en gebruik de stemwijzer.
        </p>
      </div>

      <!-- Nav links -->
      <div class="flex flex-col gap-1.5">
        <p class="text-blue-400 text-xs font-semibold uppercase tracking-widest mb-1">Navigatie</p>
        <div class="grid grid-cols-2 gap-x-8 gap-y-1.5">
          <RouterLink
            v-for="link in [
              { to: '/', label: 'Home' },
              { to: '/partylist', label: 'Partijen' },
              { to: '/compare', label: 'Vergelijken' },
              { to: '/stemwijzer', label: 'Stemwijzer' },
              { to: '/partijprogramma', label: 'Programma\'s' },
              { to: '/debattenkalender', label: 'Debatten' },
              { to: '/peilingen', label: 'Peilingen' },
              { to: '/nieuws', label: 'Nieuws' },
              { to: '/forums', label: 'Forums' },
              { to: '/democratie', label: 'Over democratie' },
            ]"
            :key="link.to"
            :to="link.to"
            class="text-sm text-white/60 hover:text-white no-underline transition-colors duration-150 w-fit"
          >
            {{ link.label }}
          </RouterLink>
        </div>
      </div>

      <!-- Account links -->
      <div class="flex flex-col gap-1.5">
        <p class="text-blue-400 text-xs font-semibold uppercase tracking-widest mb-1">Account</p>
        <RouterLink
          to="/login"
          class="text-sm text-white/60 hover:text-white no-underline transition-colors duration-150 w-fit"
        >
          Inloggen
        </RouterLink>
        <RouterLink
          to="/register"
          class="text-sm text-white/60 hover:text-white no-underline transition-colors duration-150 w-fit"
        >
          Registreren
        </RouterLink>
      </div>

    </div>

    <!-- Bottom bar -->
    <div class="max-w-6xl mx-auto mt-8 pt-6 border-t border-white/10 flex items-center justify-between flex-wrap gap-2">
      <p class="text-white/30 text-xs">© {{ new Date().getFullYear() }} Democratie? — Schoolproject</p>
      <p class="text-white/20 text-xs">Tweede Kamerverkiezingen 2023 &amp; 2021</p>
    </div>
  </footer>
</template>
