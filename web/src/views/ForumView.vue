<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import ForumControlsComponent from '@/components/forums/ForumControlsComponent.vue'
import ForumMyForumsComponent from '@/components/forums/ForumMyForumsComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { getAllForums } from '@/services/forumService'
import { getMyBookmarks } from '@/services/bookmarkService'
import { useAuthStore } from '@/stores/authStore'
import { type Forum } from '@/types'
import { ELECTION_YEARS_WITH_ALL, FORUM_CATEGORIES } from '@/utils/constants'

const YEARS = ELECTION_YEARS_WITH_ALL
const CATEGORIES = FORUM_CATEGORIES

const authStore = useAuthStore()
const allForums = ref<Forum[]>([])
const bookmarkedForumIds = ref<number[]>([])
const error = ref<string | null>(null)
const selectedYear = ref<number | string>(2023)
const search = ref('')
const activeCategory = ref('')
const sort = ref('newest')

const byYear = computed(() =>
    selectedYear.value === 'all'
        ? allForums.value
        : allForums.value.filter((f) => f.electionId === `TK${selectedYear.value}`),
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

async function fetchForums() {
    try {
        allForums.value = await getAllForums()
    } catch {
        error.value = 'Failed to load forums'
    }
}

async function fetchBookmarks() {
    if (!authStore.isLoggedIn) return
    try {
        const bookmarks = await getMyBookmarks()
        bookmarkedForumIds.value = bookmarks.forumIds
    } catch { /* non-critical */ }
}

function handleSelectYear(year: number | string) {
    selectedYear.value = year
    search.value = ''
    activeCategory.value = ''
}

onMounted(() => {
    fetchForums()
    fetchBookmarks()
})
</script>

<template>
    <div class="min-h-screen bg-gray-50">
        <PageHeroComponent
            title="Politieke Discussies"
            :description="selectedYear === 'all' ? 'Discussieer mee over alle Tweede Kamerverkiezingen.' : `Discussieer mee over verkiezingen, formatie en coalitievorming rondom TK${selectedYear}.`"
            :error="error"
            :stat-value="filteredForums.length"
            stat-label="Onderwerpen"
            :selected-year="selectedYear"
            :years="YEARS"
            @select-year="handleSelectYear"
        >
            <RouterLink
                v-if="authStore.isLoggedIn"
                to="/forums/new"
                class="ml-4 px-5 py-2.5 bg-white text-[#15365f] text-sm font-bold rounded-lg hover:bg-blue-50 transition-colors no-underline"
            >
                + Nieuw onderwerp
            </RouterLink>
        </PageHeroComponent>

        <ForumControlsComponent
            v-model:search="search"
            v-model:category="activeCategory"
            v-model:sort="sort"
            :active-category="activeCategory"
            :categories="CATEGORIES"
        />

        <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
            <ForumMyForumsComponent v-if="myForums.length && !search && !activeCategory" :forums="myForums" :bookmarked-forum-ids="bookmarkedForumIds" />
            <TopForumsComponent v-if="topForums.length" :forums="topForums" :bookmarked-forum-ids="bookmarkedForumIds" />
            <AllForumsComponent :forums="filteredForums" :bookmarked-forum-ids="bookmarkedForumIds" />
        </div>
    </div>
</template>
