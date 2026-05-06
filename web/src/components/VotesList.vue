<template>
    <div>
        <h1>Stemmen - TK2023</h1>

        <div v-if="votes">
            <pre>{{ votes }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllVotes } from '@/services/votesService'

const votes = ref<unknown | null>(null)

onMounted(async () => {
    try {
        const data = await getAllVotes('TK2023')
        console.log('BACKEND DATA:', data)
        votes.value = data
    } catch (err) {
        console.error('Failed to load votes:', err)
    }
})
</script>
