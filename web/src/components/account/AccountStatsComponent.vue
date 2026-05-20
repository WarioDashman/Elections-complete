<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[var(--primary)] mb-6 flex items-center gap-2">
            <i class="fas fa-chart-bar text-sm"></i> Activiteit
        </h2>
        <div class="grid grid-cols-3 gap-4">
            <div class="text-center p-4 rounded-xl bg-gray-50">
                <p class="text-2xl font-bold text-[var(--primary)]">{{ forumsCount }}</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Onderwerpen</p>
            </div>
            <div class="text-center p-4 rounded-xl bg-gray-50">
                <p class="text-2xl font-bold text-[var(--primary)]">{{ repliesCount }}</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Reacties</p>
            </div>
            <div class="text-center p-4 rounded-xl bg-gray-50">
                <p class="text-2xl font-bold text-[var(--accent)]">{{ likesCount }}</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Likes gegeven</p>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    forumsCount: number
    repliesCount: number
    likesCount: number
}>()
</script>
