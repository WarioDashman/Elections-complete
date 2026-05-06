<template>
    <div class="flex flex-col gap-3">
        <div
            v-for="reply in replies"
            :key="reply.id"
            :class="[
                'border rounded-xl p-4 flex flex-col gap-3 transition-colors',
                isOwn(reply) ? 'border-[#15365f]/20 bg-blue-50/40' : 'border-gray-100'
            ]"
        >
            <div class="flex items-center gap-3">
                <div
                    :class="[
                        'w-7 h-7 rounded-full flex items-center justify-center shrink-0',
                        isOwn(reply) ? 'bg-[#15365f]' : 'bg-[#15365f]/10'
                    ]"
                >
                    <span :class="['text-xs font-bold', isOwn(reply) ? 'text-white' : 'text-[#15365f]']">
                        {{ (reply.author?.name ?? 'A').charAt(0).toUpperCase() }}
                    </span>
                </div>
                <div class="flex items-center gap-2">
                    <span class="text-sm font-semibold text-gray-800">
                        {{ isOwn(reply) ? 'Jij' : (reply.author?.name ?? 'Anoniem') }}
                    </span>
                    <span v-if="isOwn(reply)" class="text-xs font-medium px-1.5 py-0.5 rounded bg-[#15365f]/10 text-[#15365f]">jouw reactie</span>
                </div>
                <span class="text-xs text-gray-400 ml-auto">{{ formattedDate(reply.dateCreated) }}</span>
            </div>

            <p class="text-sm text-gray-600 leading-relaxed pl-10">{{ reply.content }}</p>

            <div class="pl-10 flex items-center">
                <button
                    @click="$emit('toggleLike', reply.id)"
                    :disabled="!isLoggedIn"
                    :title="isLoggedIn ? (reply.likedByMe ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                    :class="[
                        'flex items-center gap-1.5 text-xs font-medium rounded-lg px-3 py-1.5 transition-all duration-150',
                        reply.likedByMe
                            ? 'bg-red-50 text-red-500 hover:bg-red-100'
                            : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100',
                        !isLoggedIn && 'cursor-default opacity-60'
                    ]"
                >
                    <svg
                        :class="['w-3.5 h-3.5', reply.likedByMe ? 'scale-110' : '']"
                        :fill="reply.likedByMe ? 'currentColor' : 'none'"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                    >
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                    </svg>
                    <span>{{ reply.likeCount }}</span>
                </button>
            </div>
        </div>

        <p v-if="!replies.length" class="text-sm text-gray-400 text-center py-4">
            Nog geen reacties. Wees de eerste!
        </p>
    </div>
</template>

<script setup lang="ts">
import type { Reply } from '@/types'

const props = defineProps<{
    replies: Reply[]
    currentAccountId?: string | null
    isLoggedIn: boolean
}>()

defineEmits<{ toggleLike: [replyId: number] }>()

function isOwn(reply: Reply): boolean {
    return !!props.currentAccountId && reply.author?.id === props.currentAccountId
}

function formattedDate(dateStr: string) {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}
</script>
