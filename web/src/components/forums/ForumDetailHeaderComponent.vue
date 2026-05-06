<template>
    <div class="bg-[#15365f] text-white px-6 py-12">
        <div class="max-w-4xl mx-auto">
            <button
                @click="router.back()"
                class="flex items-center gap-2 text-blue-300 hover:text-white text-sm mb-8 transition-colors group"
            >
                <svg class="w-4 h-4 group-hover:-translate-x-0.5 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                </svg>
                Terug naar overzicht
            </button>

            <div v-if="isLoading" class="animate-pulse flex flex-col gap-3">
                <div class="h-4 w-28 bg-blue-800 rounded"></div>
                <div class="h-8 w-2/3 bg-blue-800 rounded"></div>
            </div>

            <template v-else>
                <div class="flex flex-wrap items-center gap-3 mb-4">
                    <span class="text-xs font-semibold px-2.5 py-1 rounded-full bg-white/10 text-blue-200">
                        {{ forum?.type }}
                    </span>
                    <span class="text-blue-300 text-xs">{{ formattedDate }}</span>
                </div>
                <h1 class="text-3xl font-bold leading-snug max-w-3xl">
                    {{ forum?.title ?? 'Onderwerp niet gevonden' }}
                </h1>
                <p v-if="forum?.author" class="text-blue-300 text-sm mt-3">
                    Door <span class="text-white font-medium">{{ forum.author.name }}</span>
                </p>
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
