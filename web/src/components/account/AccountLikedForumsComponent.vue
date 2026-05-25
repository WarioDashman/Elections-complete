<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { Forum } from '@/types'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'

const PAGE_SIZE = 5
const props = defineProps<{ forums: Forum[] }>()
const showAll = ref(false)

const visibleForums = computed(() =>
    showAll.value ? props.forums : props.forums.slice(0, PAGE_SIZE)
)
</script>

<template>
    <SectionPanelComponent icon="fas fa-heart" title="Gelikte onderwerpen" :count="forums.length" icon-class="text-[var(--accent)]">

        <div v-if="!forums.length" class="text-center py-8 text-[var(--color-text-muted)] text-sm">
            Je hebt nog geen onderwerpen geliked.
        </div>

        <div v-else class="flex flex-col divide-y divide-[var(--color-border)]">
            <RouterLink
                v-for="forum in visibleForums" :key="forum.id"
                :to="`/forums/${forum.id}`"
                class="flex items-start justify-between py-3 no-underline group"
            >
                <div class="flex-1 min-w-0 pr-4">
                    <p class="text-sm font-medium text-[var(--color-heading)] group-hover:text-[var(--primary-text)] truncate transition-colors">{{ forum.title }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">
                        <span class="px-1.5 py-0.5 bg-[var(--color-background-soft)] rounded text-[var(--color-text-muted)] mr-2">{{ forum.type }}</span>
                        door {{ forum.author?.name }}
                    </p>
                </div>
                <div class="flex items-center gap-1 shrink-0 text-xs text-[var(--accent)]">
                    <i class="fas fa-heart"></i> {{ forum.likeCount }}
                </div>
            </RouterLink>
        </div>

        <button v-if="forums.length > PAGE_SIZE"
            class="mt-4 text-xs text-[var(--primary-text)] hover:underline font-medium"
            @click="showAll = !showAll">
            {{ showAll ? 'Minder tonen' : `Alle ${forums.length} likes tonen` }}
        </button>

    </SectionPanelComponent>
</template>
