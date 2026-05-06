<template>
    <div class="bg-[#15365f] text-white px-6 py-14">
        <div class="max-w-6xl mx-auto flex items-center justify-between gap-6">
            <div>
                <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-3">Tweede Kamer</p>
                <h1 class="text-4xl font-bold leading-tight">Politieke Discussies</h1>
                <p class="text-blue-200 text-sm mt-3 max-w-lg leading-relaxed">
                    Discussieer mee over verkiezingen, formatie en coalitievorming rondom TK2023.
                </p>
                <div v-if="error" class="mt-4 text-red-300 text-sm">{{ error }}</div>
            </div>

            <div class="flex items-center gap-6 shrink-0">
                <div class="text-center">
                    <p class="text-3xl font-bold">{{ forumCount }}</p>
                    <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Onderwerpen</p>
                </div>
                <div class="w-px h-10 bg-blue-700"></div>
                <div class="text-center">
                    <p class="text-3xl font-bold">2023</p>
                    <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Seizoen</p>
                </div>
                <RouterLink
                    v-if="isLoggedIn"
                    to="/forums/new"
                    class="ml-4 px-5 py-2.5 bg-white text-[#15365f] text-sm font-bold rounded-lg hover:bg-blue-50 transition-colors"
                >
                    + Nieuw onderwerp
                </RouterLink>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'

defineProps<{
    forumCount: number
    error: string | null
    isLoggedIn: boolean
}>()
</script>
