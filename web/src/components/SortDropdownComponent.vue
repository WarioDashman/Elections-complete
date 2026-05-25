<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

export interface SortOption {
    value: string
    label: string
    icon: string
}

const props = defineProps<{
    modelValue: string
    options: SortOption[]
}>()

const emit = defineEmits<{
    'update:modelValue': [value: string]
}>()

const open = ref(false)

const currentLabel = () => props.options.find(o => o.value === props.modelValue)?.label ?? 'Sorteren'

function select(value: string) {
    emit('update:modelValue', value)
    open.value = false
}

function closeMenu() { open.value = false }
onMounted(() => window.addEventListener('click', closeMenu))
onUnmounted(() => window.removeEventListener('click', closeMenu))
</script>

<template>
    <div class="relative" @click.stop>
        <button
            class="flex items-center gap-2 px-3 py-2 border border-[var(--color-border)] rounded-lg text-sm text-[var(--color-text)] hover:border-[var(--primary-text)] hover:text-[var(--primary-text)] transition-colors bg-[var(--surface-card)] cursor-pointer"
            @click="open = !open"
        >
            <i class="fas fa-arrow-down-wide-short text-xs"></i>
            <span>{{ currentLabel() }}</span>
            <i
                class="fas fa-chevron-down text-xs text-[var(--color-text-muted)] transition-transform duration-200"
                :class="open ? 'rotate-180' : ''"
            ></i>
        </button>

        <div
            v-if="open"
            class="absolute top-full right-0 mt-1.5 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-lg py-1 min-w-[170px] z-20"
        >
            <button
                v-for="option in options"
                :key="option.value"
                class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="modelValue === option.value ? 'font-semibold text-[var(--primary-text)] bg-[var(--primary-tint)]' : 'text-[var(--color-text-muted)] hover:bg-[var(--surface)]'"
                @click="select(option.value)"
            >
                <span class="flex items-center gap-2">
                    <i :class="['text-xs text-[var(--color-text-muted)]', option.icon]"></i>
                    {{ option.label }}
                </span>
                <i v-if="modelValue === option.value" class="fas fa-check text-xs text-[var(--accent)]"></i>
            </button>
        </div>
    </div>
</template>
