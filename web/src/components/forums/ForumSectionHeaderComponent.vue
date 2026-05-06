<template>
    <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
            <span class="w-1 h-5 bg-[#15365f] rounded-full"></span>
            <h2 class="text-lg font-bold text-gray-800">{{ title }}</h2>
        </div>
        <span v-if="count !== undefined" class="text-sm text-gray-400">{{ count }} resultaten</span>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    title: string
    count?: number
}>()
</script>
