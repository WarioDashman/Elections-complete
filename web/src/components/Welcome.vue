<template>
  <div>

    <!-- SECTION 1 -->
    <section class="section hero">
      <h1 class="fade-hidden">Democratie?</h1>
      <p class="fade-hidden delay">
        Inzicht in verkiezingsresultaten, simpel en duidelijk
      </p>

      <img
        src="web/public/images"
        alt="Verkiezingen"
        class="image fade-hidden delay2"
      />

      <button class="cta fade-hidden delay3" @click="scrollTo">
        Lees meer
      </button>
    </section>

    <!-- SECTION 2 -->
    <section class="section about" ref="about">
      <div class="content">
        <h2 class="fade-hidden">Over dit project</h2>

        <img
          src="/images/about.jpg"
          alt="Project"
          class="image fade-hidden delay"
        />

        <p class="fade-hidden delay2">
          Deze website is gemaakt door studenten om jou zo veel mogelijk te informeren
          op een makkelijk verstaanbare manier, inclusief stemwijzer!
        </p>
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

<script setup>
import { ref, onMounted } from 'vue'

const about = ref(null)

const scrollTo = () => {
  about.value.scrollIntoView({ behavior: 'smooth' })
}

const enterApp = () => {
  console.log("Dashboard later")
}

onMounted(() => {
  const observer = new IntersectionObserver((entries, observer) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add('fade-show')
        observer.unobserve(entry.target) // animatie maar 1x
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
  color: #15365F;
  margin: 0 auto;
}

.features {
  background: #C3A456;
  color: #15365F;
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

.image {
  width: 100%;
  max-width: 400px;
  margin: 20px 0;
  border: 4px solid #C3A456;
  border-radius: 8px;
  transition: transform 0.3s ease;
}
</style>
