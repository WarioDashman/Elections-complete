<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import ForumHeroComponent from '@/components/forums/ForumHeroComponent.vue'
import ForumMyForumsComponent from '@/components/forums/ForumMyForumsComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { getAllForums } from '@/services/forumService'
import { useAuthStore } from '@/stores/authStore'
import { type Forum } from '@/types'

const YEARS = [2023, 2021]

const authStore = useAuthStore()
const allForums = ref<Forum[]>([])
const error = ref<string | null>(null)
const selectedYear = ref(2023)

const filteredForums = computed(() =>
    allForums.value.filter((f) => f.electionId === `TK${selectedYear.value}`),
)

const myForums = computed(() => {
    if (!authStore.account) return []
    return filteredForums.value.filter((f) => f.author?.id === authStore.account!.id)
})

const topForums = computed(() => filteredForums.value.slice(0, 3))

function closeDropdowns() { /* consumed by hero via outside-click on window */ }

async function fetchForums() {
    try {
        allForums.value = await getAllForums()
    } catch {
        error.value = 'Failed to load forums'
    }
}

function handleSelectYear(year: number) {
    selectedYear.value = year
}

onMounted(() => {
    fetchForums()
    window.addEventListener('click', closeDropdowns)
})

onUnmounted(() => {
    window.removeEventListener('click', closeDropdowns)
})
</script>

<template>
    <div class="min-h-screen bg-gray-50">
        <ForumHeroComponent
            :forum-count="filteredForums.length"
            :error="error"
            :is-logged-in="authStore.isLoggedIn"
            :selected-year="selectedYear"
            :years="YEARS"
            @select-year="handleSelectYear"
        />

        <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
            <ForumMyForumsComponent v-if="myForums.length" :forums="myForums" />
            <TopForumsComponent :forums="topForums" />
            <AllForumsComponent :forums="filteredForums" />
        </div>
    </div>
</template>
