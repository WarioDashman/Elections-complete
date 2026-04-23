<template>
    <section>
        <ForumSectionHeaderComponent title="Alle onderwerpen" :count="forums.length" />

        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm divide-y divide-gray-50 overflow-hidden">
            <ForumRowComponent
                v-for="forum in forums"
                :key="forum.id"
                :forum="forum"
            />

            <div v-if="!forums.length" class="px-6 py-10 text-center text-gray-400 text-sm">
                Geen onderwerpen gevonden.
            </div>
        </div>
    </section>
</template>

<script setup lang="ts">
import type { Forum } from '@/types'
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'
import ForumRowComponent from './ForumRowComponent.vue'

defineProps<{ forums: Forum[] }>()
</script>
