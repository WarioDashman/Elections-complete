<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-heart text-sm text-[#C3A456]"></i> Gelikte onderwerpen
            <span class="ml-auto text-xs font-normal text-gray-400">{{ forums.length }} totaal</span>
        </h2>

        <div v-if="!forums.length" class="text-center py-8 text-gray-400 text-sm">
            Je hebt nog geen onderwerpen geliked.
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
                        door {{ forum.author?.name }}
                    </p>
                </div>
                <div class="flex items-center gap-1 shrink-0 text-xs text-[#C3A456]">
                    <i class="fas fa-heart"></i> {{ forum.likeCount }}
                </div>
            </RouterLink>
        </div>

        <button
            v-if="forums.length > PAGE_SIZE"
            class="mt-4 text-xs text-[#15365F] hover:underline font-medium"
            @click="showAll = !showAll"
        >
            {{ showAll ? 'Minder tonen' : `Alle ${forums.length} likes tonen` }}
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
</script>
