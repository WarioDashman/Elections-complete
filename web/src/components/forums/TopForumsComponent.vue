<template>
    <section>
        <ForumSectionHeaderComponent title="Uitgelicht" />

        <div v-if="forums.length" class="grid grid-cols-1 lg:grid-cols-3 gap-5">
            <!-- Big featured card -->
            <div :class="forums.length > 1 ? 'lg:col-span-2' : 'lg:col-span-3'">
                <ForumCardComponent v-if="forums[0]" :forum="forums[0]" class="h-full" />
            </div>

            <!-- Two smaller cards stacked (only if there are more) -->
            <div v-if="forums.length > 1" class="flex flex-col gap-5">
                <ForumCardComponent v-for="forum in forums.slice(1)" :key="forum.id" :forum="forum" class="flex-1" />
            </div>
        </div>

        <p v-else class="text-gray-400 text-sm">Geen uitgelichte onderwerpen beschikbaar.</p>
    </section>
</template>

<script setup lang="ts">
import type { Forum } from '@/types'
import ForumCardComponent from './ForumCardComponent.vue'
import ForumSectionHeaderComponent from './ForumSectionHeaderComponent.vue'

defineProps<{ forums: Forum[] }>()
</script>
