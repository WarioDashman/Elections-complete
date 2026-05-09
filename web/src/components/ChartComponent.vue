<script setup lang="ts">
import { onMounted, watch, ref } from "vue";
import { Chart, ArcElement, Tooltip, Legend } from "chart.js";
import type { Candidate, Constituency, Municipality, Party } from "@/types";

Chart.register(ArcElement, Tooltip, Legend);

const props = defineProps<{
  dataset: string;
  idA: number | null;
  idB: number | null;

  parties?: Party[];
  candidates?: Candidate[];
  constituencies?: Constituency[];
  municipalities?: Municipality[];
}>();

const canvasRef = ref<HTMLCanvasElement | null>(null);
let chart: Chart | null = null;

function getVotes() {
  if (props.dataset === "parties") {
    const partyA = props.parties?.find(p => p.id === props.idA);
    const partyB = props.parties?.find(p => p.id === props.idB);

    const votesForParty = (partyName: string | undefined) =>
      (props.candidates ?? []).reduce(
        (sum, c) => sum + (c.partyName === partyName ? (c.nationalVotes ?? 0) : 0),
        0,
      );

    return {
      labels: [partyA?.name ?? "A", partyB?.name ?? "B"],
      data: [votesForParty(partyA?.name), votesForParty(partyB?.name)],
    };
  }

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
          backgroundColor: ["#15365F", "#C3A456"],
          borderColor: ["#ffffff", "#ffffff"],
          borderWidth: 2,
        }
      ]
    },
    options: {
      responsive: true,
      plugins: {
        legend: {
          position: "bottom",
          labels: {
            padding: 16,
            font: { size: 13 },
          },
        },
        tooltip: {
          callbacks: {
            label: (ctx) => ` ${ctx.label}: ${Number(ctx.raw).toLocaleString('nl-NL')} stemmen`,
          },
        },
      },
    },
  });
}

onMounted(renderChart);
watch(() => [props.dataset, props.idA, props.idB], renderChart);
</script>

<template>
  <div class="w-full max-w-sm mx-auto">
    <canvas ref="canvasRef"></canvas>
  </div>
</template>
