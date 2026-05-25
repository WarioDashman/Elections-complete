<script setup lang="ts">
defineProps<{
    modelValue: string
    placeholder?: string
}>()

const emit = defineEmits<{
    'update:modelValue': [value: string]
}>()
</script>

<template>
    <div class="relative">
        <i class="fas fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-text-muted)] text-xs pointer-events-none"></i>
        <input
            :value="modelValue"
            @input="emit('update:modelValue', ($event.target as HTMLInputElement).value)"
            type="search"
            :placeholder="placeholder ?? 'Zoeken…'"
            class="w-full pl-8 pr-4 py-2 border border-[var(--input-border)] rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--primary-text)] transition-colors bg-[var(--input-bg)]"
        />
    </div>
</template>
