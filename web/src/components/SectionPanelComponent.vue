<script setup lang="ts">
/**
 * White panel card used on the My Account page (and anywhere a titled section
 * card is needed).
 *
 * <SectionPanelComponent icon="fas fa-comments" title="Mijn onderwerpen" :count="forums.length">
 *     ... content ...
 * </SectionPanelComponent>
 */
withDefaults(defineProps<{
    icon: string          // Font Awesome class, e.g. "fas fa-comments"
    title: string
    count?: number | null // optional count shown on the right
    iconClass?: string    // extra class on the icon, e.g. "text-[#C3A456]"
}>(), {
    iconClass: '',
})
</script>

<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8">
        <h2 class="text-base font-bold text-[var(--primary-text)] mb-6 flex items-center gap-2">
            <i :class="[icon, 'text-sm', iconClass]"></i>
            {{ title }}
            <span v-if="count != null" class="ml-auto text-xs font-normal text-[var(--color-text-muted)]">
                {{ count }} totaal
            </span>
        </h2>

        <slot />
    </div>
</template>
