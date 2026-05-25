<template>
    <section>
        <ForumSectionHeaderComponent title="Alle onderwerpen" :count="forums.length" />

        <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
            <!-- Skeleton while loading -->
            <template v-if="loading">
                <SkeletonForumRowComponent v-for="n in 5" :key="n" />
            </template>
            <template v-else>
                <ForumRowComponent
                    v-for="forum in paginatedForums"
                    :key="forum.id"
                    :forum="forum"
                    :bookmarked="(bookmarkedForumIds ?? []).includes(forum.id)"
                />
                <div v-if="!forums.length" class="px-6 py-12 text-center text-[var(--color-text-muted)] text-sm">
                    Geen onderwerpen gevonden.
                </div>
            </template>
        </div>

        <PaginationComponent
            :page="page"
            :total="forums.length"
            :page-size="PAGE_SIZE"
            @update:page="page = $event"
        />
    </section>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Forum } from '@/types'
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'
import ForumRowComponent from './ForumRowComponent.vue'
import SkeletonForumRowComponent from '@/components/skeletons/SkeletonForumRowComponent.vue'
import PaginationComponent from '@/components/PaginationComponent.vue'

const PAGE_SIZE = 10

const props = defineProps<{ forums: Forum[]; bookmarkedForumIds?: number[]; loading?: boolean }>()

const page = ref(0)

const paginatedForums = computed(() =>
    props.forums.slice(page.value * PAGE_SIZE, (page.value + 1) * PAGE_SIZE)
)

watch(() => props.forums, () => { page.value = 0 })
</script>
