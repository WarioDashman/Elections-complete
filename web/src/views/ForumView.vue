<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import ForumControlsComponent from '@/components/forums/ForumControlsComponent.vue'
import ForumMyForumsComponent from '@/components/forums/ForumMyForumsComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { useAuthStore } from '@/stores/authStore'
import { useForumStore } from '@/stores/forumStore'
import { ELECTION_YEARS_WITH_ALL, FORUM_CATEGORIES } from '@/utils/constants'

const authStore = useAuthStore()
const forumStore = useForumStore()

// ── UI state (stays local — not shared across views) ──────────────────────────
const selectedYear = ref<number | string>(2023)
const search = ref('')
const activeCategory = ref('')
const sort = ref('newest')

// ── Derived lists ─────────────────────────────────────────────────────────────
const byYear = computed(() =>
  selectedYear.value === 'all'
    ? forumStore.allForums
    : forumStore.allForums.filter((f) => f.electionId === `TK${selectedYear.value}`),
)

const filteredForums = computed(() => {
  let result = byYear.value

  if (search.value.trim()) {
    const q = search.value.toLowerCase()
    result = result.filter(
      (f) => f.title.toLowerCase().includes(q) || f.description.toLowerCase().includes(q),
    )
  }

  if (activeCategory.value) {
    result = result.filter((f) => f.type === activeCategory.value)
  }

  if (sort.value === 'replies') {
    result = [...result].sort((a, b) => b.replyCount - a.replyCount)
  } else if (sort.value === 'likes') {
    result = [...result].sort((a, b) => b.likeCount - a.likeCount)
  } else {
    result = [...result].sort(
      (a, b) => new Date(b.dateCreated).getTime() - new Date(a.dateCreated).getTime(),
    )
  }

  return result
})

const myForums = computed(() => {
  if (!authStore.account) return []
  return byYear.value.filter((f) => f.author?.id === authStore.account!.id)
})

const topForums = computed(() => {
  if (search.value.trim() || activeCategory.value) return []
  return [...byYear.value]
    .sort((a, b) => b.replyCount - a.replyCount)
    .slice(0, 3)
})

function handleSelectYear(year: number | string) {
  selectedYear.value = year
  search.value = ''
  activeCategory.value = ''
}

onMounted(() => {
  forumStore.fetchForums()
  if (authStore.isLoggedIn) forumStore.fetchBookmarks()
})
</script>

<template>
  <div class="min-h-screen bg-[var(--surface)]">
    <PageHeroComponent
      title="Politieke Discussies"
      :description="selectedYear === 'all' ? 'Discussieer mee over alle Tweede Kamerverkiezingen.' : `Discussieer mee over verkiezingen, formatie en coalitievorming rondom TK${selectedYear}.`"
      :error="forumStore.error"
      :stat-value="filteredForums.length"
      stat-label="Onderwerpen"
      :selected-year="selectedYear"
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
      v-model:search="search"
      v-model:category="activeCategory"
      v-model:sort="sort"
      :active-category="activeCategory"
      :categories="FORUM_CATEGORIES"
    />

    <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
      <ForumMyForumsComponent
        v-if="myForums.length && !search && !activeCategory"
        :forums="myForums"
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
      />
      <TopForumsComponent
        v-if="topForums.length"
        :forums="topForums"
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
      />
      <AllForumsComponent
        :forums="filteredForums"
        :bookmarked-forum-ids="forumStore.bookmarkedForumIds"
        :loading="forumStore.loading"
      />
    </div>
  </div>
</template>
