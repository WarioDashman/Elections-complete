<template>
    <div>
        
        <div v-for="municipality in municipalities" :key="municipality.id">
            <strong>{{ municipality.name }}</strong>
        </div>

    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllMunicipalities } from '@/services/municipalityService'
import type { Municipality } from '../types';

const municipalities = ref<Municipality[]>([]);

onMounted(async () => {
    try {
        const data = await getAllMunicipalities()
        municipalities.value = data
    } catch (err) {
        console.error('Failed to load municipality data:', err)
    }
})
</script>
