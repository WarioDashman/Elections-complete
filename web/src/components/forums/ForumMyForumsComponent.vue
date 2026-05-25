<template>
    <section>
        <ForumSectionHeaderComponent title="Mijn onderwerpen" :count="forums.length" />

        <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--primary-text)]/20 shadow-sm overflow-hidden">
            <div class="px-6 py-3 bg-[var(--primary-tint)] border-b border-[var(--primary-text)]/10 flex items-center justify-between">
                <div class="flex items-center gap-2">
                    <svg class="w-4 h-4 text-[var(--primary-text)]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                    </svg>
                    <span class="text-xs font-semibold text-[var(--primary-text)]">Geplaatst door jou</span>
                </div>

                <div v-if="totalPages > 1" class="flex items-center gap-3">
                    <span class="text-xs text-[var(--color-text-muted)] tabular-nums">{{ page + 1 }} / {{ totalPages }}</span>
                    <div class="flex items-center gap-1">
                        <button
                            @click="page--"
                            :disabled="page === 0"
                            class="w-7 h-7 flex items-center justify-center rounded-lg border border-[var(--color-border)] text-[var(--color-text-muted)] hover:border-[var(--primary-text)] hover:text-[var(--primary-text)] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        >
                            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                            </svg>
                        </button>
                        <button
                            @click="page++"
                            :disabled="page >= totalPages - 1"
                            class="w-7 h-7 flex items-center justify-center rounded-lg border border-[var(--color-border)] text-[var(--color-text-muted)] hover:border-[var(--primary-text)] hover:text-[var(--primary-text)] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        >
                            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                            </svg>
                        </button>
                    </div>
                </div>
            </div>

            <ForumRowComponent
                v-for="forum in paginatedForums"
                :key="forum.id"
                :forum="forum"
                :bookmarked="(bookmarkedForumIds ?? []).includes(forum.id)"
            />
        </div>
    </section>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Forum } from '@/types'
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'
import ForumRowComponent from './ForumRowComponent.vue'

const PAGE_SIZE = 5

const props = defineProps<{ forums: Forum[]; bookmarkedForumIds?: number[] }>()

const page = ref(0)

const totalPages = computed(() => Math.ceil(props.forums.length / PAGE_SIZE))

const paginatedForums = computed(() =>
    props.forums.slice(page.value * PAGE_SIZE, (page.value + 1) * PAGE_SIZE)
)

watch(() => props.forums, () => { page.value = 0 })
</script>
