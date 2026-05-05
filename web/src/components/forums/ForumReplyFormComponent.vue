<template>
    <div class="flex flex-col gap-4">
        <h3 class="text-sm font-bold text-gray-700">Plaats een reactie</h3>
        <input
            v-model="author"
            type="text"
            placeholder="Jouw naam (optioneel)"
            class="w-full border border-gray-200 rounded-lg px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[#15365f]"
        />
        <textarea
            v-model="content"
            rows="4"
            placeholder="Schrijf hier je reactie..."
            class="w-full border border-gray-200 rounded-lg px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[#15365f] resize-none"
        ></textarea>
        <div class="flex items-center gap-3">
            <button
                @click="handleSubmit"
                :disabled="isSubmitting || !content.trim()"
                class="px-5 py-2 bg-[#15365f] text-white text-sm font-medium rounded-lg hover:bg-[#1c4a80] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
                {{ isSubmitting ? 'Versturen...' : 'Verstuur reactie' }}
            </button>
            <p v-if="submitError" class="text-xs text-red-500">{{ submitError }}</p>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
    isSubmitting: boolean
    submitError: string | null
}>()

const emit = defineEmits<{
    submit: [payload: { author: string; content: string }]
}>()

const author = ref('')
const content = ref('')

function handleSubmit() {
    if (!content.value.trim()) return
    emit('submit', { author: author.value, content: content.value })
    author.value = ''
    content.value = ''
}
</script>
