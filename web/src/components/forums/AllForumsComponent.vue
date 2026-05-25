<template>
    <section>
        <ForumSectionHeaderComponent title="Alle onderwerpen" :count="forumStore.totalElements" />

        <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
            <!-- Skeleton while loading -->
            <template v-if="loading">
                <SkeletonForumRowComponent v-for="n in 10" :key="n" />
            </template>
            <template v-else>
                <ForumRowComponent
                    v-for="forum in forumStore.forums"
                    :key="forum.id"
                    :forum="forum"
                    :bookmarked="(bookmarkedForumIds ?? []).includes(forum.id)"
                />
                <div v-if="!forumStore.forums.length" class="px-6 py-12 text-center text-[var(--color-text-muted)] text-sm">
                    Geen onderwerpen gevonden.
                </div>
            </template>
        </div>

        <PaginationComponent
            :page="forumStore.currentPage"
            :total="forumStore.totalElements"
            :page-size="10"
            @update:page="forumStore.fetchPage($event)"
        />
    </section>
</template>

<script setup lang="ts">
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'
import ForumRowComponent from './ForumRowComponent.vue'
import SkeletonForumRowComponent from '@/components/skeletons/SkeletonForumRowComponent.vue'
import PaginationComponent from '@/components/PaginationComponent.vue'
import { useForumStore } from '@/stores/forumStore'

const forumStore = useForumStore()

defineProps<{ bookmarkedForumIds?: number[]; loading?: boolean }>()
</script>
