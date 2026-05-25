<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const props = defineProps<{
    modelValue: string
    options: string[]
    label?: string
    icon?: string
}>()

const emit = defineEmits<{
    'update:modelValue': [value: string]
}>()

const open = ref(false)

function select(option: string) {
    emit('update:modelValue', option === props.modelValue ? '' : option)
    open.value = false
}

function clear() {
    emit('update:modelValue', '')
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
            :class="modelValue ? 'border-[var(--primary-text)] text-[var(--primary-text)] font-medium' : ''"
            @click="open = !open"
        >
            <i :class="icon ?? 'fas fa-filter'" class="text-xs"></i>
            <span>{{ modelValue || label || 'Filter' }}</span>
            <i
                class="fas fa-chevron-down text-xs transition-transform duration-200"
                :class="[open ? 'rotate-180' : '', modelValue ? 'text-[var(--accent)]' : 'text-[var(--color-text-muted)]']"
            ></i>
        </button>

        <div
            v-if="open"
            class="absolute top-full left-0 mt-1.5 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-lg py-1 min-w-[150px] z-20"
        >
            <button
                class="flex items-center w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="!modelValue ? 'font-semibold text-[var(--primary-text)]' : 'text-[var(--color-text-muted)] hover:bg-[var(--surface)]'"
                @click="clear"
            >
                Alle
            </button>
            <div class="my-1 border-t border-[var(--color-border)]"></div>
            <button
                v-for="option in options"
                :key="option"
                class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="option === modelValue ? 'font-semibold text-[var(--primary-text)] bg-[var(--primary-tint)]' : 'text-[var(--color-text-muted)] hover:bg-[var(--surface)]'"
                @click="select(option)"
            >
                {{ option }}
                <i v-if="option === modelValue" class="fas fa-check text-xs text-[var(--accent)]"></i>
            </button>
        </div>
    </div>
</template>
