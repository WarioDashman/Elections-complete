<template>
  <div>

    <!-- SECTION 1 -->
    <section class="section hero bg-image-hero">
      <h1 class="fade-hidden">Democratie?</h1>
      <p class="fade-hidden delay">
        Inzicht in verkiezingsresultaten, simpel en duidelijk
      </p>

      <button class="cta fade-hidden delay2" @click="scrollTo">
        Lees meer
      </button>
    </section>

    <!-- SECTION 2 -->
    <section class="section about bg-image-about" ref="about">
      <div class="content">
        <div class="text-box">
          <h2 class="fade-hidden">Over dit project</h2>

          <p class="fade-hidden delay">
            Inzicht in verkiezingsdata, overzichtelijk en voor iedereen begrijpelijk.
          </p>
        </div>
      </div>
    </section>

    <!-- SECTION 3 -->
    <section class="section features">
      <h2 class="fade-hidden">Wat kun je doen?</h2>

      <div class="points">
        <div class="point fade-hidden delay">Resultaten bekijken</div>
        <div class="point fade-hidden delay2">Gemeenten vergelijken</div>
        <div class="point fade-hidden delay3">Stemwijzer gebruiken</div>
      </div>

      <button class="cta-alt fade-hidden delay3" @click="enterApp">
        Ga naar interactieve kaart
      </button>
    </section>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const about = ref<HTMLElement | null>(null)

const scrollTo = () => {
  about.value?.scrollIntoView({ behavior: 'smooth' })
}

const enterApp = () => {
  console.log("Dashboard later")
}

onMounted(() => {
  const observer = new IntersectionObserver((entries, observer) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add('fade-show')
        observer.unobserve(entry.target)
      }
    })
  }, {
    threshold: 0.2
  })

  const elements = document.querySelectorAll('.fade-hidden')
  elements.forEach((el) => observer.observe(el))
})
</script>

<style>
html {
  scroll-behavior: smooth;
}

.content {
  max-width: 700px;
  margin: 0 auto;
}

.section {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 40px 20px;
}

.hero {
  background: #15365F;
  color: white;
}

.hero h1 {
  font-size: 3rem;
  letter-spacing: 0.5px;
}

.about {
  background: #F0F0F7;
  color: black;
  margin: 0 auto;
}

.about h2 {
  font-size: 2rem;
}

.about p {
  font-size: 1.2rem;
}

.features {
  background: #C3A456;
  color: #15365F;
}

.features h2 {
  font-size: 3rem;
  letter-spacing: 0.5px;
}

.points {
  margin: 30px 0;
}

.point {
  margin: 10px 0;
  font-size: 1.1rem;
  transition: transform 0.2s ease;
}

.point:hover {
  transform: translateX(5px);
}

.cta {
  margin-top: 20px;
  padding: 12px 24px;
  border: none;
  cursor: pointer;
  background: #C3A456;
  color: #15365F;
  font-weight: bold;
  transition: all 0.2s ease;
}

.cta:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(0,0,0,0.2);
}

.cta-alt {
  margin-top: 20px;
  padding: 12px 24px;
  border: none;
  cursor: pointer;
  background: #15365F;
  color: #C3A456;
  font-weight: bold;
  transition: all 0.2s ease;
}

.cta-alt:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(0,0,0,0.2);
}

.fade-hidden {
  opacity: 0;
  transform: translateY(30px);
  transition: all 0.8s ease;
}

.fade-show {
  opacity: 1;
  transform: translateY(0);
}

.delay {
  transition-delay: 0.2s;
}

.delay2 {
  transition-delay: 0.4s;
}

.delay3 {
  transition-delay: 0.6s;
}

.bg-image-hero {
  background-image: url('/images/politieke-cultuur-nederland-e1634033497334-1024x567.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;

  border: 20px solid #15365F;
  box-sizing: border-box;
}

.bg-image-about {
  background-image: url('/images/b0e69f67-c32a-34de-a08b-2f41f599a1f9.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;

  box-sizing: border-box;
}

.bg-image-hero,
.bg-image-about {
  position: relative;
}

.bg-image-hero::before,
.bg-image-about::before {
  content: "";
  position: absolute;
  inset: 0;
}

.text-box {
  background: rgba(255, 255, 255, 0.9);
  padding: 20px 30px;
  border-radius: 8px;
  display: inline-block;
  box-shadow: 0 8px 20px rgba(0,0,0,0.15);

  color: #C3A456;
}

.text-box p {
  color: black;
}
</style>
