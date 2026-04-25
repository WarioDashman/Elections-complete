<template>
    <div>
        <h1>Stemwijzer - Vragen</h1>

        <div v-if="questions">
            <pre>{{ questions }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getQuestions } from '@/services/votingGuideService'

const questions = ref(null)

onMounted(async () => {
    try {
        const data = await getQuestions()
        console.log('BACKEND DATA:', data)
        questions.value = data
    } catch (err) {
        console.error('Failed to load voting guide questions:', err)
    }
})
</script>
