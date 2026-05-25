<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { Reply } from '@/types'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import { formatDate } from '@/utils/formatters'

const PAGE_SIZE = 5
const props = defineProps<{ replies: Reply[]; loading: boolean }>()
const showAll = ref(false)

const visibleReplies = computed(() =>
    showAll.value ? props.replies : props.replies.slice(0, PAGE_SIZE)
)
</script>

<template>
    <SectionPanelComponent icon="fas fa-reply" title="Mijn reacties" :count="replies.length">

        <LoadingComponent v-if="loading" size="sm" />

        <div v-else-if="!replies.length" class="text-center py-8 text-[var(--color-text-muted)] text-sm">
            Je hebt nog geen reacties geplaatst.
        </div>

        <div v-else class="flex flex-col divide-y divide-[var(--color-border)]">
            <RouterLink
                v-for="reply in visibleReplies" :key="reply.id"
                :to="`/forums/${reply.forumId}`"
                class="flex items-start justify-between py-3 no-underline group"
            >
                <div class="flex-1 min-w-0 pr-4">
                    <p class="text-sm text-[var(--color-text)] line-clamp-2 group-hover:text-[var(--primary-text)] transition-colors">{{ reply.content }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-1">{{ formatDate(reply.dateCreated) }}</p>
                </div>
                <div class="flex items-center gap-1 shrink-0 text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-heart"></i> {{ reply.likeCount }}
                </div>
            </RouterLink>
        </div>

        <button v-if="replies.length > PAGE_SIZE"
            class="mt-4 text-xs text-[var(--primary-text)] hover:underline font-medium"
            @click="showAll = !showAll">
            {{ showAll ? 'Minder tonen' : `Alle ${replies.length} reacties tonen` }}
        </button>

    </SectionPanelComponent>
</template>
