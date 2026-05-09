<template>
    <section>
        <ForumSectionHeaderComponent title="Alle onderwerpen" :count="forums.length" />

        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">
            <ForumRowComponent
                v-for="forum in paginatedForums"
                :key="forum.id"
                :forum="forum"
                :bookmarked="(bookmarkedForumIds ?? []).includes(forum.id)"
            />
            <div v-if="!forums.length" class="px-6 py-12 text-center text-gray-400 text-sm">
                Geen onderwerpen gevonden.
            </div>
        </div>

        <div v-if="totalPages > 1" class="flex items-center justify-between mt-4 px-1">
            <span class="text-sm text-gray-400 tabular-nums">
                {{ page * PAGE_SIZE + 1 }}–{{ Math.min((page + 1) * PAGE_SIZE, forums.length) }} van {{ forums.length }}
            </span>

            <div class="flex items-center gap-2">
                <button
                    @click="page--"
                    :disabled="page === 0"
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-gray-200 text-sm text-gray-500 hover:border-[#15365f] hover:text-[#15365f] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                    </svg>
                    Vorige
                </button>

                <div class="flex items-center gap-1">
                    <button
                        v-for="p in totalPages"
                        :key="p"
                        @click="page = p - 1"
                        :class="[
                            'w-8 h-8 rounded-lg text-sm font-medium transition-colors',
                            page === p - 1
                                ? 'bg-[#15365f] text-white'
                                : 'text-gray-500 hover:bg-gray-100'
                        ]"
                    >
                        {{ p }}
                    </button>
                </div>

                <button
                    @click="page++"
                    :disabled="page >= totalPages - 1"
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-gray-200 text-sm text-gray-500 hover:border-[#15365f] hover:text-[#15365f] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                >
                    Volgende
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                    </svg>
                </button>
            </div>
        </div>
    </section>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Forum } from '@/types'
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'
import ForumRowComponent from './ForumRowComponent.vue'

const PAGE_SIZE = 10

const props = defineProps<{ forums: Forum[]; bookmarkedForumIds?: number[] }>()

const page = ref(0)

const totalPages = computed(() => Math.ceil(props.forums.length / PAGE_SIZE))

const paginatedForums = computed(() =>
    props.forums.slice(page.value * PAGE_SIZE, (page.value + 1) * PAGE_SIZE)
)

watch(() => props.forums, () => { page.value = 0 })
</script>
