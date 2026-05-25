<script setup lang="ts">
/**
 * Renders a list of string tags as pill badges.
 *
 * color variants:
 *   'blue' (default) → navy bg, used for languages, occupations
 *   'gold'           → gold bg, used for ideologies
 *   'gray'           → gray bg, used for neutral labels
 */
withDefaults(defineProps<{
    tags: string[]
    color?: 'blue' | 'gold' | 'gray'
}>(), {
    color: 'blue',
})
</script>

<template>
    <div class="flex flex-wrap gap-1.5">
        <span
            v-for="tag in tags"
            :key="tag"
            class="px-2.5 py-1 text-xs font-medium rounded-full"
            :class="{
                'bg-[var(--primary-tint)] text-[var(--primary-text)]': color === 'blue',
                'bg-[var(--accent)]/15 text-[#7a6330]': color === 'gold',
                'bg-[var(--color-background-soft)] text-[var(--color-text-muted)]':       color === 'gray',
            }"
        >
            {{ tag }}
        </span>
    </div>
</template>
