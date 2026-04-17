<template>
    <div>
        <h1>Kandidaten - TK2023 / VVD</h1>

        <div v-if="candidates">
            <pre>{{ candidates }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCandidatesByParty } from '@/services/candidateService'

const candidates = ref(null)

onMounted(async () => {
    try {
        const data = await getCandidatesByParty('TK2023', 'VVD')
        console.log('BACKEND DATA:', data)
        candidates.value = data
    } catch (err) {
        console.error('Failed to load candidates:', err)
    }

    try {
        const data = await getCandidatesByParty('TK2023', 'D66')
        console.log('BACKEND DATA:', data)
        candidates.value = data
    } catch (err) {
        console.error('Failed to load candidates:', err)
    }
})
</script>
