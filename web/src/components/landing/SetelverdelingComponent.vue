<script setup lang="ts">
import { computed, ref } from 'vue'

interface PartyResult {
  name: string
  shortName: string
  seats: number
  color: string
  // political position left=0 right=1 (for ordering in hemicycle)
  position: number
}

// TK2023 official results — ordered left → right politically
const PARTIES: PartyResult[] = [
  { name: 'Socialistische Partij',            shortName: 'SP',      seats: 5,  color: '#EE0000', position: 0.05 },
  { name: 'GroenLinks-PvdA',                  shortName: 'GL-PvdA', seats: 25, color: '#73A424', position: 0.13 },
  { name: 'Partij voor de Dieren',            shortName: 'PvdD',    seats: 3,  color: '#006E2E', position: 0.22 },
  { name: 'Volt',                             shortName: 'Volt',    seats: 2,  color: '#502379', position: 0.28 },
  { name: 'Democraten 66',                    shortName: 'D66',     seats: 9,  color: '#01A550', position: 0.34 },
  { name: 'ChristenUnie',                     shortName: 'CU',      seats: 3,  color: '#00A3E0', position: 0.42 },
  { name: 'DENK',                             shortName: 'DENK',    seats: 3,  color: '#38A3A5', position: 0.47 },
  { name: 'Christen-Democratisch Appèl',      shortName: 'CDA',     seats: 5,  color: '#007B5F', position: 0.53 },
  { name: 'BoerBurgerBeweging',               shortName: 'BBB',     seats: 7,  color: '#97C038', position: 0.58 },
  { name: 'Nieuw Sociaal Contract',           shortName: 'NSC',     seats: 20, color: '#1A365D', position: 0.63 },
  { name: 'Volkspartij voor Vrijheid en Democratie', shortName: 'VVD', seats: 24, color: '#FF7000', position: 0.73 },
  { name: 'Staatkundig Gereformeerde Partij', shortName: 'SGP',     seats: 3,  color: '#E17000', position: 0.83 },
  { name: 'Forum voor Democratie',            shortName: 'FvD',     seats: 3,  color: '#8B0000', position: 0.88 },
  { name: 'JA21',                             shortName: 'JA21',    seats: 1,  color: '#001A6B', position: 0.93 },
  { name: 'Partij voor de Vrijheid',          shortName: 'PVV',     seats: 37, color: '#003082', position: 0.98 },
]

const TOTAL_SEATS = 150
const CX = 250
const CY = 265

// 3 rows: inner → outer, each row proportional to its circumference
const ROW_RADII = [100, 135, 170]

// Distribute 150 seats across rows proportionally to circumference
function distributeSeats(): number[] {
  const total = ROW_RADII.reduce((a, b) => a + b, 0)
  const counts = ROW_RADII.map((r) => Math.round((r / total) * TOTAL_SEATS))
  // Fix rounding so sum = 150
  const diff = TOTAL_SEATS - counts.reduce((a, b) => a + b, 0)
  counts[counts.length - 1] += diff
  return counts
}

interface SeatDot {
  x: number
  y: number
  color: string
  party: string
  partyFull: string
}

const seatsPerRow = distributeSeats()

// Build sorted seat list (left to right)
const sortedParties = [...PARTIES].sort((a, b) => a.position - b.position)

// Expand into individual seat records
const seatList: Array<{ color: string; party: string; partyFull: string }> = []
for (const p of sortedParties) {
  for (let i = 0; i < p.seats; i++) {
    seatList.push({ color: p.color, party: p.shortName, partyFull: p.name })
  }
}

// Assign seats to rows (inner row first, filling left to right)
const dots = computed<SeatDot[]>(() => {
  const result: SeatDot[] = []
  let seatIdx = 0

  // We fill each row from left-to-right (angle π → 0)
  // Each row has the same angular range but different radius
  // Total seats distributed across all rows
  for (let row = 0; row < ROW_RADII.length; row++) {
    const r = ROW_RADII[row]
    const n = seatsPerRow[row]
    const padding = 0.06 // radians of padding on each side
    for (let i = 0; i < n; i++) {
      const angle = Math.PI - padding - ((i / (n - 1)) * (Math.PI - padding * 2))
      const x = CX + r * Math.cos(angle)
      const y = CY - r * Math.sin(angle)
      const seat = seatList[seatIdx++] ?? { color: '#ccc', party: '', partyFull: '' }
      result.push({ x, y, color: seat.color, party: seat.party, partyFull: seat.partyFull })
    }
  }

  return result
})

// Tooltip state
const tooltip = ref<{ x: number; y: number; text: string; color: string } | null>(null)

function showTooltip(e: MouseEvent, dot: SeatDot) {
  const rect = (e.currentTarget as SVGCircleElement).closest('svg')!.getBoundingClientRect()
  tooltip.value = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top - 14,
    text: dot.partyFull,
    color: dot.color,
  }
}
function hideTooltip() {
  tooltip.value = null
}

// Legend (sorted by seats desc)
const legend = computed(() =>
  [...PARTIES].sort((a, b) => b.seats - a.seats),
)
</script>

<template>
  <section class="bg-white py-20 px-6">
    <div class="max-w-5xl mx-auto flex flex-col items-center gap-10">
      <!-- heading -->
      <div class="text-center">
        <h2 class="text-4xl font-bold text-[#15365F] mb-3">Zetelverdeling Tweede Kamer</h2>
        <p class="text-[#5b6472] text-lg max-w-xl">
          Uitslag van de Tweede Kamerverkiezingen 2023 — {{ TOTAL_SEATS }} zetels verdeeld over
          {{ PARTIES.length }} partijen.
        </p>
      </div>

      <!-- SVG hemicycle -->
      <div class="relative w-full max-w-[560px]">
        <svg viewBox="0 0 500 280" class="w-full" aria-label="Hemicycle zetelverdeling TK2023">
          <!-- floor line -->
          <line x1="30" y1="265" x2="470" y2="265" stroke="#e5e7eb" stroke-width="1" />

          <!-- seat dots -->
          <circle
            v-for="(dot, i) in dots"
            :key="i"
            :cx="dot.x"
            :cy="dot.y"
            r="5"
            :fill="dot.color"
            class="cursor-pointer transition-opacity hover:opacity-80"
            @mouseenter="showTooltip($event, dot)"
            @mouseleave="hideTooltip"
          />

          <!-- centre label -->
          <text
            x="250"
            y="250"
            text-anchor="middle"
            font-size="11"
            fill="#9ca3af"
            font-family="sans-serif"
          >TK2023</text>

          <!-- tooltip -->
          <g v-if="tooltip">
            <rect
              :x="tooltip.x - 4"
              :y="tooltip.y - 18"
              :width="tooltip.text.length * 6.5 + 8"
              height="22"
              rx="4"
              fill="rgba(15,23,42,0.85)"
            />
            <text
              :x="tooltip.x"
              :y="tooltip.y - 2"
              font-size="11"
              fill="white"
              font-family="sans-serif"
            >{{ tooltip.text }}</text>
          </g>
        </svg>
      </div>

      <!-- legend grid -->
      <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-3 w-full">
        <div
          v-for="party in legend"
          :key="party.shortName"
          class="flex items-center gap-2 bg-gray-50 rounded-lg px-3 py-2 border border-gray-100"
        >
          <span
            class="w-3 h-3 rounded-full shrink-0"
            :style="{ backgroundColor: party.color }"
          />
          <span class="text-xs font-semibold text-[#15365F]">{{ party.shortName }}</span>
          <span class="text-xs text-gray-400 ml-auto">{{ party.seats }}</span>
        </div>
      </div>
    </div>
  </section>
</template>
