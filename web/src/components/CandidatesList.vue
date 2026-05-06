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

const candidates = ref<unknown[] | null>(null)

onMounted(async () => {
    try {
        const [vvd, d66] = await Promise.all([
            getCandidatesByParty('TK2023', 'VVD'),
            getCandidatesByParty('TK2023', 'D66'),
        ])
        candidates.value = [...vvd, ...d66]
        console.log('BACKEND DATA:', candidates.value)
    } catch (err) {
        console.error('Failed to load candidates:', err)
    }
})
</script>
