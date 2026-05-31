<template>
    <div class="bg-[var(--surface-card)] border border-[var(--primary-text)]/20 rounded-2xl shadow-sm overflow-hidden">
        <!-- Header bar -->
        <div class="bg-[var(--primary-tint)] border-b border-[var(--primary-text)]/10 px-5 py-3 flex items-center gap-2">
            <i class="fas fa-shield-check text-sm text-[var(--primary-text)]"></i>
            <span class="text-xs font-semibold text-[var(--primary-text)] uppercase tracking-wider">Jouw onderwerp</span>
        </div>

        <div class="p-5 flex flex-col gap-5">
            <!-- Stats row -->
            <div class="grid grid-cols-3 gap-4">
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-[var(--surface)]">
                    <i class="fas fa-eye text-lg text-[var(--color-text-muted)]"></i>
                    <span class="text-lg font-bold text-[var(--color-heading)]">{{ forum.viewCount }}</span>
                    <span class="text-xs text-[var(--color-text-muted)]">weergaven</span>
                </div>
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-[var(--surface)]">
                    <i class="fas fa-comment text-lg text-[var(--color-text-muted)]"></i>
                    <span class="text-lg font-bold text-[var(--color-heading)]">{{ forum.replyCount }}</span>
                    <span class="text-xs text-[var(--color-text-muted)]">reacties</span>
                </div>
                <div class="flex flex-col items-center gap-1 p-3 rounded-xl bg-[var(--surface)]">
                    <i class="fas fa-calendar text-lg text-[var(--color-text-muted)]"></i>
                    <span class="text-lg font-bold text-[var(--color-heading)]">{{ daysSinceCreated }}</span>
                    <span class="text-xs text-[var(--color-text-muted)]">dagen oud</span>
                </div>
            </div>

            <!-- Action buttons -->
            <div class="flex gap-3">
                <button
                    @click="$emit('edit')"
                    class="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-[var(--primary-text)] text-[var(--primary-text)] text-sm font-medium hover:bg-[var(--primary)] hover:text-white transition-colors duration-150"
                >
                    <i class="fas fa-pen text-sm"></i>
                    Bewerken
                </button>
                <button
                    @click="$emit('delete')"
                    class="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-[var(--danger-border)] text-[var(--color-danger-text)] text-sm font-medium hover:bg-red-500 hover:text-white hover:border-red-500 transition-colors duration-150"
                >
                    <i class="fas fa-trash text-sm"></i>
                    Verwijderen
                </button>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Forum } from '@/types'

const props = defineProps<{ forum: Forum }>()
defineEmits<{ edit: []; delete: [] }>()

const daysSinceCreated = computed(() => {
    const created = new Date(props.forum.dateCreated)
    const now = new Date()
    return Math.floor((now.getTime() - created.getTime()) / (1000 * 60 * 60 * 24))
})
</script>
