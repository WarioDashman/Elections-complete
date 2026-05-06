<template>
    <div class="bg-white border border-[#15365f]/20 rounded-2xl shadow-sm overflow-hidden">
        <!-- Header bar -->
        <div class="bg-[#15365f]/5 border-b border-[#15365f]/10 px-5 py-3 flex items-center gap-2">
            <svg class="w-4 h-4 text-[#15365f]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
            </svg>
            <span class="text-xs font-semibold text-[#15365f] uppercase tracking-wider">Jouw onderwerp</span>
        </div>

        <div class="p-5 flex flex-col gap-5">
            <!-- Stats row -->
            <div class="grid grid-cols-3 gap-4">
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-gray-50">
                    <svg class="w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                    </svg>
                    <span class="text-lg font-bold text-gray-800">{{ forum.viewCount }}</span>
                    <span class="text-xs text-gray-400">weergaven</span>
                </div>
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-gray-50">
                    <svg class="w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                    </svg>
                    <span class="text-lg font-bold text-gray-800">{{ forum.replyCount }}</span>
                    <span class="text-xs text-gray-400">reacties</span>
                </div>
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-gray-50">
                    <svg class="w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                    <span class="text-lg font-bold text-gray-800">{{ daysSinceCreated }}</span>
                    <span class="text-xs text-gray-400">dagen oud</span>
                </div>
            </div>

            <!-- Action buttons -->
            <div class="flex gap-3">
                <button
                    @click="$emit('edit')"
                    class="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-[#15365f] text-[#15365f] text-sm font-medium hover:bg-[#15365f] hover:text-white transition-colors duration-150"
                >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                    </svg>
                    Bewerken
                </button>
                <button
                    @click="$emit('delete')"
                    class="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-red-200 text-red-500 text-sm font-medium hover:bg-red-500 hover:text-white hover:border-red-500 transition-colors duration-150"
                >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                    Verwijderen
                </button>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Forum } from '@/types'

const props = defineProps<{ forum: Forum }>()
defineEmits<{ edit: []; delete: [] }>()

const daysSinceCreated = computed(() => {
    const created = new Date(props.forum.dateCreated)
    const now = new Date()
    return Math.floor((now.getTime() - created.getTime()) / (1000 * 60 * 60 * 24))
})
</script>
