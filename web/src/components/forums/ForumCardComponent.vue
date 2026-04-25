<template>
    <div
        @click="navigate"
        class="group relative bg-white rounded-2xl p-6 border border-gray-100 shadow-sm hover:shadow-lg hover:-translate-y-1 transition-all duration-300 flex flex-col gap-4 overflow-hidden cursor-pointer"
    >
        <!-- Accent line -->
        <div class="absolute top-0 left-0 w-full h-1 bg-[#15365f] rounded-t-2xl"></div>

        <!-- Category badge -->
        <span class="self-start text-xs font-semibold px-3 py-1 rounded-full bg-blue-50 text-blue-700">
            {{ forum.type }}
        </span>

        <!-- Title -->
        <h3 class="text-gray-900 font-semibold text-base leading-snug line-clamp-2 flex-1">
            {{ forum.title }}
        </h3>

        <!-- Description snippet -->
        <p class="text-sm text-gray-400 line-clamp-2 leading-relaxed">
            {{ forum.description }}
        </p>

        <!-- Footer -->
        <div class="flex items-center justify-between pt-2 border-t border-gray-100">
            <span class="text-xs text-gray-400">{{ formattedDate }}</span>
            <span class="text-[#15365f] opacity-0 group-hover:opacity-100 transition-opacity duration-200 text-sm font-medium">
                Lees meer →
            </span>
        </div>
    </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'

const props = defineProps<{ forum: Forum }>()
const router = useRouter()

function navigate() {
    router.push({
        name: 'ForumDetailPage',
        params: { id: props.forum.id },
    })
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
