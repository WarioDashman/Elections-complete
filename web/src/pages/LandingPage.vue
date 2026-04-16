<template>
  <div>

    <!-- SECTION 1 -->
    <section class="section hero">
      <h1>Democratie?</h1>
      <p>Inzicht in verkiezingsresultaten, simpel en duidelijk</p>
      <button @click="scrollTo('about')">Lees meer</button>
    </section>

    <!-- SECTION 2 -->
    <section class="section about" ref="about">
      <h2>Over dit project</h2>
      <p>Deze website is gemaakt door studenten om jou zo veel mogelijk te informeren op een makkelijk verstaandbare manier, inclusief stemwijzer!
      </p>
    </section>

    <!-- SECTION 3 -->
    <section class="section features">
      <h2>Wat kun je doen?</h2>

      <div class="points">
        <div>Resultaten bekijken</div>
        <div>Gemeenten vergelijken</div>
        <div>Form</div>
      </div>

      <button @click="enterApp">Ga naar dashboard</button>
    </section>

  </div>
</template>

<script setup>
import { ref } from 'vue'

const about = ref(null)

const scrollTo = (section) => {
  if (section === 'about') {
    about.value.scrollIntoView({ behavior: 'smooth' })
  }
}

const enterApp = () => {
  console.log("Dashboard pagina later")
}
</script>

<style>
.section {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 20px;
}

/* HERO */
.hero {
  background: #1e3a8a;
  color: white;
}

/* ABOUT */
.about {
  background: #f3f4f6;
  color: #111;
  max-width: 700px;
  margin: 0 auto;
}

/* FEATURES */
.features {
  background: #2563eb;
  color: white;
}

.points {
  margin: 20px 0;
}

.points div {
  margin: 8px 0;
}

button {
  margin-top: 20px;
  padding: 12px 24px;
  border: none;
  cursor: pointer;
}
</style>
