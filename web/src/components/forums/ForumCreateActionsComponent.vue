<template>
    <div class="flex flex-col gap-3 pt-2">
        <p v-if="submitError" class="text-sm text-red-500">{{ submitError }}</p>
        <div class="flex items-center gap-3">
            <button
                type="submit"
                :disabled="isSubmitting"
                class="px-6 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-lg hover:bg-[var(--primary-hover)] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
                {{ isSubmitting ? 'Publiceren...' : 'Publiceer onderwerp' }}
            </button>
            <button
                type="button"
                @click="emit('cancel')"
                class="px-5 py-2.5 text-sm font-medium text-[var(--color-text-muted)] hover:text-[var(--color-text)] transition-colors"
            >
                Annuleren
            </button>
        </div>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    isSubmitting: boolean
    submitError: string | null
}>()

const emit = defineEmits<{
    cancel: []
}>()
</script>
