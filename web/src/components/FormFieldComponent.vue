<script setup lang="ts">
import { ref } from 'vue'

/**
 * A labeled form field (input + validation error) with optional password toggle.
 *
 * <FormFieldComponent label="E-mailadres" type="email" v-model="email" :error="errors.email" />
 * <FormFieldComponent label="Wachtwoord"  type="password" v-model="pw" :error="errors.pw" />
 */
const props = withDefaults(defineProps<{
    label: string
    modelValue: string
    type?: 'text' | 'email' | 'password'
    error?: string | null
    maxlength?: number
    placeholder?: string
}>(), {
    type: 'text',
})

const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

// Only relevant when type === 'password'
const showPassword = ref(false)
const inputType = () => props.type === 'password' && showPassword.value ? 'text' : props.type
</script>

<template>
    <div class="flex flex-col gap-1.5">
        <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">{{ label }}</label>

        <div class="relative">
            <input
                :type="inputType()"
                :value="modelValue"
                :maxlength="maxlength"
                :placeholder="placeholder"
                class="w-full border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--primary-text)] transition-colors"
                :class="type === 'password' ? 'pr-10' : ''"
                @input="emit('update:modelValue', ($event.target as HTMLInputElement).value)"
            />
            <button
                v-if="type === 'password'"
                type="button"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-[var(--color-text-muted)] hover:text-[var(--color-text)]"
                @click="showPassword = !showPassword"
            >
                <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'" class="text-xs"></i>
            </button>
        </div>

        <p v-if="error" class="text-xs text-red-500">{{ error }}</p>
    </div>
</template>
