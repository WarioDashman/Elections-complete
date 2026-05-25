<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { Forum } from '@/types'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import { formatDate } from '@/utils/formatters'

const PAGE_SIZE = 5
const props = defineProps<{ forums: Forum[] }>()
const showAll = ref(false)

const visibleForums = computed(() =>
    showAll.value ? props.forums : props.forums.slice(0, PAGE_SIZE)
)
</script>

<template>
    <SectionPanelComponent icon="fas fa-comments" title="Mijn onderwerpen" :count="forums.length">

        <div v-if="!forums.length" class="text-center py-8 text-[var(--color-text-muted)] text-sm">
            Je hebt nog geen onderwerpen aangemaakt.
            <RouterLink to="/forums/new" class="block mt-2 text-[var(--primary-text)] font-medium hover:underline">
                Maak je eerste onderwerp aan →
            </RouterLink>
        </div>

        <div v-else class="flex flex-col divide-y divide-[var(--color-border)]">
            <RouterLink
                v-for="forum in visibleForums" :key="forum.id"
                :to="`/forums/${forum.id}`"
                class="flex items-start justify-between py-3 no-underline group"
            >
                <div class="flex-1 min-w-0 pr-4">
                    <p class="text-sm font-medium text-[var(--color-heading)] group-hover:text-[var(--primary-text)] truncate transition-colors">{{ forum.title }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">
                        <span class="px-1.5 py-0.5 bg-[var(--color-background-soft)] rounded text-[var(--color-text-muted)] mr-2">{{ forum.type }}</span>
                        {{ formatDate(forum.dateCreated) }}
                    </p>
                </div>
                <div class="flex items-center gap-3 shrink-0 text-xs text-[var(--color-text-muted)]">
                    <span class="flex items-center gap-1"><i class="fas fa-comment"></i> {{ forum.replyCount }}</span>
                    <span class="flex items-center gap-1"><i class="fas fa-heart"></i> {{ forum.likeCount }}</span>
                </div>
            </RouterLink>
        </div>

        <button v-if="forums.length > PAGE_SIZE"
            class="mt-4 text-xs text-[var(--primary-text)] hover:underline font-medium"
            @click="showAll = !showAll">
            {{ showAll ? 'Minder tonen' : `Alle ${forums.length} onderwerpen tonen` }}
        </button>

    </SectionPanelComponent>
</template>
