<template>
  <div class="results">
    <h2>Stemmen per partij</h2>

    <div v-for="item in results" :key="item.party" class="row">
      <span class="label">{{ item.party }}</span>

      <div class="bar-container">
        <div
          class="bar"
          :style="{ width: barWidth(item.votes) + '%' }"
        >
          {{ item.votes }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const results = [
  { party: "Party A", votes: 1200 },
  { party: "Party B", votes: 800 },
  { party: "Party C", votes: 450 }
]

const maxVotes = Math.max(...results.map(r => r.votes))

const barWidth = (votes) => {
  return (votes / maxVotes) * 100
}
</script>

<style scoped>
.results {
  width: 400px;
  font-family: sans-serif;
}

.row {
  margin-bottom: 10px;
}

.label {
  display: block;
  margin-bottom: 4px;
}

.bar-container {
  background: #eee;
  border-radius: 6px;
  overflow: hidden;
}

.bar {
  background: #4f46e5;
  color: white;
  padding: 4px;
  text-align: right;
  transition: width 0.3s ease;
}
</style>
