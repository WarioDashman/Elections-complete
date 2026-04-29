<template>
    <div class="flex flex-col gap-4">
        <div
            v-for="reply in replies"
            :key="reply.id"
            class="border border-gray-100 rounded-xl p-4 flex flex-col gap-2"
        >
            <div class="flex items-center justify-between">
                <span class="text-sm font-semibold text-gray-800">{{ reply.author?.name ?? 'Anoniem' }}</span>
                <span class="text-xs text-gray-400">{{ formattedDate(reply.dateCreated) }}</span>
            </div>
            <p class="text-sm text-gray-600 leading-relaxed">{{ reply.content }}</p>
        </div>

        <p v-if="!replies.length" class="text-sm text-gray-400">Nog geen reacties. Wees de eerste!</p>
    </div>
</template>

<script setup lang="ts">
import type { Reply } from '@/types'

defineProps<{ replies: Reply[] }>()

function formattedDate(dateStr: string) {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}
</script>
