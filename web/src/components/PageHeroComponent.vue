<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
    title: string
    description?: string
    subtitle?: string
    error?: string | null
    // stat block (optional)
    statValue?: number | string
    statLabel?: string
    // year selector (optional — only shown when years is provided)
    selectedYear?: number | string
    years?: (number | string)[]
}>()

const emit = defineEmits<{
    selectYear: [year: number | string]
}>()

const yearOpen = ref(false)

function selectYear(year: number | string) {
    emit('selectYear', year)
    yearOpen.value = false
}

/** Label shown on the button and in the dropdown for the current / each option */
function yearLabel(year: number | string): string {
    return year === 'all' ? 'Alle' : String(year)
}

/** Sublabel shown beneath the big year value */
const yearSublabel = (year: number | string) =>
    year === 'all' ? 'Verkiezingen' : 'Verkiezing'
</script>

<template>
    <div
      class="bg-[var(--primary)] text-white px-6 py-14 relative overflow-hidden"
      style="background-image: repeating-linear-gradient(135deg, rgba(255,255,255,0.025) 0px, rgba(255,255,255,0.025) 1px, transparent 1px, transparent 60px)"
      @click="yearOpen = false"
    >
        <div class="max-w-6xl mx-auto flex items-center justify-between gap-6 flex-wrap relative z-10">

            <!-- Left: title block -->
            <div>
                <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-3">
                    {{ subtitle ?? 'Tweede Kamer' }}
                </p>
                <h1 class="text-4xl font-bold leading-tight m-0">{{ title }}</h1>
                <p v-if="description" class="text-blue-200 text-sm mt-3 max-w-lg leading-relaxed">
                    {{ description }}
                </p>
                <p v-if="error" class="mt-3 text-red-300 text-sm">{{ error }}</p>
            </div>

            <!-- Right: stat + year selector + action slot -->
            <div v-if="statValue !== undefined || years?.length || $slots.default" class="flex items-center gap-6 shrink-0">

                <!-- Stat block -->
                <div v-if="statValue !== undefined" class="text-center">
                    <p class="text-5xl font-black tabular-nums">{{ statValue }}</p>
                    <div class="w-8 h-px bg-[var(--accent)] mx-auto my-1.5"></div>
                    <p class="text-blue-300 text-xs uppercase tracking-wider">{{ statLabel }}</p>
                </div>

                <div v-if="statValue !== undefined && years?.length" class="w-px h-10 bg-blue-700"></div>

                <!-- Year selector -->
                <div v-if="years?.length" class="text-center relative" @click.stop>
                    <button
                        class="flex items-center justify-center gap-3 cursor-pointer bg-transparent border-none p-0"
                        @click="yearOpen = !yearOpen"
                    >
                        <p class="text-5xl font-black tabular-nums">{{ yearLabel(selectedYear ?? '') }}</p>
                        <i
                            class="fas fa-chevron-down text-xs text-[var(--accent)] mt-1.5 transition-transform duration-200"
                            :class="yearOpen ? 'rotate-180' : ''"
                        ></i>
                    </button>
                    <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">
                        {{ yearSublabel(selectedYear ?? '') }}
                    </p>

                    <div
                        v-if="yearOpen"
                        class="absolute top-full left-1/2 -translate-x-1/2 mt-2 bg-[var(--primary-deep)] rounded-lg shadow-xl py-1 min-w-[96px] z-20"
                        @click.stop
                    >
                        <button
                            v-for="year in years"
                            :key="year"
                            class="block w-full text-center px-4 py-2 text-sm text-white hover:bg-white/10 cursor-pointer transition-colors"
                            :class="[
                                year === selectedYear ? 'font-bold text-[var(--accent)]' : 'font-normal',
                                year === 'all' ? 'border-b border-white/10 mb-1' : '',
                            ]"
                            @click="selectYear(year)"
                        >
                            {{ year === 'all' ? 'Alle jaren' : year }}
                        </button>
                    </div>
                </div>

                <!-- Action slot (e.g. "+ Nieuw onderwerp" button) -->
                <slot />
            </div>
        </div>
    </div>
</template>
