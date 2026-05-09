<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-reply text-sm"></i> Mijn reacties
            <span class="ml-auto text-xs font-normal text-gray-400">{{ replies.length }} totaal</span>
        </h2>

        <div v-if="loading" class="text-sm text-gray-400 py-4">Laden…</div>

        <div v-else-if="!replies.length" class="text-center py-8 text-gray-400 text-sm">
            Je hebt nog geen reacties geplaatst.
        </div>

        <div v-else class="flex flex-col divide-y divide-gray-50">
            <RouterLink
                v-for="reply in visibleReplies"
                :key="reply.id"
                :to="`/forums/${reply.forumId}`"
                class="flex items-start justify-between py-3 no-underline group"
            >
                <div class="flex-1 min-w-0 pr-4">
                    <p class="text-sm text-gray-700 line-clamp-2 group-hover:text-[#15365F] transition-colors">{{ reply.content }}</p>
                    <p class="text-xs text-gray-400 mt-1">{{ formatDate(reply.dateCreated) }}</p>
                </div>
                <div class="flex items-center gap-1 shrink-0 text-xs text-gray-400">
                    <i class="fas fa-heart"></i> {{ reply.likeCount }}
                </div>
            </RouterLink>
        </div>

        <button
            v-if="replies.length > PAGE_SIZE"
            class="mt-4 text-xs text-[#15365F] hover:underline font-medium"
            @click="showAll = !showAll"
        >
            {{ showAll ? 'Minder tonen' : `Alle ${replies.length} reacties tonen` }}
        </button>
    </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { Reply } from '@/types'

const PAGE_SIZE = 5

const props = defineProps<{ replies: Reply[]; loading: boolean }>()
const showAll = ref(false)

const visibleReplies = computed(() =>
    showAll.value ? props.replies : props.replies.slice(0, PAGE_SIZE)
)

function formatDate(date: string) {
    return new Date(date).toLocaleDateString('nl-NL', { day: 'numeric', month: 'short', year: 'numeric' })
}
</script>
