<template>
    <div class="container">
        <h1>Forums</h1>

        <div class="forums">
            <TopForumsComponent :forums="forums" />
            <AllForumsComponent :forums="forums" />
        </div>
    </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import TopForumsComponent from '@/components/discussions/TopForumsComponent.vue'
import AllForumsComponent from '@/components/discussions/AllForumsComponent.vue'
import { getAllForums } from '@/services/forumService'
import { type Forum } from '@/types'

const forums = ref<Forum[]>([])
const error = ref<string | null>(null)

async function fetchForums() {
    try {
        forums.value = await getAllForums()
    } catch (e) {
        error.value = 'Failed to load forums'
    }
}

onMounted(() => {
    fetchForums()
})
</script>
