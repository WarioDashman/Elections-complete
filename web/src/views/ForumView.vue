<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import ForumControlsComponent from '@/components/forums/ForumControlsComponent.vue'
import ForumMyForumsComponent from '@/components/forums/ForumMyForumsComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { useAuthStore } from '@/stores/authStore'
import { useForumStore } from '@/stores/forumStore'
import { getForumsPaged } from '@/services/forumService'
import { ELECTION_YEARS_WITH_ALL, FORUM_CATEGORIES } from '@/utils/constants'
import type { Forum } from '@/types'

const authStore  = useAuthStore()
const forumStore = useForumStore()

const topForums = ref<Forum[]>([])
const myForums  = ref<Forum[]>([])

async function fetchSidePanels() {
  // Top 3 most-replied forums for the current election year
  const electionParam = forumStore.electionId === 'all' ? undefined : forumStore.electionId
  try {
    const result = await getForumsPaged({ sort: 'replies', size: 3, electionId: electionParam })
    topForums.value = result.content
  } catch { /* non-critical */ }

  // Logged-in user's own forums (up to 20, the component paginates internally)
  if (authStore.isLoggedIn && authStore.account) {
    try {
      const result = await getForumsPaged({ authorId: authStore.account.id, size: 20, electionId: electionParam })
      myForums.value = result.content
    } catch { /* non-critical */ }
  }
}

function handleSelectYear(year: number | string) {
  forumStore.applyFilters({ electionId: String(year) })
  fetchSidePanels()
}

function handleSearchUpdate(val: string) {
  forumStore.applyFilters({ search: val })
}

function handleCategoryUpdate(val: string) {
  forumStore.applyFilters({ type: val })
}

function handleSortUpdate(val: string) {
  forumStore.applyFilters({ sort: val })
}

onMounted(() => {
  forumStore.fetchPage(0)
  fetchSidePanels()
  if (authStore.isLoggedIn) forumStore.fetchBookmarks()
})
</script>

<template>
  <div class="min-h-screen bg-[var(--surface)]">
    <PageHeroComponent
      title="Politieke Discussies"
      icon="fas fa-comments"
      :description="forumStore.electionId === 'all' ? 'Discussieer mee over alle Tweede Kamerverkiezingen.' : `Discussieer mee over verkiezingen, formatie en coalitievorming rondom TK${forumStore.electionId.replace('TK','')}.`"
      :error="forumStore.error"
      :stat-value="forumStore.totalElements"
      stat-label="Onderwerpen"
      :selected-year="forumStore.electionId === 'all' ? 'all' : Number(forumStore.electionId.replace('TK', ''))"
      :years="ELECTION_YEARS_WITH_ALL"
      @select-year="handleSelectYear"
    >
      <RouterLink
        v-if="authStore.isLoggedIn"
        to="/forums/new"
        class="ml-4 px-5 py-2.5 bg-white/15 text-white text-sm font-bold rounded-lg hover:bg-white/25 transition-colors no-underline border border-white/20"
      >
        + Nieuw onderwerp
      </RouterLink>
    </PageHeroComponent>

    <ForumControlsComponent
      :search="forumStore.search"
      :active-category="forumStore.activeType"
      :sort="forumStore.sort"
      :categories="FORUM_CATEGORIES"
      @update:search="handleSearchUpdate"
      @update:category="handleCategoryUpdate"
      @update:sort="handleSortUpdate"
    />

    <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
      <!-- My forums — only when no active search/filter -->
      <ForumMyForumsComponent
        v-if="myForums.length && !forumStore.search && !forumStore.activeType"
        :forums="myForums"
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
      />

      <!-- Top forums — only when no active search/filter -->
      <TopForumsComponent
        v-if="topForums.length && !forumStore.search && !forumStore.activeType"
        :forums="topForums"
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
      />

      <AllForumsComponent
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
        :loading="forumStore.loading"
      />
    </div>
  </div>
</template>
