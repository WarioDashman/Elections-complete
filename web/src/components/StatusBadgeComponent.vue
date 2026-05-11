<script setup lang="ts">
/**
 * Elected / not-elected status pill.
 *
 * variant="light" (default) → used on white card backgrounds
 * variant="dark"            → used on the navy hero banner (semi-transparent)
 */
withDefaults(defineProps<{
    elected: boolean
    variant?: 'light' | 'dark'
}>(), {
    variant: 'light',
})
</script>

<template>
    <span
        class="inline-flex items-center gap-1 text-sm font-medium px-3 py-1 rounded-full"
        :class="variant === 'dark'
            ? (elected ? 'bg-green-500/20 text-green-300' : 'bg-white/10 text-white/60')
            : (elected ? 'bg-green-100 text-green-700'   : 'bg-gray-100 text-gray-500')"
    >
        <span v-if="elected">✓</span>
        {{ elected ? 'Gekozen' : 'Niet gekozen' }}
    </span>
</template>
