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

                <!-- 3-dots menu (only for logged-in users on others' replies) -->
                <div v-if="isLoggedIn && !isOwn(reply)" class="relative ml-1" @click.stop>
                    <button
                        @click="toggleMenu(reply.id)"
                        class="w-7 h-7 flex items-center justify-center rounded-lg text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors"
                        title="Opties"
                    >
                        <i class="fas fa-ellipsis-v text-xs"></i>
                    </button>
                    <div
                        v-if="openMenuId === reply.id"
                        class="absolute right-0 top-8 z-20 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[140px]"
                    >
                        <button
                            @click="onReport(reply.id)"
                            class="w-full text-left px-4 py-2 text-sm text-red-500 hover:bg-red-50 flex items-center gap-2 transition-colors"
                        >
                            <i class="fas fa-flag text-xs"></i>
                            Melden
                        </button>
                    </div>
                </div>
            </div>

            <p class="text-sm text-gray-600 leading-relaxed pl-10">{{ reply.content }}</p>

            <div class="pl-10 flex items-center">
                <button
                    @click="handleLikeClick(reply.id)"
                    :title="isLoggedIn ? (reply.likedByMe ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                    :class="[
                        'flex items-center gap-1.5 text-xs font-medium rounded-lg px-3 py-1.5 transition-all duration-150',
                        reply.likedByMe
                            ? 'bg-red-50 text-red-500 hover:bg-red-100'
                            : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100',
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
import { ref, onMounted, onUnmounted } from 'vue'
import type { Reply } from '@/types'

const props = defineProps<{
    replies: Reply[]
    currentAccountId?: string | null
    isLoggedIn: boolean
}>()

const emit = defineEmits<{
    toggleLike: [replyId: number]
    report: [replyId: number]
    requireLogin: []
}>()

const openMenuId = ref<number | null>(null)

function toggleMenu(replyId: number) {
    openMenuId.value = openMenuId.value === replyId ? null : replyId
}

function closeMenus() {
    openMenuId.value = null
}

function onReport(replyId: number) {
    openMenuId.value = null
    emit('report', replyId)
}

function handleLikeClick(replyId: number) {
    if (!props.isLoggedIn) {
        emit('requireLogin')
    } else {
        emit('toggleLike', replyId)
    }
}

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

onMounted(() => window.addEventListener('click', closeMenus))
onUnmounted(() => window.removeEventListener('click', closeMenus))
</script>
