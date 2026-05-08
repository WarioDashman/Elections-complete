<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const about = ref<HTMLElement | null>(null)
const router = useRouter()

const scrollToAbout = () => about.value?.scrollIntoView({ behavior: 'smooth' })
const goToParties = () => router.push('/partylist')

onMounted(() => {
  const observer = new IntersectionObserver(
    (entries, obs) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('fade-show')
          obs.unobserve(entry.target)
        }
      })
    },
    { threshold: 0.2 },
  )
  document.querySelectorAll('.fade-hidden').forEach((el) => observer.observe(el))
})
</script>

<template>
  <!-- HERO -->
  <section
    class="relative h-screen flex flex-col justify-center items-center text-center px-6
           bg-[url('/images/politieke-cultuur-nederland-e1634033497334-1024x567.jpg')]
           bg-cover bg-center"
  >
    <!-- dark overlay -->
    <div class="absolute inset-0 bg-[#15365F]/75" />

    <div class="relative z-10 flex flex-col items-center gap-6">
      <h1 class="fade-hidden text-6xl font-bold text-white tracking-tight max-md:text-4xl">
        Democratie inzichtelijk
      </h1>
      <p class="fade-hidden delay text-xl text-white/80 max-w-lg max-md:text-base">
        Verken verkiezingsresultaten, vergelijk partijen en ontdek welke partij bij jou past.
      </p>
      <button
        class="fade-hidden delay2 mt-2 px-8 py-3 bg-[#C3A456] text-[#15365F] font-bold rounded-sm
               hover:-translate-y-0.5 hover:shadow-lg transition-all duration-200 cursor-pointer"
        @click="scrollToAbout"
      >
        Ontdek meer
      </button>
    </div>

    <!-- scroll indicator -->
    <div class="absolute bottom-8 left-1/2 -translate-x-1/2 flex flex-col items-center gap-1 text-white/50 text-sm">
      <span>↓</span>
    </div>
  </section>

  <!-- ABOUT -->
  <section
    ref="about"
    class="relative h-screen flex flex-col justify-center items-center px-6
           bg-[url('/images/b0e69f67-c32a-34de-a08b-2f41f599a1f9.jpg')]
           bg-cover bg-center"
  >
    <div class="absolute inset-0 bg-black/40" />

    <div
      class="relative z-10 fade-hidden max-w-xl w-full bg-white/90 rounded-lg px-10 py-8
             shadow-2xl text-center"
    >
      <h2 class="text-3xl font-bold text-[#15365F] mb-4">Over dit project</h2>
      <p class="text-[#333] text-lg leading-relaxed">
        Dit platform maakt verkiezingsdata toegankelijk voor iedereen. Bekijk resultaten per
        gemeente, vergelijk partijen door de jaren heen en gebruik de stemwijzer om jouw
        politieke voorkeur te ontdekken.
      </p>
    </div>
  </section>

  <!-- FEATURES -->
  <section class="min-h-screen flex flex-col justify-center items-center px-6 py-20 bg-[#F0F0F7]">
    <h2 class="fade-hidden text-4xl font-bold text-[#15365F] mb-4 text-center max-md:text-3xl">
      Wat kun je doen?
    </h2>
    <p class="fade-hidden delay text-[#5b6472] text-lg mb-12 text-center max-w-md">
      Alles op één plek om de Nederlandse verkiezingen te begrijpen.
    </p>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 w-full max-w-4xl mb-14">
      <div
        class="fade-hidden delay group bg-white rounded-lg p-6 shadow-sm border border-[#dde1e7]
               hover:shadow-md hover:-translate-y-1 transition-all duration-200"
      >
        <div class="text-3xl mb-3">🗳️</div>
        <h3 class="text-lg font-semibold text-[#15365F] mb-2">Resultaten bekijken</h3>
        <p class="text-[#5b6472] text-sm leading-relaxed">
          Bekijk de uitslag van de Tweede Kamerverkiezingen 2023 per partij en kandidaat.
        </p>
      </div>

      <div
        class="fade-hidden delay2 group bg-white rounded-lg p-6 shadow-sm border border-[#dde1e7]
               hover:shadow-md hover:-translate-y-1 transition-all duration-200"
      >
        <div class="text-3xl mb-3">🏙️</div>
        <h3 class="text-lg font-semibold text-[#15365F] mb-2">Gemeenten vergelijken</h3>
        <p class="text-[#5b6472] text-sm leading-relaxed">
          Vergelijk hoe er per gemeente gestemd is en ontdek regionale verschillen.
        </p>
      </div>

      <div
        class="fade-hidden delay3 group bg-white rounded-lg p-6 shadow-sm border border-[#dde1e7]
               hover:shadow-md hover:-translate-y-1 transition-all duration-200"
      >
        <div class="text-3xl mb-3">📋</div>
        <h3 class="text-lg font-semibold text-[#15365F] mb-2">Stemwijzer gebruiken</h3>
        <p class="text-[#5b6472] text-sm leading-relaxed">
          Beantwoord stellingen en ontdek welke partij het beste bij jouw standpunten past.
        </p>
      </div>
    </div>

    <button
      class="fade-hidden delay3 px-8 py-3 bg-[#15365F] text-[#C3A456] font-bold rounded-sm
             hover:-translate-y-0.5 hover:shadow-lg transition-all duration-200 cursor-pointer"
      @click="goToParties"
    >
      Bekijk alle partijen
    </button>
  </section>
</template>

<style scoped>
.fade-hidden {
  opacity: 0;
  transform: translateY(30px);
  transition: opacity 0.8s ease, transform 0.8s ease;
}
.fade-show {
  opacity: 1;
  transform: translateY(0);
}
.delay  { transition-delay: 0.2s; }
.delay2 { transition-delay: 0.4s; }
.delay3 { transition-delay: 0.6s; }
</style>
