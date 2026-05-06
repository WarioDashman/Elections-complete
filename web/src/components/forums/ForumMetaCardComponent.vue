<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-5 flex flex-wrap gap-8">
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1.5">Categorie</p>
            <p class="text-sm font-semibold text-gray-800">{{ forum.type ?? '—' }}</p>
        </div>
        <div class="w-px bg-gray-100"></div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1.5">Geplaatst op</p>
            <p class="text-sm font-semibold text-gray-800">{{ formattedDate }}</p>
        </div>
        <div class="w-px bg-gray-100"></div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1.5">Auteur</p>
            <p class="text-sm font-semibold text-gray-800">{{ forum.author?.name ?? '—' }}</p>
        </div>
        <div class="w-px bg-gray-100"></div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1.5">Reacties</p>
            <p class="text-sm font-semibold text-gray-800">{{ forum.replyCount }}</p>
        </div>
        <div class="w-px bg-gray-100"></div>
        <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider mb-1.5">Weergaven</p>
            <p class="text-sm font-semibold text-gray-800">{{ forum.viewCount }}</p>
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
