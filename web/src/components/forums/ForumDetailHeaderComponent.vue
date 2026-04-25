<template>
    <div class="bg-[#15365f] text-white px-6 py-12">
        <div class="max-w-4xl mx-auto">
            <button
                @click="router.back()"
                class="flex items-center gap-2 text-blue-300 hover:text-white text-sm mb-8 transition-colors group"
            >
                <svg class="w-4 h-4 group-hover:-translate-x-1 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                </svg>
                Terug naar overzicht
            </button>

            <div v-if="isLoading" class="animate-pulse flex flex-col gap-3">
                <div class="h-5 w-32 bg-blue-800 rounded-full"></div>
                <div class="h-7 w-2/3 bg-blue-800 rounded"></div>
            </div>

            <template v-else>
                <div class="flex flex-wrap items-center gap-3 mb-4">
                    <span class="text-blue-300 text-sm">Geplaatst op {{ formattedDate }}</span>
                </div>
                <h1 class="text-2xl font-bold leading-snug max-w-3xl">
                    {{ forum?.title ?? 'Onderwerp niet gevonden' }}
                </h1>
            </template>
        </div>
    </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'

defineProps<{
    forum: Forum | null
    isLoading: boolean
    formattedDate: string
}>()

const router = useRouter()
</script>
