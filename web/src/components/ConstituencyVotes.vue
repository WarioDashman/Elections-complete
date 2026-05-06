<template>
    <div class="container">
        <h1>Kieskring overzicht</h1>

        <table v-if="constituencies.length" class="table">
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
                <tr v-for="item in constituencies" :key="item.id">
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
import type { Constituency } from '../types';

const constituencies = ref<Constituency[]>([])

onMounted(async () => {
    try {
        const data = await getAllConstituencies()
        constituencies.value = data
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
