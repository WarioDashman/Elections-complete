<template>
    <div>
        <h1>Partijen - TK2023</h1>

        <div v-if="parties">
            <pre>{{ parties }}</pre>
        </div>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllParties } from '@/services/partyService'

const parties = ref<unknown[] | null>(null)

onMounted(async () => {
    try {
        const data = await getAllParties('TK2023')
        console.log('BACKEND DATA:', data)
        parties.value = data
    } catch (err) {
        console.error('Failed to load parties:', err)
    }
})
</script>
