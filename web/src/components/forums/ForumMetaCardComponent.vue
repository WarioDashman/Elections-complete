<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-5 flex flex-wrap gap-8">
        <div>
            <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Categorie</p>
            <p class="text-sm font-semibold text-[var(--color-heading)]">{{ forum.type ?? '—' }}</p>
        </div>
        <div class="w-px bg-[var(--color-background-soft)]"></div>
        <div>
            <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Geplaatst op</p>
            <p class="text-sm font-semibold text-[var(--color-heading)]">{{ formattedDate }}</p>
        </div>
        <div class="w-px bg-[var(--color-background-soft)]"></div>
        <div>
            <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Auteur</p>
            <p class="text-sm font-semibold text-[var(--color-heading)]">{{ forum.author?.name ?? '—' }}</p>
        </div>
        <div class="w-px bg-[var(--color-background-soft)]"></div>
        <div>
            <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Reacties</p>
            <p class="text-sm font-semibold text-[var(--color-heading)]">{{ forum.replyCount }}</p>
        </div>
        <div class="w-px bg-[var(--color-background-soft)]"></div>
        <div>
            <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Weergaven</p>
            <p class="text-sm font-semibold text-[var(--color-heading)]">{{ forum.viewCount }}</p>
        </div>
    </div>
</template>

<script setup lang="ts">
import type { Forum } from '@/types'

defineProps<{
    forum: Forum
    formattedDate: string
}>()
</script>
