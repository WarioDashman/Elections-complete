<template>
    <div class="flex flex-col gap-4">
        <h3 class="text-sm font-bold text-gray-500 uppercase tracking-wider">Jouw reactie</h3>
        <textarea
            v-model="content"
            rows="4"
            placeholder="Schrijf hier je reactie..."
            class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm text-gray-700 focus:outline-none focus:ring-2 focus:ring-[#15365f]/30 focus:border-[#15365f] resize-none transition-colors"
        ></textarea>
        <div class="flex items-center gap-3">
            <button
                @click="handleSubmit"
                :disabled="isSubmitting || !content.trim()"
                class="px-5 py-2 bg-[#15365f] text-white text-sm font-semibold rounded-lg hover:bg-[#1c4a80] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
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
