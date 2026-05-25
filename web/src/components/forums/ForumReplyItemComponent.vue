<script setup lang="ts">
import { ref } from 'vue'
import { formatDate } from '@/utils/formatters'
import type { Reply } from '@/types'

export interface ReplyNode extends Reply {
    children: ReplyNode[]
}

const props = defineProps<{
    reply: ReplyNode
    currentAccountId?: string | null
    isLoggedIn: boolean
    depth?: number
}>()

const emit = defineEmits<{
    toggleLike: [replyId: number]
    report: [replyId: number]
    requireLogin: []
    submitReply: [payload: { content: string; parentReplyId: number }]
}>()

const depth = props.depth ?? 0
const showReplyForm = ref(false)
const replyContent = ref('')
const isSubmitting = ref(false)

function isOwn(reply: Reply): boolean {
    return !!props.currentAccountId && reply.author?.id === props.currentAccountId
}

function handleLike() {
    if (!props.isLoggedIn) {
        emit('requireLogin')
    } else {
        emit('toggleLike', props.reply.id)
    }
}

function toggleReplyForm() {
    if (!props.isLoggedIn) {
        emit('requireLogin')
        return
    }
    showReplyForm.value = !showReplyForm.value
    if (!showReplyForm.value) replyContent.value = ''
}

async function submitNestedReply() {
    if (!replyContent.value.trim() || isSubmitting.value) return
    isSubmitting.value = true
    emit('submitReply', { content: replyContent.value.trim(), parentReplyId: props.reply.id })
    replyContent.value = ''
    showReplyForm.value = false
    isSubmitting.value = false
}
</script>

<template>
    <div :class="['flex flex-col gap-1', depth > 0 ? 'ml-8 pl-4 border-l-2 border-gray-100' : '']">
        <!-- Reply card -->
        <div
            :class="[
                'border rounded-xl p-4 flex flex-col gap-3 transition-colors',
                isOwn(reply) ? 'border-[#15365f]/20 bg-blue-50/40' : 'border-gray-100'
            ]"
        >
            <!-- Header row -->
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
                    <span v-if="isOwn(reply)" class="text-xs font-medium px-1.5 py-0.5 rounded bg-[#15365f]/10 text-[#15365f]">
                        jouw reactie
                    </span>
                    <span v-if="depth > 0" class="text-xs text-gray-400 italic">antwoord</span>
                </div>
                <span class="text-xs text-gray-400 ml-auto">{{ formatDate(reply.dateCreated) }}</span>

                <!-- 3-dots menu for others' replies -->
                <div v-if="isLoggedIn && !isOwn(reply)" class="relative ml-1" @click.stop>
                    <button
                        @click="$emit('report', reply.id)"
                        class="w-7 h-7 flex items-center justify-center rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 transition-colors"
                        title="Melden"
                    >
                        <i class="fas fa-flag text-xs"></i>
                    </button>
                </div>
            </div>

            <!-- Content -->
            <p class="text-sm text-gray-600 leading-relaxed pl-10">{{ reply.content }}</p>

            <!-- Actions -->
            <div class="pl-10 flex items-center gap-3">
                <!-- Like -->
                <button
                    @click="handleLike"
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

                <!-- Reply button -->
                <button
                    @click="toggleReplyForm"
                    class="flex items-center gap-1.5 text-xs font-medium text-gray-400 hover:text-[#15365f] hover:bg-[#15365f]/5 rounded-lg px-3 py-1.5 transition-all duration-150"
                >
                    <i class="fas fa-reply text-xs"></i>
                    Reageer
                </button>
            </div>
        </div>

        <!-- Inline reply form -->
        <div v-if="showReplyForm" class="ml-10 mt-1 mb-2">
            <div class="flex gap-3 items-start">
                <div class="w-6 h-6 rounded-full bg-[#15365f]/10 flex items-center justify-center shrink-0 mt-1">
                    <i class="fas fa-reply text-[#15365f] text-[10px]"></i>
                </div>
                <div class="flex-1 flex flex-col gap-2">
                    <textarea
                        v-model="replyContent"
                        rows="2"
                        :placeholder="`Antwoord op ${reply.author?.name ?? 'Anoniem'}…`"
                        class="w-full border border-gray-200 rounded-xl px-3 py-2 text-sm text-gray-700 focus:outline-none focus:ring-2 focus:ring-[#15365f]/30 focus:border-[#15365f] resize-none transition-colors"
                        @keydown.ctrl.enter="submitNestedReply"
                    ></textarea>
                    <div class="flex items-center gap-2">
                        <button
                            @click="submitNestedReply"
                            :disabled="isSubmitting || !replyContent.trim()"
                            class="px-4 py-1.5 bg-[#15365f] text-white text-xs font-semibold rounded-lg hover:bg-[#1c4a80] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                        >
                            {{ isSubmitting ? 'Versturen…' : 'Verstuur' }}
                        </button>
                        <button
                            @click="showReplyForm = false; replyContent = ''"
                            class="px-4 py-1.5 text-xs text-gray-500 hover:text-gray-700 rounded-lg hover:bg-gray-100 transition-colors"
                        >
                            Annuleren
                        </button>
                        <span class="text-xs text-gray-400 ml-auto hidden sm:block">Ctrl+Enter om te versturen</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Nested children (recursive) -->
        <ForumReplyItemComponent
            v-for="child in reply.children"
            :key="child.id"
            :reply="child"
            :current-account-id="currentAccountId"
            :is-logged-in="isLoggedIn"
            :depth="depth + 1"
            @toggle-like="$emit('toggleLike', $event)"
            @report="$emit('report', $event)"
            @require-login="$emit('requireLogin')"
            @submit-reply="$emit('submitReply', $event)"
        />
    </div>
</template>
