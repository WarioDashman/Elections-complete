<template>
    <div>
        <h1>Gemeente stemmen</h1>

        <div v-if="municipalities">
            <pre>{{ municipalities }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllMunicipalities } from '@/services/municipalityService'

interface Municipality {
    id: number
    name: string
    electionId: string
}

const municipalities = ref<Municipality[] | null>(null)

onMounted(async () => {
    try {
        const data = await getAllMunicipalities()
        console.log('BACKEND DATA:', data)
        municipalities.value = data as Municipality[]
    } catch (err) {
        console.error('Failed to load municipality data:', err)
    }
})
</script>
