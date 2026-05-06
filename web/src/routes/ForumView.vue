<template>
    <div class="min-h-screen bg-gray-50">
        <ForumHeroComponent :forum-count="allForums.length" :error="error" :is-logged-in="authStore.isLoggedIn" />

        <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
            <ForumMyForumsComponent v-if="myForums.length" :forums="myForums" />
            <TopForumsComponent :forums="topForums" />
            <AllForumsComponent :forums="allForums" />
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import ForumHeroComponent from '@/components/forums/ForumHeroComponent.vue'
import ForumMyForumsComponent from '@/components/forums/ForumMyForumsComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { getAllForums } from '@/services/forumService'
import { useAuthStore } from '@/stores/authStore'
import { type Forum } from '@/types'

const authStore = useAuthStore()
const allForums = ref<Forum[]>([])
const error = ref<string | null>(null)

const myForums = computed(() => {
    if (!authStore.account) return []
    return allForums.value.filter(f => f.author?.id === authStore.account!.id)
})

const topForums = computed(() => allForums.value.slice(0, 3))

async function fetchForums() {
    try {
        allForums.value = await getAllForums()
    } catch {
        error.value = 'Failed to load forums'
    }
}

onMounted(() => {
    fetchForums()
})
</script>
