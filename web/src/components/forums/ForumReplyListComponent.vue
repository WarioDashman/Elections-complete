<template>
    <div class="flex flex-col gap-3">
        <div
            v-for="reply in replies"
            :key="reply.id"
            :class="[
                'border rounded-xl p-4 flex flex-col gap-3 transition-colors',
                isOwn(reply) ? 'border-[var(--primary-text)]/20 bg-[var(--primary-tint)]' : 'border-[var(--color-border)]'
            ]"
        >
            <div class="flex items-center gap-3">
                <div
                    :class="[
                        'w-7 h-7 rounded-full flex items-center justify-center shrink-0',
                        isOwn(reply) ? 'bg-[var(--primary)]' : 'bg-[var(--primary-tint)]'
                    ]"
                >
                    <span :class="['text-xs font-bold', isOwn(reply) ? 'text-white' : 'text-[var(--primary-text)]']">
                        {{ (reply.author?.name ?? 'A').charAt(0).toUpperCase() }}
                    </span>
                </div>
                <div class="flex items-center gap-2">
                    <span class="text-sm font-semibold text-[var(--color-heading)]">
                        {{ isOwn(reply) ? 'Jij' : (reply.author?.name ?? 'Anoniem') }}
                    </span>
                    <span v-if="isOwn(reply)" class="text-xs font-medium px-1.5 py-0.5 rounded bg-[var(--primary-tint)] text-[var(--primary-text)]">jouw reactie</span>
                </div>
                <span class="text-xs text-[var(--color-text-muted)] ml-auto">{{ formatDate(reply.dateCreated) }}</span>

                <!-- 3-dots menu (only for logged-in users on others' replies) -->
                <div v-if="isLoggedIn && !isOwn(reply)" class="relative ml-1" @click.stop>
                    <button
                        @click="toggleMenu(reply.id)"
                        class="w-7 h-7 flex items-center justify-center rounded-lg text-[var(--color-text-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-background-soft)] transition-colors"
                        title="Opties"
                    >
                        <i class="fas fa-ellipsis-vertical text-xs"></i>
                    </button>
                    <div
                        v-if="openMenuId === reply.id"
                        class="absolute right-0 top-8 z-20 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-lg py-1 min-w-[140px]"
                    >
                        <button
                            @click="onReport(reply.id)"
                            class="w-full text-left px-4 py-2 text-sm text-[var(--color-danger-text)] hover:bg-[var(--danger-bg-hover)] flex items-center gap-2 transition-colors"
                        >
                            <i class="fas fa-flag text-xs"></i>
                            Melden
                        </button>
                    </div>
                </div>
            </div>

            <p class="text-sm text-[var(--color-text)] leading-relaxed pl-10">{{ reply.content }}</p>

            <div class="pl-10 flex items-center">
                <button
                    @click="handleLikeClick(reply.id)"
                    :title="isLoggedIn ? (reply.likedByMe ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                    :class="[
                        'flex items-center gap-1.5 text-xs font-medium rounded-lg px-3 py-1.5 transition-all duration-150',
                        reply.likedByMe
                            ? 'bg-red-500/10 text-[var(--color-danger-text)] hover:bg-red-500/20'
                            : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-background-soft)]',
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

        <p v-if="!replies.length" class="text-sm text-[var(--color-text-muted)] text-center py-4">
            Nog geen reacties. Wees de eerste!
        </p>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import type { Reply } from '@/types'
import { formatDate } from '@/utils/formatters'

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

onMounted(() => window.addEventListener('click', closeMenus))
onUnmounted(() => window.removeEventListener('click', closeMenus))
</script>
