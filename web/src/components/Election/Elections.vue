<template>
    <div>
        <h1>Verkiezingen</h1>

        <div v-if="elections">
            <pre>{{ elections }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllElections } from '@/services/electionService'

const elections = ref<unknown[] | null>(null)

onMounted(async () => {
    try {
        const data = await getAllElections()
        console.log('BACKEND DATA:', data)
        elections.value = data
    } catch (err) {
        console.error('Failed to load elections:', err)
    }
})
</script>
