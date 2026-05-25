<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8">
        <h2 class="text-base font-bold text-[var(--primary-text)] mb-6 flex items-center gap-2">
            <i class="fas fa-chart-bar text-sm"></i> Activiteit
        </h2>
        <div class="grid grid-cols-3 gap-4">
            <div class="text-center p-4 rounded-xl bg-[var(--surface)]">
                <p class="text-2xl font-bold text-[var(--primary-text)]">{{ forumsCount }}</p>
                <p class="text-xs text-[var(--color-text-muted)] mt-1 uppercase tracking-wider">Onderwerpen</p>
            </div>
            <div class="text-center p-4 rounded-xl bg-[var(--surface)]">
                <p class="text-2xl font-bold text-[var(--primary-text)]">{{ repliesCount }}</p>
                <p class="text-xs text-[var(--color-text-muted)] mt-1 uppercase tracking-wider">Reacties</p>
            </div>
            <div class="text-center p-4 rounded-xl bg-[var(--surface)]">
                <p class="text-2xl font-bold text-[var(--accent)]">{{ likesCount }}</p>
                <p class="text-xs text-[var(--color-text-muted)] mt-1 uppercase tracking-wider">Likes gegeven</p>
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
