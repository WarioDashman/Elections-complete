<script setup lang="ts">
import { onMounted } from 'vue'

const features = [
  {
    icon: 'fa-chart-bar',
    label: 'Partijresultaten',
    desc: 'Bekijk de volledige uitslag van TK2023 per partij en kandidaat.',
    to: '/partylist',
    color: 'var(--primary-text)',
    bg: 'var(--primary-tint)',
  },
  {
    icon: 'fa-scale-balanced',
    label: 'Stemwijzer',
    desc: 'Beantwoord stellingen en ontdek welke partij bij jou past.',
    to: '/stemwijzer',
    color: '#C3A456',
    bg: 'rgba(195,164,86,0.12)',
  },
  {
    icon: 'fa-newspaper',
    label: 'Politiek nieuws',
    desc: 'Blijf op de hoogte van het laatste nieuws uit Den Haag.',
    to: '/nieuws',
    color: '#4B87B5',
    bg: 'rgba(75,135,181,0.12)',
  },
  {
    icon: 'fa-calendar-days',
    label: 'Debattenkalender',
    desc: 'Volg aankomende debatten in de Tweede Kamer live.',
    to: '/debattenkalender',
    color: 'var(--primary-text)',
    bg: 'var(--primary-tint)',
  },
  {
    icon: 'fa-comments',
    label: 'Forums',
    desc: 'Discussieer mee over de politiek van vandaag.',
    to: '/forums',
    color: '#C3A456',
    bg: 'rgba(195,164,86,0.12)',
  },
  {
    icon: 'fa-code-compare',
    label: 'Vergelijken',
    desc: 'Vergelijk partijstandpunten naast elkaar in één overzicht.',
    to: '/compare',
    color: '#4B87B5',
    bg: 'rgba(75,135,181,0.12)',
  },
]

const heroStats = [
  { value: '150', label: 'Kamerzetels' },
  { value: '26', label: 'Partijen TK2023' },
  { value: '78,7%', label: 'Opkomst' },
  { value: '10,5M', label: 'Stemmen uitgebracht' },
]

onMounted(() => {
  const observer = new IntersectionObserver(
    (entries, obs) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('reveal-in')
          obs.unobserve(entry.target)
        }
      })
    },
    { threshold: 0.12 },
  )
  document.querySelectorAll('.reveal').forEach((el) => observer.observe(el))
})
</script>

<template>

  <!-- ═══════════════════════════════════ HERO ═══════════════════════════════════ -->
  <section class="relative min-h-screen flex flex-col justify-center overflow-hidden bg-[var(--primary)]">

    <!-- Blurred parliament photo — very subtle -->
    <div
      class="absolute inset-0 bg-cover bg-center"
      style="background-image: url('https://images.unsplash.com/photo-1589262804704-c5aa9e6def89?w=1600&auto=format&fit=crop&q=60'); opacity: .12;"
    />

    <!-- Gradient vignette so edges stay dark -->
    <div class="absolute inset-0 bg-gradient-to-b from-[#0c1f3a]/60 via-transparent to-[#0c1f3a]/80" />

    <!-- Subtle grid lines -->
    <div
      class="absolute inset-0 pointer-events-none"
      style="background-image: linear-gradient(rgba(255,255,255,.035) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,.035) 1px, transparent 1px); background-size: 72px 72px;"
    />

    <!-- Gold side accent -->
    <div class="absolute left-0 top-[15%] bottom-[15%] w-1 bg-gradient-to-b from-transparent via-[var(--accent)] to-transparent rounded-full" />

    <div class="relative z-10 max-w-6xl mx-auto w-full px-6 pt-20 pb-32">
      <div class="grid grid-cols-1 lg:grid-cols-[1fr_420px] gap-20 items-center">

        <!-- ── Left: headline + CTAs ── -->
        <div class="flex flex-col gap-7">

          <div class="flex items-center gap-3">
            <div class="h-px w-10 bg-[var(--accent)]" />
            <span class="text-[var(--accent)] text-xs font-bold uppercase tracking-[.2em]">Tweede Kamerverkiezingen 2023</span>
          </div>

          <h1 class="text-[clamp(2.6rem,6vw,4.5rem)] font-black text-white leading-[1.06] tracking-tight">
            Politiek<br />
            <span class="text-[var(--accent)]">inzichtelijk</span><br />
            gemaakt.
          </h1>

          <p class="text-white/55 text-lg max-w-lg leading-relaxed">
            Verken verkiezingsresultaten, vergelijk partijen, volg debatten en ontdek welke partij bij jou past — alles op één platform.
          </p>

          <div class="flex flex-wrap gap-3 mt-1">
            <RouterLink
              to="/partylist"
              class="inline-flex items-center gap-2 px-6 py-3 bg-[var(--accent)] text-[#0c1f3a] font-bold rounded-xl no-underline text-sm hover:bg-[#d4b96a] transition-all hover:-translate-y-0.5 hover:shadow-xl hover:shadow-[var(--accent)]/25"
            >
              Bekijk partijen <i class="fas fa-arrow-right text-xs" />
            </RouterLink>
            <RouterLink
              to="/stemwijzer"
              class="inline-flex items-center gap-2 px-6 py-3 bg-white/8 text-white font-semibold rounded-xl no-underline text-sm border border-white/15 hover:bg-white/15 transition-all"
            >
              Doe de stemwijzer
            </RouterLink>
          </div>

        </div>

        <!-- ── Right: floating stat tiles ── -->
        <div class="hidden lg:grid grid-cols-2 gap-4">
          <div
            v-for="(stat, i) in heroStats"
            :key="stat.label"
            class="rounded-2xl border backdrop-blur-sm p-6"
            :class="[
              i === 1 ? 'mt-6' : '',
              i % 3 === 0 ? 'bg-white/5 border-white/10' :
              i % 3 === 1 ? 'bg-[var(--accent)]/10 border-[var(--accent)]/25' :
                            'bg-[var(--accent-secondary)]/10 border-[var(--accent-secondary)]/25'
            ]"
          >
            <p
              class="text-3xl font-black"
              :class="i % 3 === 0 ? 'text-white' : i % 3 === 1 ? 'text-[var(--accent)]' : 'text-[var(--accent-secondary)]'"
            >
              {{ stat.value }}
            </p>
            <p class="text-white/40 text-xs uppercase tracking-wider mt-1">{{ stat.label }}</p>
          </div>
        </div>

      </div>
    </div>

    <!-- Scroll cue -->
    <div class="absolute bottom-8 left-1/2 -translate-x-1/2 flex flex-col items-center gap-2 text-white/25 text-[10px] tracking-[.2em] uppercase">
      <span>Scroll</span>
      <div class="w-px h-7 bg-gradient-to-b from-white/30 to-transparent" />
    </div>
  </section>


  <!-- ═══════════════════════════════ FEATURES GRID ═══════════════════════════════ -->
  <section class="bg-[var(--surface)] py-24 px-6">
    <div class="max-w-6xl mx-auto">

      <div class="reveal mb-14">
        <div class="flex items-center gap-3 mb-4">
          <div class="h-px w-8 bg-[var(--accent)]" />
          <span class="text-[var(--accent)] text-xs font-bold uppercase tracking-[.18em]">Wat kun je doen?</span>
        </div>
        <h2 class="text-4xl font-black text-[var(--color-heading)] leading-tight max-md:text-3xl">
          Alles over de Nederlandse politiek<br class="max-md:hidden" />
          <span class="text-[var(--primary-text)]"> op één plek.</span>
        </h2>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
        <RouterLink
          v-for="(f, i) in features"
          :key="f.to"
          :to="f.to"
          class="reveal group relative bg-[var(--surface-card)] rounded-2xl p-7 border border-[var(--color-border)] shadow-sm hover:shadow-xl hover:-translate-y-1.5 transition-all duration-300 no-underline overflow-hidden cursor-pointer"
          :style="{ '--delay': `${i * 75}ms` }"
        >
          <!-- Top accent bar -->
          <div
            class="absolute top-0 left-0 right-0 h-[3px] rounded-t-2xl scale-x-0 group-hover:scale-x-100 transition-transform duration-300 origin-left"
            :style="{ backgroundColor: f.color }"
          />
          <!-- Left edge on hover -->
          <div
            class="absolute top-0 left-0 bottom-0 w-0 group-hover:w-[3px] transition-all duration-300 rounded-l-2xl"
            :style="{ backgroundColor: f.color }"
          />

          <div
            class="w-11 h-11 rounded-xl flex items-center justify-center mb-5 transition-colors duration-300"
            :style="{ backgroundColor: f.bg }"
          >
            <i :class="`fas ${f.icon} text-base`" :style="{ color: f.color }" />
          </div>

          <h3 class="text-sm font-bold text-[var(--color-heading)] mb-2 group-hover:text-[var(--primary-text)] transition-colors">
            {{ f.label }}
          </h3>
          <p class="text-sm text-[var(--color-text-muted)] leading-relaxed">{{ f.desc }}</p>

          <div class="absolute bottom-5 right-5 opacity-0 group-hover:opacity-100 transition-all duration-300 translate-x-1 group-hover:translate-x-0">
            <i class="fas fa-arrow-right text-xs" :style="{ color: f.color }" />
          </div>
        </RouterLink>
      </div>
    </div>
  </section>


  <!-- ═══════════════════════════════ ABOUT STRIP ═══════════════════════════════ -->
  <section class="relative py-24 px-6 overflow-hidden bg-[var(--primary)]">

    <!-- Background texture -->
    <div
      class="absolute inset-0 bg-cover bg-center"
      style="background-image: url('https://images.unsplash.com/photo-1541872703-74c5e44368f9?w=1600&auto=format&fit=crop&q=50'); opacity: .08;"
    />
    <div class="absolute inset-0 bg-gradient-to-r from-[var(--primary)] via-[var(--primary)]/80 to-[var(--primary)]" />

    <div class="relative z-10 max-w-6xl mx-auto grid grid-cols-1 lg:grid-cols-2 gap-16 items-center">

      <!-- Left: text -->
      <div class="reveal">
        <div class="flex items-center gap-3 mb-5">
          <div class="h-px w-8 bg-[var(--accent)]" />
          <span class="text-[var(--accent)] text-xs font-bold uppercase tracking-[.18em]">Over dit platform</span>
        </div>
        <h2 class="text-4xl font-black text-white leading-tight mb-6 max-md:text-3xl">
          Transparantie begint met<br />
          <span class="text-[var(--accent)]">toegankelijke data.</span>
        </h2>
        <p class="text-white/55 text-base leading-relaxed mb-8">
          Dit platform maakt officiële verkiezingsdata, parlementaire activiteit en politieke standpunten toegankelijk voor iedereen. Van stemresultaten per kandidaat tot live debatkalenders — volledig gratis en open.
        </p>
        <RouterLink
          to="/partylist"
          class="inline-flex items-center gap-2 px-5 py-2.5 bg-[var(--accent)] text-[#0c1f3a] font-bold rounded-xl no-underline text-sm hover:bg-[#d4b96a] transition-all"
        >
          Verken de data <i class="fas fa-arrow-right text-xs" />
        </RouterLink>
      </div>

      <!-- Right: mini stat grid -->
      <div class="reveal grid grid-cols-2 gap-4">
        <div
          v-for="stat in [
            { n: 'TK2023', sub: 'Meest recente verkiezing' },
            { n: '1.000+', sub: 'Kandidaten in de database' },
            { n: 'Live', sub: 'Parlementaire data via Tweede Kamer OData API' },
            { n: 'Open', sub: 'Data & bronnen volledig transparant' },
          ]"
          :key="stat.sub"
          class="bg-white/5 border border-white/10 rounded-2xl p-5 hover:bg-white/8 transition-colors"
        >
          <p class="text-2xl font-black text-[var(--accent)] mb-1">{{ stat.n }}</p>
          <p class="text-white/40 text-xs leading-snug">{{ stat.sub }}</p>
        </div>
      </div>

    </div>
  </section>

</template>

<style scoped>
.reveal {
  opacity: 0;
  transform: translateY(26px);
  transition: opacity 0.65s ease, transform 0.65s ease;
  transition-delay: var(--delay, 0ms);
}
.reveal-in {
  opacity: 1;
  transform: translateY(0);
}
</style>
