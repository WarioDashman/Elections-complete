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
        class="flex items-center justify-center py-20 text-[var(--color-text-muted)]"
    >
        <span class="animate-pulse">{{ message ?? 'Laden…' }}</span>
    </div>

    <!-- Error -->
    <div
        v-else-if="variant === 'error' && message"
        class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-[var(--color-error-bg)] text-[var(--color-error-text)] rounded-r"
    >
        {{ message }}
    </div>
</template>
