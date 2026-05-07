<template>
    <div class="container">
        <h1>Kieskring overzicht</h1>

        <table v-if="election.length" class="table">
            <thead>
                <tr>
                    <th>Kieskring</th>
                    <th>Uitgebracht</th>
                    <th>Geteld</th>
                    <th>Ongeldig</th>
                    <th>Blanco</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="item in election.slice(0, 20)" :key="item.id">
                    <td>{{ item.name }}</td>
                    <td>{{ item.cast ?? '-' }}</td>
                    <td>{{ item.totalCounted ?? '-' }}</td>
                    <td>{{ item.invalidVotes ?? '-' }}</td>
                    <td>{{ item.blankVotes ?? '-' }}</td>
                </tr>
            </tbody>
        </table>

        <div v-else>Loading...</div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllConstituencies } from '@/services/constituencyService'

type Constituency = {
    id: number
    name: string
    cast: number | null
    totalCounted: number | null
    invalidVotes: number | null
    blankVotes: number | null
}

const election = ref<Constituency[]>([])

onMounted(async () => {
    try {
        const data = await getAllConstituencies()
        console.log('DATA:', data)
        election.value = data as Constituency[]
    } catch (err) {
        console.error(err)
    }
})
</script>

<style>
.container {
    padding: 20px;
}

.table {
    border-collapse: collapse;
    width: 100%;
}

.table th,
.table td {
    border: 1px solid #ddd;
    padding: 8px;
}

.table th {
    background-color: #f4f4f4;
}
</style>
