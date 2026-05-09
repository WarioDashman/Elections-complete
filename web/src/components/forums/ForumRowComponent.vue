<template>
    <div
        @click="navigate"
        class="group flex items-stretch gap-0 cursor-pointer hover:bg-blue-50/40 transition-colors duration-150 border-b border-gray-100 last:border-b-0"
    >
        <!-- Left accent bar -->
        <div class="w-1 shrink-0 bg-transparent group-hover:bg-[#15365f] transition-colors duration-150 rounded-l-sm"></div>

        <div class="flex-1 px-6 py-5 flex flex-col gap-2 min-w-0">
            <!-- Top row: badge + date -->
            <div class="flex items-center gap-3">
                <span class="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-blue-50 text-[#15365f]">
                    {{ forum.type }}
                </span>
                <span class="text-xs text-gray-400">{{ formattedDate }}</span>
            </div>

            <!-- Title -->
            <p class="text-gray-900 font-semibold text-[15px] leading-snug line-clamp-2 group-hover:text-[#15365f] transition-colors duration-150">
                {{ forum.title }}
            </p>

            <!-- Description -->
            <p class="text-sm text-gray-500 line-clamp-2 leading-relaxed">
                {{ forum.description }}
            </p>

            <!-- Bottom row: author + replies -->
            <div class="flex items-center gap-4 pt-1">
                <span class="text-xs text-gray-400 flex items-center gap-1.5">
                    <svg class="w-3.5 h-3.5 text-gray-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                    </svg>
                    {{ forum.author?.name ?? 'Anoniem' }}
                </span>
                <span v-if="forum.replyCount !== undefined" class="text-xs text-gray-400 flex items-center gap-1.5">
                    <svg class="w-3.5 h-3.5 text-gray-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                    </svg>
                    {{ forum.replyCount }} reacties
                </span>
            </div>
        </div>

        <!-- Right side: bookmark + arrow -->
        <div class="shrink-0 self-center pr-5 flex items-center gap-3">
            <button
                v-if="authStore.isLoggedIn"
                @click.stop="handleBookmark"
                :title="isBookmarked ? 'Verwijder bladwijzer' : 'Sla op'"
                class="transition-colors duration-150"
                :class="isBookmarked ? 'text-[#C3A456]' : 'text-gray-300 hover:text-[#C3A456]'"
            >
                <i class="fas fa-bookmark text-xs"></i>
            </button>
            <span class="text-gray-300 group-hover:text-[#15365f] group-hover:translate-x-0.5 transition-all duration-150">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                </svg>
            </span>
        </div>
    </div>
</template>

<script setup lang="ts">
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

async function handleBookmark() {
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
