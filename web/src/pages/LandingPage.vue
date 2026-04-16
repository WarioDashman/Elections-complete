<template>
  <div class="welcome">
    <h1>Verkiezingsdashboard</h1>
    <p>Inzicht in verkiezingsresultaten, simpel en duidelijk.</p>
    
  </div>
</template>

<script setup>

</script>

<style>
.welcome {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: #1e3a8a;
  color: white;
  text-align: center;
}

h1 {
  font-size: 3rem;
  margin-bottom: 10px;
}

p {
  font-size: 1.2rem;
  margin-bottom: 20px;
}

button {
  padding: 12px 24px;
  font-size: 16px;
  border: none;
  background: white;
  color: #1e3a8a;
  cursor: pointer;
}
</style>
