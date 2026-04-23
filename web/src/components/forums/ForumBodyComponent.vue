<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6">
        <h2 class="text-base font-bold text-gray-800 mb-4">Discussie</h2>
        <p class="text-sm text-gray-600 leading-relaxed">{{ description }}</p>
    </div>
</template>

<script setup lang="ts">
defineProps<{ description: string }>()
</script>
