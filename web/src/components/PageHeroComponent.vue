<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
    title: string
    description?: string
    subtitle?: string
    error?: string | null
    icon?: string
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
      class="bg-[var(--primary)] text-white px-6 py-14 relative z-20"
      style="background-image: repeating-linear-gradient(135deg, rgba(255,255,255,0.025) 0px, rgba(255,255,255,0.025) 1px, transparent 1px, transparent 60px)"
      @click="yearOpen = false"
    >
        <div class="max-w-6xl mx-auto flex items-center justify-between gap-6 flex-wrap">

            <!-- Left: title block -->
            <div>
                <p class="text-white/60 text-xs font-semibold uppercase tracking-widest mb-3">
                    {{ subtitle ?? 'Tweede Kamer' }}
                </p>
                <div class="flex items-center gap-3">
                    <i v-if="icon" :class="[icon, 'text-[var(--accent)] text-lg']"></i>
                    <h1 class="text-4xl font-bold leading-tight m-0">{{ title }}</h1>
                </div>
                <p v-if="description" class="text-white/70 text-sm mt-3 max-w-lg leading-relaxed">
                    {{ description }}
                </p>
                <p v-if="error" class="mt-3 text-white/70 text-sm">{{ error }}</p>
            </div>

            <!-- Right: stat + year selector + action slot -->
            <div v-if="statValue !== undefined || years?.length || $slots.default" class="flex items-center gap-6 shrink-0">

                <!-- Stat block -->
                <div v-if="statValue !== undefined" class="text-center">
                    <p class="text-5xl font-black tabular-nums">{{ statValue }}</p>
                    <div class="w-8 h-px bg-[var(--accent)] mx-auto my-1.5"></div>
                    <p class="text-white/60 text-xs uppercase tracking-wider">{{ statLabel }}</p>
                </div>

                <div v-if="statValue !== undefined && years?.length" class="w-px h-10 bg-white/20"></div>

                <!-- Year selector -->
                <div v-if="years?.length" class="relative shrink-0" @click.stop>

                    <!-- Trigger button -->
                    <button
                        class="flex flex-col items-center gap-1 cursor-pointer bg-transparent border-none p-0 group"
                        @click="yearOpen = !yearOpen"
                    >
                        <div class="flex items-end gap-2 leading-none">
                            <span class="text-5xl font-black tabular-nums leading-none">{{ yearLabel(selectedYear ?? '') }}</span>
                            <i
                                class="fas fa-chevron-down text-xs text-[var(--accent)] mb-1.5 transition-transform duration-200"
                                :class="yearOpen ? 'rotate-180' : ''"
                            />
                        </div>
                        <span class="text-white/60 text-xs uppercase tracking-wider">
                            {{ yearSublabel(selectedYear ?? '') }}
                        </span>
                    </button>

                    <!-- Dropdown panel -->
                    <Transition
                        enter-active-class="transition duration-150 ease-out"
                        enter-from-class="opacity-0 scale-95 -translate-y-1"
                        enter-to-class="opacity-100 scale-100 translate-y-0"
                        leave-active-class="transition duration-100 ease-in"
                        leave-from-class="opacity-100 scale-100 translate-y-0"
                        leave-to-class="opacity-0 scale-95 -translate-y-1"
                    >
                        <div
                            v-if="yearOpen"
                            class="absolute top-full right-0 mt-3 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-2xl overflow-hidden min-w-[150px] z-[200]"
                            @click.stop
                        >
                            <div class="py-1">
                                <button
                                    v-for="year in years"
                                    :key="year"
                                    class="flex items-center justify-between w-full px-4 py-2.5 text-sm cursor-pointer transition-colors"
                                    :class="[
                                        year === selectedYear
                                            ? 'font-semibold text-[var(--primary-text)] bg-[var(--primary-tint)]'
                                            : 'font-normal text-[var(--color-text)] hover:bg-[var(--color-background-soft)]',
                                        year === 'all' ? 'border-b border-[var(--color-border)]' : '',
                                    ]"
                                    @click="selectYear(year)"
                                >
                                    <span>{{ year === 'all' ? 'Alle jaren' : year }}</span>
                                    <i v-if="year === selectedYear" class="fas fa-check text-[var(--accent)] text-xs ml-3 shrink-0" />
                                </button>
                            </div>
                        </div>
                    </Transition>
                </div>

                <!-- Action slot (e.g. "+ Nieuw onderwerp" button) -->
                <slot />
            </div>
        </div>
    </div>
</template>
