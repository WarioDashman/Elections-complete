<script setup lang="ts">
import { computed } from 'vue'
import type { Reply } from '@/types'
import ForumReplyItemComponent, { type ReplyNode } from './ForumReplyItemComponent.vue'

const props = defineProps<{
    replies: Reply[]
    currentAccountId?: string | null
    isLoggedIn: boolean
}>()

const emit = defineEmits<{
    toggleLike: [replyId: number]
    report: [replyId: number]
    requireLogin: []
    submitReply: [payload: { content: string; parentReplyId?: number | null }]
}>()

/** Build a tree from the flat reply list. */
const replyTree = computed<ReplyNode[]>(() => {
    const map = new Map<number, ReplyNode>()
    const roots: ReplyNode[] = []

    for (const r of props.replies) {
        map.set(r.id, { ...r, children: [] })
    }

    for (const r of props.replies) {
        const node = map.get(r.id)!
        if (r.parentReplyId != null && map.has(r.parentReplyId)) {
            map.get(r.parentReplyId)!.children.push(node)
        } else {
            roots.push(node)
        }
    }

    return roots
})
</script>

<template>
    <div class="flex flex-col gap-3">
        <ForumReplyItemComponent
            v-for="node in replyTree"
            :key="node.id"
            :reply="node"
            :current-account-id="currentAccountId"
            :is-logged-in="isLoggedIn"
            :depth="0"
            @toggle-like="emit('toggleLike', $event)"
            @report="emit('report', $event)"
            @require-login="emit('requireLogin')"
            @submit-reply="emit('submitReply', $event)"
        />

        <p v-if="!replies.length" class="text-sm text-gray-400 text-center py-4">
            Nog geen reacties. Wees de eerste!
        </p>
    </div>
</template>
