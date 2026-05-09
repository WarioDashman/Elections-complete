<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-comments text-sm"></i> Mijn onderwerpen
            <span class="ml-auto text-xs font-normal text-gray-400">{{ forums.length }} totaal</span>
        </h2>

        <div v-if="!forums.length" class="text-center py-8 text-gray-400 text-sm">
            Je hebt nog geen onderwerpen aangemaakt.
            <RouterLink to="/forums/new" class="block mt-2 text-[#15365F] font-medium hover:underline">
                Maak je eerste onderwerp aan →
            </RouterLink>
        </div>

        <div v-else class="flex flex-col divide-y divide-gray-50">
            <RouterLink
                v-for="forum in visibleForums"
                :key="forum.id"
                :to="`/forums/${forum.id}`"
                class="flex items-start justify-between py-3 no-underline group"
            >
                <div class="flex-1 min-w-0 pr-4">
                    <p class="text-sm font-medium text-gray-800 group-hover:text-[#15365F] truncate transition-colors">{{ forum.title }}</p>
                    <p class="text-xs text-gray-400 mt-0.5">
                        <span class="px-1.5 py-0.5 bg-gray-100 rounded text-gray-500 mr-2">{{ forum.type }}</span>
                        {{ formatDate(forum.dateCreated) }}
                    </p>
                </div>
                <div class="flex items-center gap-3 shrink-0 text-xs text-gray-400">
                    <span class="flex items-center gap-1">
                        <i class="fas fa-comment"></i> {{ forum.replyCount }}
                    </span>
                    <span class="flex items-center gap-1">
                        <i class="fas fa-heart"></i> {{ forum.likeCount }}
                    </span>
                </div>
            </RouterLink>
        </div>

        <button
            v-if="forums.length > PAGE_SIZE"
            class="mt-4 text-xs text-[#15365F] hover:underline font-medium"
            @click="showAll = !showAll"
        >
            {{ showAll ? 'Minder tonen' : `Alle ${forums.length} onderwerpen tonen` }}
        </button>
    </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { Forum } from '@/types'

const PAGE_SIZE = 5

const props = defineProps<{ forums: Forum[] }>()
const showAll = ref(false)

const visibleForums = computed(() =>
    showAll.value ? props.forums : props.forums.slice(0, PAGE_SIZE)
)

function formatDate(date: string) {
    return new Date(date).toLocaleDateString('nl-NL', { day: 'numeric', month: 'short', year: 'numeric' })
}
</script>
