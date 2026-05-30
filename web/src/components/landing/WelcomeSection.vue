<script setup lang="ts">
import { onMounted } from 'vue'

const features = [
  { icon: 'fa-chart-bar',        label: 'Partijresultaten',   desc: 'Volledige uitslag TK2023 per partij en kandidaat.',      to: '/partylist' },
  { icon: 'fa-scale-balanced',   label: 'Stemwijzer',         desc: 'Ontdek welke partij het beste bij jou past.',            to: '/stemwijzer' },
  { icon: 'fa-newspaper',        label: 'Politiek nieuws',    desc: 'Laatste nieuws uit Den Haag, dagelijks bijgewerkt.',     to: '/nieuws' },
  { icon: 'fa-calendar-days',    label: 'Debattenkalender',   desc: 'Volg aankomende debatten in de Tweede Kamer.',           to: '/debattenkalender' },
  { icon: 'fa-comments',         label: 'Forums',             desc: 'Discussieer mee over de politiek van vandaag.',          to: '/forums' },
  { icon: 'fa-code-compare',     label: 'Vergelijken',        desc: 'Vergelijk partijstandpunten naast elkaar.',              to: '/compare' },
]

onMounted(() => {
  const obs = new IntersectionObserver((entries, o) => {
    entries.forEach(e => { if (e.isIntersecting) { e.target.classList.add('reveal-in'); o.unobserve(e.target) } })
  }, { threshold: 0.12 })
  document.querySelectorAll('.reveal').forEach(el => obs.observe(el))
})
</script>

<template>

  <!-- HERO: centered, minimal -->
  <section class="bg-[var(--surface)] min-h-screen flex flex-col items-center justify-center px-6 text-center relative">

    <!-- Subtle top accent line -->
    <div class="absolute top-0 left-1/2 -translate-x-1/2 w-px h-16 bg-gradient-to-b from-transparent to-[var(--primary-text)]/30" />

    <div class="max-w-2xl mx-auto flex flex-col items-center gap-8">

      <div class="flex items-center gap-3 text-[var(--color-text-muted)] text-xs uppercase tracking-[.25em] font-semibold">
        <div class="w-6 h-px bg-[var(--color-text-muted)]/40" />
        Tweede Kamerverkiezingen 2023
        <div class="w-6 h-px bg-[var(--color-text-muted)]/40" />
      </div>

      <h1 class="text-[clamp(3rem,6vw,5rem)] font-black text-[var(--color-heading)] leading-[1.0] tracking-tight">
        Politiek<br/>
        <span class="text-[var(--primary-text)]">inzichtelijk</span><br/>
        gemaakt.
      </h1>

      <p class="text-[var(--color-text-muted)] text-lg leading-relaxed max-w-lg">
        Officiële verkiezingsdata, partijstandpunten en parlementaire activiteit — helder en toegankelijk voor iedereen.
      </p>

      <div class="flex gap-4 mt-2">
        <RouterLink to="/partylist"
          class="px-7 py-3.5 bg-[var(--primary)] text-white font-bold text-sm rounded-full no-underline hover:opacity-90 transition-opacity">
          Bekijk partijen
        </RouterLink>
        <RouterLink to="/stemwijzer"
          class="px-7 py-3.5 border border-[var(--color-border)] text-[var(--color-text)] font-semibold text-sm rounded-full no-underline hover:border-[var(--primary-text)] transition-colors">
          Doe de stemwijzer
        </RouterLink>
      </div>

      <!-- Stat row -->
      <div class="flex items-center gap-10 mt-4 pt-8 border-t border-[var(--color-border)] w-full justify-center">
        <div v-for="s in [{ n: '150', l: 'Zetels' }, { n: '78,7%', l: 'Opkomst' }, { n: '10,5M', l: 'Stemmen' }]"
          :key="s.l" class="text-center">
          <p class="text-2xl font-black text-[var(--color-heading)]">{{ s.n }}</p>
          <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mt-0.5">{{ s.l }}</p>
        </div>
      </div>
    </div>

    <div class="absolute bottom-8 flex flex-col items-center gap-2 text-[var(--color-text-muted)]/40 text-[10px] tracking-[.2em] uppercase">
      <span>Scroll</span>
      <div class="w-px h-8 bg-gradient-to-b from-[var(--color-text-muted)]/30 to-transparent" />
    </div>
  </section>

  <!-- FEATURES -->
  <section class="bg-[var(--color-background-soft)] py-24 px-6">
    <div class="max-w-4xl mx-auto">

      <div class="reveal text-center mb-16">
        <h2 class="text-3xl font-black text-[var(--color-heading)] mb-3">Alles op één plek.</h2>
        <p class="text-[var(--color-text-muted)] text-base">Van stemresultaten tot live debatkalenders.</p>
      </div>

      <div class="reveal grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        <RouterLink
          v-for="f in features" :key="f.to" :to="f.to"
          class="bg-[var(--surface-card)] rounded-2xl p-6 flex flex-col gap-4 no-underline group border border-[var(--color-border)] hover:border-[var(--primary-text)]/30 hover:shadow-lg transition-all"
        >
          <div class="w-9 h-9 rounded-full bg-[var(--primary-tint)] flex items-center justify-center">
            <i :class="`fas ${f.icon} text-[var(--primary-text)] text-xs`" />
          </div>
          <div>
            <p class="text-sm font-bold text-[var(--color-heading)] mb-1.5 group-hover:text-[var(--primary-text)] transition-colors">{{ f.label }}</p>
            <p class="text-xs text-[var(--color-text-muted)] leading-relaxed">{{ f.desc }}</p>
          </div>
        </RouterLink>
      </div>
    </div>
  </section>

  <!-- BOTTOM CTA -->
  <section class="bg-[var(--surface)] py-20 px-6 text-center border-t border-[var(--color-border)]">
    <div class="max-w-xl mx-auto">
      <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-[.2em] font-semibold mb-4">Open platform</p>
      <h3 class="text-3xl font-black text-[var(--color-heading)] mb-4 leading-tight">
        Transparantie begint met<br/><span class="text-[var(--primary-text)]">toegankelijke data.</span>
      </h3>
      <p class="text-[var(--color-text-muted)] text-sm mb-7 leading-relaxed">
        Officiële verkiezingsdata volledig gratis beschikbaar. Geen account nodig.
      </p>
      <RouterLink to="/partylist"
        class="inline-flex items-center gap-2 px-7 py-3 bg-[var(--primary)] text-white font-bold text-sm rounded-full no-underline hover:opacity-90 transition-opacity">
        Verken de data <i class="fas fa-arrow-right text-xs" />
      </RouterLink>
    </div>
  </section>

</template>
