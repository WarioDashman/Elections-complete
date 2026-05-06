<template>
<option v-for="c in constituencies" :key="c.id" :value="c.id"> {{ c.name }}</option>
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
