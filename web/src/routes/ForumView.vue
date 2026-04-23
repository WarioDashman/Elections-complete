<template>
    <div class="min-h-screen bg-gray-50">
        <ForumHeroComponent :forum-count="allForums.length" :error="error" />

        <div class="max-w-6xl mx-auto px-6 py-12 flex flex-col gap-14">
            <TopForumsComponent :forums="topForums" />
            <AllForumsComponent :forums="allForums" />
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import ForumHeroComponent from '@/components/forums/ForumHeroComponent.vue'
import TopForumsComponent from '@/components/forums/TopForumsComponent.vue'
import AllForumsComponent from '@/components/forums/AllForumsComponent.vue'
import { getAllForums } from '@/services/forumService'
import { type Forum } from '@/types'

const allForums = ref<Forum[]>([])
const error = ref<string | null>(null)

const topForums = computed(() => allForums.value.slice(0, 3))

async function fetchForums() {
    try {
        allForums.value = await getAllForums()
    } catch (e) {
        error.value = 'Failed to load forums'
    }
}

onMounted(() => {
    fetchForums()
})
</script>
