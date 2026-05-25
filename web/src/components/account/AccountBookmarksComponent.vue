<template>
    <SectionPanelComponent icon="fas fa-bookmark" title="Opgeslagen">

        <LoadingComponent v-if="loading" size="sm" />

        <div v-else-if="bookmarkedForums.length === 0 && newsBookmarks.length === 0"
             class="text-sm text-[var(--color-text-muted)] text-center py-6">
            Je hebt nog niets opgeslagen.
        </div>

        <div v-else class="flex flex-col gap-8">

            <!-- Saved forums -->
            <div v-if="bookmarkedForums.length">
                <h3 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-3">
                    Opgeslagen forums ({{ bookmarkedForums.length }})
                </h3>
                <div class="flex flex-col divide-y divide-[var(--color-border)] rounded-xl border border-[var(--color-border)] overflow-hidden">
                    <RouterLink
                        v-for="forum in bookmarkedForums"
                        :key="forum.id"
                        :to="{ name: 'ForumDetailPage', params: { id: forum.id } }"
                        class="flex items-center justify-between px-4 py-3 hover:bg-[var(--primary-tint)] transition-colors no-underline group"
                    >
                        <div class="flex flex-col gap-0.5 min-w-0">
                            <span class="text-xs text-[var(--accent)] font-semibold uppercase tracking-wider">
                                {{ forum.type }}
                            </span>
                            <p class="text-sm font-medium text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors line-clamp-1">
                                {{ forum.title }}
                            </p>
                        </div>
                        <button
                            @click.prevent="removeForumBookmark(forum.id)"
                            title="Verwijder bladwijzer"
                            class="shrink-0 ml-4 text-[var(--accent)] hover:text-red-400 transition-colors"
                        >
                            <i class="fas fa-bookmark text-xs"></i>
                        </button>
                    </RouterLink>
                </div>
            </div>

            <!-- Saved news -->
            <div v-if="newsBookmarks.length">
                <h3 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-3">
                    Opgeslagen nieuws ({{ newsBookmarks.length }})
                </h3>
                <div class="flex flex-col divide-y divide-[var(--color-border)] rounded-xl border border-[var(--color-border)] overflow-hidden">
                    <a
                        v-for="item in newsBookmarks"
                        :key="item.url"
                        :href="item.url"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="flex items-center gap-3 px-4 py-3 hover:bg-[var(--primary-tint)] transition-colors no-underline group"
                    >
                        <img
                            v-if="item.imageUrl"
                            :src="item.imageUrl"
                            :alt="item.title ?? ''"
                            class="w-12 h-12 rounded-lg object-cover shrink-0 bg-[var(--color-background-soft)]"
                        />
                        <div class="flex flex-col gap-0.5 min-w-0 flex-1">
                            <span class="text-xs text-[var(--accent)] font-semibold uppercase tracking-wider">
                                {{ item.source }}
                            </span>
                            <p class="text-sm font-medium text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors line-clamp-2">
                                {{ item.title }}
                            </p>
                        </div>
                        <button
                            @click.prevent="removeNewsBookmark(item.url)"
                            title="Verwijder bladwijzer"
                            class="shrink-0 ml-2 text-[var(--accent)] hover:text-red-400 transition-colors"
                        >
                            <i class="fas fa-bookmark text-xs"></i>
                        </button>
                    </a>
                </div>
            </div>

        </div>
    </SectionPanelComponent>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getMyBookmarks, toggleForumBookmark, toggleNewsBookmark, type SavedNews } from '@/services/bookmarkService'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import { getAllForums } from '@/services/forumService'
import type { Forum } from '@/types'

const loading = ref(true)
const bookmarkedForums = ref<Forum[]>([])
const newsBookmarks = ref<SavedNews[]>([])

async function fetchBookmarks() {
    loading.value = true
    try {
        const [data, allForums] = await Promise.all([getMyBookmarks(), getAllForums()])
        const idSet = new Set(data.forumIds)
        bookmarkedForums.value = allForums.filter((f) => idSet.has(f.id))
        newsBookmarks.value = Array.from(data.news)
    } catch { /* ignore */ }
    finally { loading.value = false }
}

async function removeForumBookmark(forumId: number) {
    await toggleForumBookmark(forumId)
    bookmarkedForums.value = bookmarkedForums.value.filter((f) => f.id !== forumId)
}

async function removeNewsBookmark(url: string) {
    const item = newsBookmarks.value.find((n) => n.url === url)
    if (!item) return
    await toggleNewsBookmark(item)
    newsBookmarks.value = newsBookmarks.value.filter((n) => n.url !== url)
}

onMounted(fetchBookmarks)
</script>
