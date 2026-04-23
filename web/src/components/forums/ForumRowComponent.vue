<template>
    <div
        @click="navigate"
        class="group flex items-start gap-4 px-6 py-5 hover:bg-blue-50/50 transition-colors duration-150 cursor-pointer"
    >
        <!-- Icon -->
        <div class="shrink-0 mt-0.5 w-9 h-9 rounded-lg bg-[#15365f]/10 flex items-center justify-center">
            <svg class="w-4 h-4 text-[#15365f]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2h-5l-3 3-3-3z" />
            </svg>
        </div>

        <!-- Content -->
        <div class="flex-1 min-w-0">
            <div class="flex flex-wrap items-center gap-2 mb-1.5">
                <span class="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-700">
                    {{ forum.type }}
                </span>
                <span class="text-xs text-gray-400">{{ formattedDate }}</span>
            </div>
            <p class="text-sm font-medium text-gray-800 line-clamp-1 group-hover:text-[#15365f] transition-colors">
                {{ forum.title }}
            </p>
            <p class="text-xs text-gray-400 line-clamp-1 mt-0.5">{{ forum.description }}</p>
        </div>

        <!-- Arrow -->
        <div class="shrink-0 self-center text-gray-300 group-hover:text-[#15365f] group-hover:translate-x-1 transition-all duration-150">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
            </svg>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'

const props = defineProps<{ forum: Forum }>()
const router = useRouter()

function navigate() {
    router.push({ name: 'ForumDetailPage', params: { id: props.forum.id } })
}

const formattedDate = computed(() => {
    if (!props.forum.dateCreated) return ''
    return new Date(props.forum.dateCreated).toLocaleDateString('nl-NL', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
})
</script>
