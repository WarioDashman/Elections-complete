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
            class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:border-[var(--primary)] hover:text-[var(--primary)] transition-colors bg-white cursor-pointer"
            :class="modelValue ? 'border-[var(--primary)] text-[var(--primary)] font-medium' : ''"
            @click="open = !open"
        >
            <i :class="icon ?? 'fas fa-filter'" class="text-xs"></i>
            <span>{{ modelValue || label || 'Filter' }}</span>
            <i
                class="fas fa-chevron-down text-xs transition-transform duration-200"
                :class="[open ? 'rotate-180' : '', modelValue ? 'text-[var(--accent)]' : 'text-gray-400']"
            ></i>
        </button>

        <div
            v-if="open"
            class="absolute top-full left-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[150px] z-20"
        >
            <button
                class="flex items-center w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="!modelValue ? 'font-semibold text-[var(--primary)]' : 'text-gray-500 hover:bg-gray-50'"
                @click="clear"
            >
                Alle
            </button>
            <div class="my-1 border-t border-gray-100"></div>
            <button
                v-for="option in options"
                :key="option"
                class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
                :class="option === modelValue ? 'font-semibold text-[var(--primary)] bg-[var(--primary)]/5' : 'text-gray-500 hover:bg-gray-50'"
                @click="select(option)"
            >
                {{ option }}
                <i v-if="option === modelValue" class="fas fa-check text-xs text-[var(--accent)]"></i>
            </button>
        </div>
    </div>
</template>
