<template>
    <div class="bg-[var(--primary)] text-white px-6 py-12">
        <div class="max-w-4xl mx-auto">
            <button
                @click="router.back()"
                class="flex items-center gap-2 text-white/60 hover:text-white text-sm mb-8 transition-colors group"
            >
                <svg class="w-4 h-4 group-hover:-translate-x-0.5 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                </svg>
                Terug naar overzicht
            </button>

            <div v-if="isLoading" class="animate-pulse flex flex-col gap-3">
                <div class="h-4 w-28 bg-white/15 rounded"></div>
                <div class="h-8 w-2/3 bg-white/15 rounded"></div>
            </div>

            <template v-else>
                <div class="flex flex-wrap items-center gap-3 mb-4">
                    <span class="text-xs font-semibold px-2.5 py-1 rounded-full bg-white/10 text-white/70">
                        {{ forum?.type }}
                    </span>
                    <span class="text-white/60 text-xs">{{ formattedDate }}</span>
                </div>

                <div class="flex items-start justify-between gap-4">
                    <h1 class="text-3xl font-bold leading-snug max-w-3xl">
                        {{ forum?.title ?? 'Onderwerp niet gevonden' }}
                    </h1>

                    <!-- Bookmark button -->
                    <button
                        v-if="forum"
                        @click="$emit('bookmark')"
                        :title="bookmarked ? 'Verwijder bladwijzer' : 'Opslaan'"
                        class="shrink-0 mt-1 w-9 h-9 flex items-center justify-center rounded-xl transition-colors"
                        :class="bookmarked
                            ? 'bg-[var(--accent)] text-[var(--primary)] hover:bg-[#d4b96a]'
                            : 'bg-white/10 text-white/60 hover:bg-white/20 hover:text-white'"
                    >
                        <i class="fas fa-bookmark text-sm"></i>
                    </button>
                </div>

                <div v-if="forum?.author" class="flex items-center gap-2 mt-3">
                    <span class="text-white/60 text-sm">Door</span>
                    <button
                        @click="router.push({ name: 'UserProfile', params: { id: forum.author.id } })"
                        class="flex items-center gap-1.5 cursor-pointer group"
                    >
                        <UserAvatarComponent
                            :name="forum.author.name"
                            :avatar-url="forum.author.avatarUrl"
                            :profile-color="forum.author.profileColor"
                            size="sm"
                            class="ring-2 ring-white/20 group-hover:ring-white/50 transition-all"
                        />
                        <span class="text-white font-medium text-sm group-hover:underline">
                            {{ forum.author.name }}
                        </span>
                    </button>
                </div>
            </template>
        </div>
    </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

defineProps<{
    forum: Forum | null
    isLoading: boolean
    formattedDate: string
    bookmarked?: boolean
}>()

defineEmits<{ bookmark: [] }>()

const router = useRouter()
</script>
