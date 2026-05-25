<template>
    <div class="flex flex-col gap-4">
        <h3 class="text-sm font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Jouw reactie</h3>
        <textarea
            v-model="content"
            rows="4"
            placeholder="Schrijf hier je reactie..."
            class="w-full border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-text)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] resize-none transition-colors bg-[var(--input-bg)]"
        ></textarea>
        <div class="flex items-center gap-3">
            <button
                @click="handleSubmit"
                :disabled="isSubmitting || !content.trim()"
                class="px-5 py-2 bg-[var(--primary)] text-white text-sm font-semibold rounded-lg hover:bg-[var(--primary-hover)] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
                {{ isSubmitting ? 'Versturen...' : 'Verstuur reactie' }}
            </button>
            <p v-if="submitError" class="text-xs text-red-500">{{ submitError }}</p>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

defineProps<{
    isSubmitting: boolean
    submitError: string | null
}>()

const emit = defineEmits<{
    submit: [payload: { content: string }]
}>()

const content = ref('')

function handleSubmit() {
    if (!content.value.trim()) return
    emit('submit', { content: content.value })
    content.value = ''
}
</script>
