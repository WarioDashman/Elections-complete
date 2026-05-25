<script setup lang="ts">
/**
 * White info card with an uppercase section header.
 *
 * Two usage modes:
 *
 * 1. Key-value rows (pass `items` prop):
 *    <InfoCardComponent title="Feiten" :items="[{label:'Partij', value:'VVD'}]" />
 *
 * 2. Custom content (use the default slot):
 *    <InfoCardComponent title="Talen">
 *        <TagListComponent :tags="candidate.languages" />
 *    </InfoCardComponent>
 */

export interface InfoItem {
    label: string
    value: string | number | null | undefined
    valueClass?: string   // optional extra class on the value span
    hidden?: boolean      // skip this row entirely when true
}

withDefaults(defineProps<{
    title: string
    items?: InfoItem[]
    /** Extra classes on the outer card div (e.g. "md:col-span-2") */
    class?: string
}>(), {
    items: () => [],
})
</script>

<template>
    <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-5 shadow-sm" :class="$props.class">
        <h2 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-3">{{ title }}</h2>

        <!-- Key-value rows -->
        <div v-if="items?.length" class="flex flex-col gap-2.5">
            <template v-for="item in items" :key="item.label">
                <div v-if="!item.hidden && item.value != null && item.value !== ''" class="flex justify-between text-sm">
                    <span class="text-[var(--color-text-muted)]">{{ item.label }}</span>
                    <span class="font-medium text-[var(--color-heading)]" :class="item.valueClass">{{ item.value }}</span>
                </div>
            </template>
        </div>

        <!-- Custom content slot -->
        <slot />
    </div>
</template>
