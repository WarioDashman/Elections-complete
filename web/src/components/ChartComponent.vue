<script setup lang="ts">
import { onMounted, onUnmounted, watch, ref } from 'vue'

let darkObserver: MutationObserver | null = null
import { Chart, BarController, BarElement, CategoryScale, LinearScale, Tooltip, Legend } from 'chart.js'
import { formatNumber } from '@/utils/formatters'

Chart.register(BarController, BarElement, CategoryScale, LinearScale, Tooltip, Legend)

const props = defineProps<{
    labelA: string
    labelB: string
    votesA: number
    votesB: number
}>()

const canvasRef = ref<HTMLCanvasElement | null>(null)
let chart: Chart | null = null

function renderChart() {
    if (!canvasRef.value) return
    if (chart) chart.destroy()

    const dark = document.documentElement.classList.contains('dark')

    chart = new Chart(canvasRef.value, {
        type: 'bar',
        data: {
            labels: [props.labelA, props.labelB],
            datasets: [
                {
                    label: 'Stemmen',
                    data: [props.votesA, props.votesB],
                    backgroundColor: [dark ? '#4B87B5' : '#15365F', '#C3A456'],
                    borderColor: [dark ? '#4B87B5' : '#15365F', '#C3A456'],
                    borderRadius: 6,
                    borderWidth: 0,
                },
            ],
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: (ctx) => ` ${formatNumber(Number(ctx.raw))} stemmen`,
                    },
                },
            },
            scales: {
                y: {
                    beginAtZero: true,
                    grid: { color: dark ? 'rgba(255,255,255,0.07)' : '#f3f4f6' },
                    ticks: {
                        font: { size: 12 },
                        color: dark ? '#a8bacf' : '#6b7280',
                        callback: (v) => formatNumber(Number(v)),
                    },
                },
                x: {
                    grid: { display: false },
                    ticks: { font: { size: 13, weight: 'bold' }, color: dark ? '#a8bacf' : '#6b7280' },
                },
            },
        },
    })
}

onMounted(() => {
    renderChart()
    darkObserver = new MutationObserver((mutations) => {
        for (const mutation of mutations) {
            if (mutation.attributeName === 'class') {
                renderChart()
                break
            }
        }
    })
    darkObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] })
})
watch(() => [props.labelA, props.labelB, props.votesA, props.votesB], renderChart)
onUnmounted(() => {
    if (chart) chart.destroy()
    if (darkObserver) darkObserver.disconnect()
})
</script>

<template>
    <div class="w-full" style="height: 260px">
        <canvas ref="canvasRef"></canvas>
    </div>
</template>
