<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'

const props = defineProps<{
    forumCount: number
    error: string | null
    isLoggedIn: boolean
    selectedYear: number
    years: number[]
}>()

const emit = defineEmits<{
    selectYear: [year: number]
}>()

const yearOpen = ref(false)

function selectYear(year: number) {
    emit('selectYear', year)
    yearOpen.value = false
}
</script>

<template>
    <div class="bg-[#15365f] text-white px-6 py-14">
        <div class="max-w-6xl mx-auto flex items-center justify-between gap-6">
            <div>
                <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-3">Tweede Kamer</p>
                <h1 class="text-4xl font-bold leading-tight">Politieke Discussies</h1>
                <p class="text-blue-200 text-sm mt-3 max-w-lg leading-relaxed">
                    Discussieer mee over verkiezingen, formatie en coalitievorming rondom TK{{ props.selectedYear }}.
                </p>
                <div v-if="error" class="mt-4 text-red-300 text-sm">{{ error }}</div>
            </div>

            <div class="flex items-center gap-6 shrink-0">
                <div class="text-center">
                    <p class="text-3xl font-bold">{{ forumCount }}</p>
                    <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Onderwerpen</p>
                </div>
                <div class="w-px h-10 bg-blue-700"></div>

                <!-- Year dropdown -->
                <div class="text-center relative">
                    <button
                        class="flex items-center justify-center gap-1 cursor-pointer bg-transparent border-none p-0"
                        @click.stop="yearOpen = !yearOpen"
                    >
                        <p class="text-3xl font-bold">{{ props.selectedYear }}</p>
                        <svg
                            class="w-3 h-3 text-blue-400 mt-1.5 transition-transform duration-200"
                            :class="yearOpen ? 'rotate-180' : ''"
                            viewBox="0 0 10 6" fill="currentColor"
                        >
                            <path d="M0 0l5 6 5-6z" />
                        </svg>
                    </button>
                    <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Seizoen</p>

                    <div
                        v-if="yearOpen"
                        class="absolute top-full left-1/2 -translate-x-1/2 mt-2 bg-[#0d2240] rounded-lg shadow-xl py-1 min-w-[72px] z-20"
                        @click.stop
                    >
                        <button
                            v-for="year in props.years"
                            :key="year"
                            class="block w-full text-center px-4 py-2 text-sm text-white hover:bg-white/10 cursor-pointer transition-colors"
                            :class="year === props.selectedYear ? 'font-bold text-[#C3A456]' : 'font-normal'"
                            @click="selectYear(year)"
                        >
                            {{ year }}
                        </button>
                    </div>
                </div>

                <RouterLink
                    v-if="isLoggedIn"
                    to="/forums/new"
                    class="ml-4 px-5 py-2.5 bg-white text-[#15365f] text-sm font-bold rounded-lg hover:bg-blue-50 transition-colors no-underline"
                >
                    + Nieuw onderwerp
                </RouterLink>
            </div>
        </div>
    </div>
</template>
