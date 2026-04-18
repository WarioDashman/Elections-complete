<template>
  <div>

    <!-- SECTION 1 -->
    <section class="section hero">
      <h1 class="fade-in">Democratie?</h1>
      <p class="fade-in delay">
        Inzicht in verkiezingsresultaten, simpel en duidelijk
      </p>
      <button class="cta fade-in delay2" @click="scrollTo">
        Lees meer
      </button>
    </section>

    <!-- SECTION 2 -->
    <section class="section about" ref="about">
      <h2 class="fade-in">Over dit project</h2>
      <p class="fade-in delay">
        Deze website is gemaakt door studenten om jou zo veel mogelijk te informeren
        op een makkelijk verstaanbare manier, inclusief stemwijzer!
      </p>
    </section>

    <!-- SECTION 3 -->
    <section class="section features">
      <h2 class="fade-in">Wat kun je doen?</h2>

      <div class="points">
        <div class="point fade-in delay">Resultaten bekijken</div>
        <div class="point fade-in delay2">Gemeenten vergelijken</div>
        <div class="point fade-in delay3">Stemwijzer gebruiken</div>
      </div>

      <button class="cta fade-in delay3" @click="enterApp">
        Ga naar interactieve kaart
      </button>
    </section>

  </div>
</template>

<script setup>
import { ref } from 'vue'

const about = ref(null)


const enterApp = () => {
  console.log("Dashboard later")
}
</script>

<style>
html {
  scroll-behavior: smooth;
}

/* BASIS */
.section {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 40px 20px;
}

/* HERO */
.hero {
  background: #15365F;
  color: white;
}

.hero h1 {
  font-size: 3rem;
  letter-spacing: 0.5px;
}

/* ABOUT */
.about {
  background: #F0F0F7;
  color: #15365F;
  max-width: 700px;
  margin: 0 auto;
}

/* FEATURES */
.features {
  background: white;
  color: #15365F;
}

/* POINTS */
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

/* BUTTON */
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

/* ✨ ANIMATIES */
.fade-in {
  opacity: 0;
  transform: translateY(25px);
  animation: fadeIn 0.8s ease forwards;
}

.delay {
  animation-delay: 0.2s;
}

.delay2 {
  animation-delay: 0.4s;
}

.delay3 {
  animation-delay: 0.6s;
}

@keyframes fadeIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
