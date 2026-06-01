<script setup lang="ts">
import { onMounted } from 'vue'

const features = [
  { icon: 'fa-chart-bar',      label: 'Partijresultaten',  desc: 'Volledige uitslag TK2023 per partij en kandidaat.',     to: '/partylist',        accent: 'var(--accent)' },
  { icon: 'fa-scale-balanced', label: 'Stemwijzer',        desc: 'Ontdek welke partij het beste bij jou past.',           to: '/stemwijzer',       accent: 'var(--accent-secondary)' },
  { icon: 'fa-newspaper',      label: 'Politiek nieuws',   desc: 'Laatste nieuws uit Den Haag, dagelijks bijgewerkt.',    to: '/nieuws',           accent: 'var(--accent)' },
  { icon: 'fa-calendar-days',  label: 'Debattenkalender',  desc: 'Volg aankomende debatten in de Tweede Kamer.',          to: '/debattenkalender', accent: 'var(--accent-secondary)' },
  { icon: 'fa-comments',       label: 'Forums',            desc: 'Discussieer mee over de politiek van vandaag.',         to: '/forums',           accent: 'var(--accent)' },
  { icon: 'fa-code-compare',   label: 'Vergelijken',       desc: 'Vergelijk partijstandpunten naast elkaar.',             to: '/compare',          accent: 'var(--accent-secondary)' },
]

const stats = [
  { n: '150',   l: 'Zetels',   color: 'var(--accent)' },
  { n: '78,7%', l: 'Opkomst',  color: 'var(--accent-secondary)' },
  { n: '10,5M', l: 'Stemmen',  color: 'var(--accent)' },
]

onMounted(() => {
  const obs = new IntersectionObserver((entries, o) => {
    entries.forEach(e => { if (e.isIntersecting) { e.target.classList.add('reveal-in'); o.unobserve(e.target) } })
  }, { threshold: 0.12 })
  document.querySelectorAll('.reveal').forEach(el => obs.observe(el))
})
</script>

<template>

  <!-- HERO -->
  <section class="min-h-screen flex flex-col items-center justify-center px-6 text-center relative overflow-hidden">

    <!-- Background image -->
    <div
      class="absolute inset-0 bg-cover bg-center bg-no-repeat"
      style="background-image: url('https://images.unsplash.com/photo-1648811693680-1c62731c7ad1?auto=format&fit=crop&w=1920&q=80')"
    />
    <!-- Dark navy overlay -->
    <div class="absolute inset-0 bg-[var(--primary)]/85" />
    <!-- Subtle diagonal pattern on top -->
    <div class="absolute inset-0 pointer-events-none"
      style="background-image: repeating-linear-gradient(135deg, rgba(255,255,255,0.02) 0px, rgba(255,255,255,0.02) 1px, transparent 1px, transparent 60px)" />

    <!-- Gold top accent line -->
    <div class="absolute top-0 left-0 right-0 h-[3px] bg-gradient-to-r from-transparent via-[var(--accent)] to-transparent" />

    <!-- Glow blobs -->
    <div class="absolute top-1/4 left-1/4 w-[500px] h-[500px] rounded-full bg-[var(--accent)]/[0.05] blur-3xl pointer-events-none" />
    <div class="absolute top-1/3 right-1/4 w-[400px] h-[400px] rounded-full bg-[var(--accent-secondary)]/[0.06] blur-3xl pointer-events-none" />

    <div class="relative max-w-2xl mx-auto flex flex-col items-center gap-8">

      <!-- Label -->
      <div class="flex items-center gap-3 text-[var(--accent)] text-sm uppercase tracking-[.25em] font-bold">
        <div class="w-8 h-px bg-[var(--accent)]" />
        Tweede Kamerverkiezingen 2023
        <div class="w-8 h-px bg-[var(--accent)]" />
      </div>

      <h1 class="text-[clamp(3rem,6vw,5rem)] font-black text-white leading-[1.0] tracking-tight">
        Politiek<br/>
        <span class="text-[var(--accent)]">inzichtelijk</span><br/>
        gemaakt.
      </h1>

      <p class="text-white/60 text-xl leading-relaxed max-w-lg">
        Officiële verkiezingsdata, partijstandpunten en parlementaire activiteit — helder en toegankelijk voor iedereen.
      </p>

      <div class="flex gap-4 mt-2">
        <RouterLink to="/partylist"
          class="px-7 py-3.5 bg-[var(--accent)] text-[#0c1f3a] font-bold text-base rounded-full no-underline hover:bg-[var(--accent-light)] transition-colors shadow-lg shadow-[var(--accent)]/20">
          Bekijk partijen
        </RouterLink>
        <RouterLink to="/stemwijzer"
          class="px-7 py-3.5 border-2 border-[var(--accent-secondary)] text-[var(--accent-secondary)] font-semibold text-base rounded-full no-underline hover:bg-[var(--accent-secondary)] hover:text-white transition-colors">
          Doe de stemwijzer
        </RouterLink>
      </div>

      <!-- Stats -->
      <div class="flex items-center gap-10 mt-4 pt-8 border-t border-white/10 w-full justify-center">
        <div v-for="s in stats" :key="s.l" class="text-center">
          <p class="text-3xl font-black" :style="{ color: s.color }">{{ s.n }}</p>
          <p class="text-sm text-white/40 uppercase tracking-wider mt-0.5">{{ s.l }}</p>
        </div>
      </div>
    </div>

    <div class="absolute bottom-8 flex flex-col items-center gap-2 text-[var(--accent)]/40 text-[10px] tracking-[.2em] uppercase">
      <span>Scroll</span>
      <div class="w-px h-8 bg-gradient-to-b from-[var(--accent)]/40 to-transparent" />
    </div>
  </section>

  <!-- FEATURES -->
  <section class="bg-[var(--color-background-soft)] py-24 px-6 relative">

    <div class="absolute top-0 left-0 right-0 h-[2px] bg-gradient-to-r from-transparent via-[var(--accent)]/40 to-transparent" />

    <div class="max-w-4xl mx-auto">

      <div class="reveal text-center mb-16">
        <span class="inline-block mb-3 px-3 py-1 rounded-full text-sm font-bold uppercase tracking-widest bg-[var(--accent)]/10 text-[var(--accent)]">
          Wat kun je doen?
        </span>
        <h2 class="text-4xl font-black text-[var(--color-heading)] mb-3">Alles op één plek.</h2>
        <p class="text-[var(--color-text-muted)] text-lg">Van stemresultaten tot live debatkalenders.</p>
      </div>

      <div class="reveal grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        <RouterLink
          v-for="f in features" :key="f.to" :to="f.to"
          class="bg-[var(--surface-card)] rounded-2xl p-6 flex flex-col gap-4 no-underline group border border-[var(--color-border)] hover:shadow-lg transition-all"
          :style="{ borderTopWidth: '2px', borderTopColor: f.accent }"
        >
          <div class="w-9 h-9 rounded-full flex items-center justify-center"
            :style="{ backgroundColor: f.accent + '18', color: f.accent }">
            <i :class="`fas ${f.icon} text-xs`" />
          </div>
          <div>
            <p class="text-base font-bold text-[var(--color-heading)] mb-1.5">{{ f.label }}</p>
            <p class="text-sm text-[var(--color-text-muted)] leading-relaxed">{{ f.desc }}</p>
          </div>
        </RouterLink>
      </div>
    </div>
  </section>

  <!-- BOTTOM CTA -->
  <section class="bg-[var(--primary)] py-20 px-6 text-center relative overflow-hidden"
    style="background-image: repeating-linear-gradient(135deg, rgba(255,255,255,0.025) 0px, rgba(255,255,255,0.025) 1px, transparent 1px, transparent 60px)">

    <div class="absolute top-0 left-1/2 -translate-x-1/2 w-24 h-[3px] bg-[var(--accent)] rounded-full" />
    <div class="absolute inset-0 bg-[var(--accent)]/[0.03] pointer-events-none" />

    <div class="relative max-w-xl mx-auto">
      <div class="inline-flex items-center gap-2 mb-5">
        <div class="w-4 h-px bg-[var(--accent)]" />
        <span class="text-[var(--accent)] text-sm font-bold uppercase tracking-[.2em]">Open platform</span>
        <div class="w-4 h-px bg-[var(--accent)]" />
      </div>
      <h3 class="text-3xl font-black text-white mb-4 leading-tight">
        Transparantie begint met<br/><span class="text-[var(--accent)]">toegankelijke data.</span>
      </h3>
      <p class="text-white/50 text-base mb-8 leading-relaxed">
        Officiële verkiezingsdata volledig gratis beschikbaar. Geen account nodig.
      </p>
      <div class="flex gap-3 justify-center">
        <RouterLink to="/partylist"
          class="inline-flex items-center gap-2 px-7 py-3 bg-[var(--accent)] text-[#0c1f3a] font-bold text-base rounded-full no-underline hover:bg-[var(--accent-light)] transition-colors shadow-lg shadow-[var(--accent)]/20">
          Verken de data <i class="fas fa-arrow-right text-sm" />
        </RouterLink>
        <RouterLink to="/zetelverdeling"
          class="inline-flex items-center gap-2 px-7 py-3 border-2 border-[var(--accent-secondary)] text-[var(--accent-secondary)] font-semibold text-base rounded-full no-underline hover:bg-[var(--accent-secondary)] hover:text-white transition-colors">
          Zetelverdeling
        </RouterLink>
      </div>
    </div>
  </section>

</template>
