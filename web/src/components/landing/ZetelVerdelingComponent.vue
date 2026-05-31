<script setup lang="ts">
import { computed, ref } from 'vue'
import { useDarkMode } from '@/composables/useDarkMode'

const props = defineProps<{ year?: number | string }>()
const { isDark } = useDarkMode()

interface PartyResult {
  name: string
  shortName: string
  seats: number
  color: string
  position: number
}

const PARTIES_2023: PartyResult[] = [
  { name: 'Socialistische Partij',                   shortName: 'SP',      seats: 5,  color: '#EE0000', position: 0.05 },
  { name: 'GroenLinks-PvdA',                         shortName: 'GL-PvdA', seats: 25, color: '#73A424', position: 0.13 },
  { name: 'Partij voor de Dieren',                   shortName: 'PvdD',    seats: 3,  color: '#006E2E', position: 0.22 },
  { name: 'Volt',                                    shortName: 'Volt',    seats: 2,  color: '#502379', position: 0.28 },
  { name: 'Democraten 66',                           shortName: 'D66',     seats: 9,  color: '#01A550', position: 0.34 },
  { name: 'ChristenUnie',                            shortName: 'CU',      seats: 3,  color: '#00A3E0', position: 0.42 },
  { name: 'DENK',                                    shortName: 'DENK',    seats: 3,  color: '#38A3A5', position: 0.47 },
  { name: 'Christen-Democratisch Appèl',             shortName: 'CDA',     seats: 5,  color: '#007B5F', position: 0.53 },
  { name: 'BoerBurgerBeweging',                      shortName: 'BBB',     seats: 7,  color: '#97C038', position: 0.58 },
  { name: 'Nieuw Sociaal Contract',                  shortName: 'NSC',     seats: 20, color: '#1A365D', position: 0.63 },
  { name: 'Volkspartij voor Vrijheid en Democratie', shortName: 'VVD',     seats: 24, color: '#FF7000', position: 0.73 },
  { name: 'Staatkundig Gereformeerde Partij',        shortName: 'SGP',     seats: 3,  color: '#E17000', position: 0.83 },
  { name: 'Forum voor Democratie',                   shortName: 'FvD',     seats: 3,  color: '#8B0000', position: 0.88 },
  { name: 'JA21',                                    shortName: 'JA21',    seats: 1,  color: '#001A6B', position: 0.93 },
  { name: 'Partij voor de Vrijheid',                 shortName: 'PVV',     seats: 37, color: '#003082', position: 0.98 },
]

const PARTIES_2021: PartyResult[] = [
  { name: 'Socialistische Partij',                   shortName: 'SP',      seats: 9,  color: '#EE0000', position: 0.04 },
  { name: 'GroenLinks',                              shortName: 'GL',      seats: 8,  color: '#73A424', position: 0.10 },
  { name: 'Partij van de Arbeid',                    shortName: 'PvdA',    seats: 9,  color: '#E3001B', position: 0.16 },
  { name: 'Partij voor de Dieren',                   shortName: 'PvdD',    seats: 6,  color: '#006E2E', position: 0.23 },
  { name: 'Volt',                                    shortName: 'Volt',    seats: 3,  color: '#502379', position: 0.29 },
  { name: 'Democraten 66',                           shortName: 'D66',     seats: 24, color: '#01A550', position: 0.36 },
  { name: 'Bij1',                                    shortName: 'Bij1',    seats: 1,  color: '#F7931E', position: 0.42 },
  { name: 'ChristenUnie',                            shortName: 'CU',      seats: 5,  color: '#00A3E0', position: 0.46 },
  { name: 'DENK',                                    shortName: 'DENK',    seats: 3,  color: '#38A3A5', position: 0.51 },
  { name: 'Christen-Democratisch Appèl',             shortName: 'CDA',     seats: 15, color: '#007B5F', position: 0.56 },
  { name: 'BoerBurgerBeweging',                      shortName: 'BBB',     seats: 1,  color: '#97C038', position: 0.62 },
  { name: '50PLUS',                                  shortName: '50+',     seats: 1,  color: '#9B2F7B', position: 0.66 },
  { name: 'Volkspartij voor Vrijheid en Democratie', shortName: 'VVD',     seats: 34, color: '#FF7000', position: 0.72 },
  { name: 'Staatkundig Gereformeerde Partij',        shortName: 'SGP',     seats: 3,  color: '#E17000', position: 0.82 },
  { name: 'Forum voor Democratie',                   shortName: 'FvD',     seats: 8,  color: '#8B0000', position: 0.88 },
  { name: 'JA21',                                    shortName: 'JA21',    seats: 3,  color: '#001A6B', position: 0.93 },
  { name: 'Partij voor de Vrijheid',                 shortName: 'PVV',     seats: 17, color: '#003082', position: 0.98 },
]

const TOTAL_SEATS = 150
const CX = 320
const CY = 345
const ROW_RADII = [115, 158, 201, 244]

const parties = computed<PartyResult[]>(() =>
  Number(props.year) === 2021 ? PARTIES_2021 : PARTIES_2023
)

const electionLabel = computed(() =>
  Number(props.year) === 2021 ? '17 maart 2021' : '22 november 2023'
)

function distributeSeats(): number[] {
  const total = ROW_RADII.reduce((a, b) => a + b, 0)
  const counts = ROW_RADII.map((r) => Math.round((r / total) * TOTAL_SEATS))
  const diff = TOTAL_SEATS - counts.reduce((a, b) => a + b, 0)
  counts[counts.length - 1]! += diff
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

const dots = computed<SeatDot[]>(() => {
  const sortedParties = [...parties.value].sort((a, b) => a.position - b.position)
  const seatList: Array<{ color: string; party: string; partyFull: string }> = []
  for (const p of sortedParties) {
    for (let i = 0; i < p.seats; i++) {
      seatList.push({ color: p.color, party: p.shortName, partyFull: p.name })
    }
  }

  const result: SeatDot[] = []
  let seatIdx = 0
  for (let row = 0; row < ROW_RADII.length; row++) {
    const r = ROW_RADII[row]!
    const n = seatsPerRow[row]!
    const padding = 0.10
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

const containerRef = ref<HTMLDivElement | null>(null)
const tooltip = ref<{ x: number; y: number; text: string; color: string } | null>(null)

function showTooltip(e: MouseEvent, dot: SeatDot) {
  if (!containerRef.value) return
  const rect = containerRef.value.getBoundingClientRect()
  tooltip.value = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top,
    text: dot.partyFull,
    color: dot.color,
  }
}
function hideTooltip() { tooltip.value = null }

const DARK_OVERRIDES: Record<string, string> = {
  '#003082': '#5b82d4',
  '#001A6B': '#4a6cc4',
  '#1A365D': '#4a7aaa',
  '#8B0000': '#c44444',
}

function dotColor(hex: string): string {
  return isDark.value ? (DARK_OVERRIDES[hex.toUpperCase()] ?? DARK_OVERRIDES[hex] ?? hex) : hex
}

const ranked = computed(() => [...parties.value].sort((a, b) => b.seats - a.seats))
const top8 = computed(() => ranked.value.slice(0, 8))
const rest = computed(() => ranked.value.slice(8))
const maxSeats = computed(() => ranked.value[0]?.seats ?? 1)
</script>

<template>
  <section class="bg-[var(--color-background-soft)] px-6 py-16">
    <div class="max-w-6xl mx-auto flex flex-col gap-10">

      <!-- election date chip -->
      <div class="flex items-center gap-2 text-xs">
        <i class="fas fa-calendar-days text-[var(--accent)] text-[10px]" />
        <span class="font-semibold text-[var(--color-text-muted)] uppercase tracking-widest">{{ electionLabel }}</span>
      </div>

      <!-- two-column: hemicycle | ranked list -->
      <div class="grid grid-cols-1 lg:grid-cols-[1fr_380px] gap-8 items-start">

        <!-- LEFT: hemicycle -->
        <div>
          <div ref="containerRef" class="relative w-full">
            <svg viewBox="0 0 640 365" class="w-full drop-shadow-sm" aria-label="Hemicycle zetelverdeling">
              <!-- subtle arc guide -->
              <path d="M 76 345 A 244 244 0 0 1 564 345" fill="none"
                :stroke="isDark ? 'rgba(195,164,86,0.12)' : 'rgba(195,164,86,0.25)'"
                stroke-width="1" stroke-dasharray="4 6" />
              <!-- floor line -->
              <line x1="60" y1="345" x2="580" y2="345"
                :stroke="isDark ? 'rgba(195,164,86,0.2)' : 'rgba(195,164,86,0.4)'"
                stroke-width="1.5" stroke-linecap="round" />

              <circle
                v-for="(dot, i) in dots" :key="i"
                :cx="dot.x" :cy="dot.y" r="6"
                :fill="dotColor(dot.color)"
                class="cursor-pointer transition-opacity hover:opacity-60"
                @mouseenter="showTooltip($event, dot)"
                @mouseleave="hideTooltip"
              />

              <!-- centre label -->
              <text x="320" y="314" text-anchor="middle" font-size="32" font-weight="800"
                fill="var(--accent)" font-family="sans-serif">150</text>
              <text x="320" y="333" text-anchor="middle" font-size="8.5"
                fill="var(--color-text-muted, #94a3b8)" font-family="sans-serif" letter-spacing="3">ZETELS</text>
            </svg>

            <div
              v-if="tooltip"
              class="pointer-events-none absolute z-20 flex items-center gap-2 bg-[var(--primary)]/95 text-white text-xs font-semibold px-3 py-1.5 rounded-lg shadow-xl whitespace-nowrap backdrop-blur-sm"
              :style="{ left: tooltip.x + 'px', top: (tooltip.y - 10) + 'px', transform: 'translate(-50%, -100%)' }"
            >
              <span class="w-2.5 h-2.5 rounded-full shrink-0" :style="{ backgroundColor: tooltip.color }" />
              {{ tooltip.text }}
            </div>
          </div>

          <!-- proportional colour bar -->
          <div class="mt-2 flex rounded-lg overflow-hidden h-2.5 gap-[1px]">
            <div
              v-for="p in ranked" :key="p.shortName"
              :title="`${p.name}: ${p.seats} zetels`"
              class="transition-opacity hover:opacity-70 cursor-default"
              :style="{ width: (p.seats / TOTAL_SEATS * 100) + '%', backgroundColor: dotColor(p.color) }"
            />
          </div>
          <p class="text-[10px] text-[var(--color-text-muted)] mt-1.5 uppercase tracking-widest">Zetelverhouding</p>
        </div>

        <!-- RIGHT: ranked bar chart (top 8) -->
        <div class="flex flex-col gap-2 bg-[var(--surface-card)] rounded-2xl p-6 border border-[var(--color-border)]">
          <div
            v-for="(p, idx) in top8" :key="p.shortName"
            class="flex items-center gap-3 group"
          >
            <!-- rank -->
            <span class="w-5 text-right text-[10px] font-bold shrink-0"
              :class="idx === 0 ? 'text-[var(--accent)]' : 'text-[var(--color-text-muted)]'">
              {{ idx + 1 }}
            </span>

            <!-- name + bar -->
            <div class="flex-1 min-w-0">
              <div class="flex items-center justify-between mb-1">
                <span class="text-xs font-bold text-[var(--color-heading)] truncate">{{ p.shortName }}</span>
                <span class="text-xs font-black tabular-nums ml-2 shrink-0"
                  :style="{ color: dotColor(p.color) }">{{ p.seats }}</span>
              </div>
              <div class="h-2 rounded-full overflow-hidden" :class="isDark ? 'bg-white/10' : 'bg-[var(--primary)]/10'">
                <div class="h-full rounded-full transition-all duration-500"
                  :style="{ width: (p.seats / maxSeats * 100) + '%', backgroundColor: dotColor(p.color) }" />
              </div>
            </div>
          </div>

          <!-- divider + remaining parties as pills -->
          <div class="mt-3 pt-3 border-t border-[var(--color-border)]">
            <p class="text-[10px] uppercase tracking-widest text-[var(--color-text-muted)] mb-2">Overige partijen</p>
            <div class="flex flex-wrap gap-1.5">
              <span
                v-for="p in rest" :key="p.shortName"
                class="inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full text-[10px] font-semibold border border-[var(--color-border)] text-[var(--color-text-muted)]"
              >
                <span class="w-1.5 h-1.5 rounded-full shrink-0" :style="{ backgroundColor: dotColor(p.color) }" />
                {{ p.shortName }} · {{ p.seats }}
              </span>
            </div>
          </div>
        </div>
      </div>

    </div>
  </section>
</template>
