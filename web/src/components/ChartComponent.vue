<script setup lang="ts">
import { onMounted, watch, ref } from "vue";
import { Chart, ArcElement, Tooltip, Legend } from "chart.js";
import type { Candidate, Constituency, Municipality } from "@/types";

Chart.register(ArcElement, Tooltip, Legend);

const props = defineProps<{
  dataset: string;
  idA: number | null;
  idB: number | null;

  candidates?: Candidate[];
  constituencies?: Constituency[];
  municipalities?: Municipality[];
}>();

const canvasRef = ref<HTMLCanvasElement | null>(null);
let chart: Chart | null = null;

function getVotes() {
  if (props.dataset === "candidates") {
    const a = props.candidates?.find(c => c.id === props.idA);
    const b = props.candidates?.find(c => c.id === props.idB);

    return {
      labels: [
        a ? `${a.firstName} ${a.lastName}` : "A",
        b ? `${b.firstName} ${b.lastName}` : "B"
      ],
      data: [
        a?.nationalVotes || 0,
        b?.nationalVotes || 0
      ]
    };
  }

  if (props.dataset === "constituencies") {
    const a = props.constituencies?.find(c => c.id === props.idA);
    const b = props.constituencies?.find(c => c.id === props.idB);

    return {
      labels: [a?.name || "A", b?.name || "B"],
      data: [
        a?.totalCounted || 0,
        b?.totalCounted || 0
      ]
    };
  }

  if (props.dataset === "municipalities") {
    const a = props.municipalities?.find(m => m.id === props.idA);
    const b = props.municipalities?.find(m => m.id === props.idB);

    return {
      labels: [a?.name || "A", b?.name || "B"],
      data: [
        a?.totalCounted || 0,
        b?.totalCounted || 0
      ]
    };
  }

  return {
    labels: ["A", "B"],
    data: [0, 0]
  };
}

function renderChart() {
  if (!canvasRef.value) return;

  const { labels, data } = getVotes();

  if (chart) {
    chart.destroy();
  }

  chart = new Chart(canvasRef.value, {
    type: "pie",
    data: {
      labels,
      datasets: [
        {
          data,
        }
      ]
    },
    options: {
      responsive: true,
      plugins: {
        legend: {
          position: "bottom"
        }
      }
    }
  });
}

onMounted(renderChart);
watch(() => [props.dataset, props.idA, props.idB], renderChart);
</script>

<template>
  <div class="chart-container">
    <canvas ref="canvasRef"></canvas>
  </div>
</template>

<style scoped>
.chart-container {
  width: 300px;
  margin: 0 auto;
}
</style>
