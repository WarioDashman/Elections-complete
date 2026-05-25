<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { formatDate } from '@/utils/formatters'
import type { Reply } from '@/types'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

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

const router = useRouter()
const depth = props.depth ?? 0
const showReplyForm = ref(false)
const replyContent = ref('')
const isSubmitting = ref(false)

function isOwn(reply: Reply): boolean {
    return !!props.currentAccountId && reply.author?.id === props.currentAccountId
}

function handleLike() {
    if (!props.isLoggedIn) emit('requireLogin')
    else emit('toggleLike', props.reply.id)
}

function toggleReplyForm() {
    if (!props.isLoggedIn) { emit('requireLogin'); return }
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

const hasChildren = props.reply.children.length > 0
</script>

<template>
    <div class="flex gap-3">

        <!-- ── Left spine (dot + line) ────────────────────────────── -->
        <div class="flex flex-col items-center shrink-0" style="width:20px">
            <!-- Dot -->
            <div
                :class="[
                    'rounded-full shrink-0 mt-2.5',
                    depth === 0
                        ? 'w-2.5 h-2.5 bg-[var(--primary-text)]'
                        : 'w-2 h-2 bg-[var(--accent)]'
                ]"
            />
            <!-- Vertical line — only when there are children or an inline form is open -->
            <div
                v-if="hasChildren || showReplyForm"
                class="w-px flex-1 mt-1 bg-[var(--color-border)]"
            />
        </div>

        <!-- ── Right: content + children ──────────────────────────── -->
        <div class="flex-1 min-w-0 pb-1">

            <!-- Reply card -->
            <div
                :class="[
                    'rounded-xl px-4 py-3 flex flex-col gap-2 mb-1',
                    isOwn(reply)
                        ? 'bg-[var(--primary-tint)] border border-[var(--primary-text)]/15'
                        : 'bg-[var(--surface-card)] border border-[var(--color-border)]'
                ]"
            >
                <!-- Header -->
                <div class="flex items-center gap-2 flex-wrap">
                    <button
                        v-if="reply.author && !isOwn(reply)"
                        @click.stop="router.push({ name: 'UserProfile', params: { id: reply.author.id } })"
                        class="flex items-center gap-1.5 cursor-pointer group"
                    >
                        <UserAvatarComponent
                            :name="reply.author?.name"
                            :avatar-url="reply.author?.avatarUrl"
                            :profile-color="reply.author?.profileColor"
                            size="sm"
                        />
                        <span class="text-sm font-semibold text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors">
                            {{ reply.author?.name ?? 'Anoniem' }}
                        </span>
                    </button>
                    <div v-else-if="reply.author && isOwn(reply)" class="flex items-center gap-1.5">
                        <UserAvatarComponent
                            :name="reply.author?.name"
                            :avatar-url="reply.author?.avatarUrl"
                            :profile-color="reply.author?.profileColor"
                            size="sm"
                        />
                    </div>
                    <span v-else class="text-sm font-semibold text-[var(--color-heading)]">
                        {{ isOwn(reply) ? 'Jij' : (reply.author?.name ?? 'Anoniem') }}
                    </span>
                    <span v-if="isOwn(reply)" class="text-xs px-1.5 py-0.5 rounded bg-[var(--primary-tint)] text-[var(--primary-text)]">
                        jouw reactie
                    </span>
                    <span class="text-xs text-[var(--color-text-muted)] ml-auto">{{ formatDate(reply.dateCreated) }}</span>

                    <!-- Report -->
                    <button
                        v-if="isLoggedIn && !isOwn(reply)"
                        @click.stop="$emit('report', reply.id)"
                        class="w-6 h-6 flex items-center justify-center rounded text-[var(--color-text-muted)] hover:text-[var(--color-danger-text)] hover:bg-[var(--danger-bg-hover)] transition-colors"
                        title="Melden"
                    >
                        <i class="fas fa-flag text-[10px]"></i>
                    </button>
                </div>

                <!-- Content -->
                <p class="text-sm text-[var(--color-text)] leading-relaxed pl-8">{{ reply.content }}</p>

                <!-- Actions -->
                <div class="pl-8 flex items-center gap-2">
                    <button
                        @click="handleLike"
                        :class="[
                            'flex items-center gap-1.5 text-xs font-medium rounded-lg px-2.5 py-1 transition-all',
                            reply.likedByMe
                                ? 'bg-red-500/10 text-[var(--color-danger-text)] hover:bg-red-500/20'
                                : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-background-soft)]'
                        ]"
                    >
                        <svg :class="['w-3 h-3', reply.likedByMe ? 'scale-110' : '']"
                             :fill="reply.likedByMe ? 'currentColor' : 'none'"
                             stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"/>
                        </svg>
                        {{ reply.likeCount }}
                    </button>

                    <button
                        @click="toggleReplyForm"
                        class="flex items-center gap-1.5 text-xs font-medium text-[var(--color-text-muted)] hover:text-[var(--primary-text)] hover:bg-[var(--primary-tint)] rounded-lg px-2.5 py-1 transition-all"
                    >
                        <i class="fas fa-reply text-[10px]"></i>
                        Reageer
                    </button>
                </div>
            </div>

            <!-- Inline reply form -->
            <div v-if="showReplyForm" class="mb-3 pl-1">
                <div class="flex flex-col gap-2">
                    <textarea
                        v-model="replyContent"
                        rows="2"
                        :placeholder="`Antwoord op ${reply.author?.name ?? 'Anoniem'}…`"
                        class="w-full border border-[var(--input-border)] bg-[var(--input-bg)] rounded-xl px-3 py-2 text-sm text-[var(--color-text)] focus:outline-none focus:ring-2 focus:ring-[var(--accent)]/30 focus:border-[var(--input-border-focus)] resize-none transition-colors"
                        @keydown.ctrl.enter="submitNestedReply"
                    ></textarea>
                    <div class="flex items-center gap-2">
                        <button
                            @click="submitNestedReply"
                            :disabled="isSubmitting || !replyContent.trim()"
                            class="px-3 py-1.5 bg-[var(--primary)] text-white text-xs font-semibold rounded-lg hover:bg-[var(--primary-hover)] disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                        >
                            {{ isSubmitting ? 'Versturen…' : 'Verstuur' }}
                        </button>
                        <button
                            @click="showReplyForm = false; replyContent = ''"
                            class="px-3 py-1.5 text-xs text-[var(--color-text-muted)] hover:text-[var(--color-text)] rounded-lg hover:bg-[var(--color-background-soft)] transition-colors"
                        >
                            Annuleren
                        </button>
                        <span class="text-xs text-[var(--color-text-muted)] ml-auto hidden sm:block">Ctrl+Enter</span>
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
    </div>
</template>
