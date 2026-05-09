<template>
    <div
        @click="navigate"
        class="group relative bg-white rounded-2xl p-6 border border-gray-100 shadow-sm hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 flex flex-col gap-4 overflow-hidden cursor-pointer"
    >
        <div class="absolute top-0 left-0 w-full h-1 bg-[#15365f] rounded-t-2xl"></div>

        <div class="flex items-center justify-between">
            <span class="text-xs font-semibold px-2.5 py-1 rounded-full bg-blue-50 text-[#15365f]">
                {{ forum.type }}
            </span>
            <span class="text-xs text-gray-400">{{ formattedDate }}</span>
        </div>

        <h3 class="text-gray-900 font-bold text-base leading-snug line-clamp-2 flex-1 group-hover:text-[#15365f] transition-colors duration-150">
            {{ forum.title }}
        </h3>

        <p class="text-sm text-gray-500 line-clamp-3 leading-relaxed">
            {{ forum.description }}
        </p>

        <div class="flex items-center justify-between pt-3 border-t border-gray-100">
            <span class="text-xs text-gray-400 flex items-center gap-1.5">
                <svg class="w-3.5 h-3.5 text-gray-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                </svg>
                {{ forum.author?.name ?? 'Anoniem' }}
            </span>
            <div class="flex items-center gap-3">
                <button
                    v-if="authStore.isLoggedIn"
                    @click="handleBookmark"
                    :title="isBookmarked ? 'Verwijder bladwijzer' : 'Sla op'"
                    class="transition-colors duration-150"
                    :class="isBookmarked ? 'text-[#C3A456]' : 'text-gray-300 hover:text-[#C3A456]'"
                >
                    <i class="fas fa-bookmark text-xs"></i>
                </button>
                <span class="text-[#15365f] text-xs font-semibold opacity-0 group-hover:opacity-100 transition-opacity duration-150">
                    Lees meer →
                </span>
            </div>
        </div>
    </div>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'
import { useAuthStore } from '@/stores/authStore'
import { toggleForumBookmark } from '@/services/bookmarkService'

const props = defineProps<{ forum: Forum; bookmarked?: boolean }>()
const router = useRouter()
const authStore = useAuthStore()

const isBookmarked = ref(props.bookmarked ?? false)
const bookmarkLoading = ref(false)

function navigate() {
    router.push({ name: 'ForumDetailPage', params: { id: props.forum.id } })
}

async function handleBookmark(e: Event) {
    e.stopPropagation()
    if (bookmarkLoading.value) return
    bookmarkLoading.value = true
    try {
        const result = await toggleForumBookmark(props.forum.id)
        isBookmarked.value = result.bookmarked
    } finally {
        bookmarkLoading.value = false
    }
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
