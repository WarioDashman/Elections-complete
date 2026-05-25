<script setup lang="ts">
/**
 * Universal loading indicator.
 *
 * Sizes:
 *  - 'sm'  → small inline use (inside panels, table rows)
 *  - 'md'  → default, section-level (inside a card or content area)
 *  - 'lg'  → full-page loading states
 */
withDefaults(defineProps<{
    message?: string
    size?: 'sm' | 'md' | 'lg'
}>(), {
    message: 'Laden…',
    size: 'md',
})
</script>

<template>
    <div
        class="flex flex-col items-center justify-center gap-3"
        :class="{
            'py-3':  size === 'sm',
            'py-12': size === 'md',
            'py-24': size === 'lg',
        }"
    >
        <i
            class="fas fa-spinner fa-spin text-[var(--primary-text)]"
            :class="{
                'text-sm':  size === 'sm',
                'text-2xl': size === 'md',
                'text-4xl': size === 'lg',
            }"
        ></i>
        <span
            class="text-[var(--color-text-muted)]"
            :class="{
                'text-xs': size === 'sm',
                'text-sm': size === 'md',
                'text-base': size === 'lg',
            }"
        >{{ message }}</span>
    </div>
</template>
