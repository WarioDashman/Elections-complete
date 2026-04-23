<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 grid grid-cols-2 sm:grid-cols-3 gap-6">
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1">Categorie</p>
            <p class="text-sm font-semibold text-gray-800">{{ forum.type ?? '—' }}</p>
        </div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1">Geplaatst op</p>
            <p class="text-sm font-semibold text-gray-800">{{ formattedDate }}</p>
        </div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1">Onderdeel van</p>
            <p class="text-sm font-semibold text-gray-800">TK2023</p>
        </div>
    </div>
</template>

<script setup lang="ts">
import type { Forum } from '@/types'

defineProps<{
    forum: Forum
    formattedDate: string
}>()
</script>
