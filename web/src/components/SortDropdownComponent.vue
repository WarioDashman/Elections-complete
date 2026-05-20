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
            class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:border-[var(--primary)] hover:text-[var(--primary)] transition-colors bg-white cursor-pointer"
            @click="open = !open"
        >
            <i class="fas fa-arrow-down-wide-short text-xs"></i>
            <span>{{ currentLabel() }}</span>
            <i
                class="fas fa-chevron-down text-xs text-gray-400 transition-transform duration-200"
                :class="open ? 'rotate-180' : ''"
            ></i>
        </button>

        <div
            v-if="open"
            class="absolute top-full right-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[170px] z-20"
        >
            <button
                v-for="option in options"
                :key="option.value"
                class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="modelValue === option.value ? 'font-semibold text-[var(--primary)] bg-[var(--primary)]/5' : 'text-gray-500 hover:bg-gray-50'"
                @click="select(option.value)"
            >
                <span class="flex items-center gap-2">
                    <i :class="['text-xs text-gray-400', option.icon]"></i>
                    {{ option.label }}
                </span>
                <i v-if="modelValue === option.value" class="fas fa-check text-xs text-[var(--accent)]"></i>
            </button>
        </div>
    </div>
</template>
