<script setup lang="ts">
/**
 * Unified loading / error display used across views.
 *
 * variant="loading" → centered pulsing "Laden…" text
 * variant="error"   → amber left-border error banner
 */
defineProps<{
    variant: 'loading' | 'error'
    message?: string | null
}>()
</script>

<template>
    <!-- Loading -->
    <div
        v-if="variant === 'loading'"
        class="flex items-center justify-center py-20 text-[#6b7280]"
    >
        <span class="animate-pulse">{{ message ?? 'Laden…' }}</span>
    </div>

    <!-- Error -->
    <div
        v-else-if="variant === 'error' && message"
        class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r"
    >
        {{ message }}
    </div>
</template>
