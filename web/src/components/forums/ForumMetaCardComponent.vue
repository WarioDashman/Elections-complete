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
            <button
                v-if="forum.author"
                @click="router.push({ name: 'UserProfile', params: { id: forum.author.id } })"
                class="flex items-center gap-2 hover:opacity-80 transition-opacity"
            >
                <UserAvatarComponent
                    :name="forum.author.name"
                    :avatar-url="forum.author.avatarUrl"
                    :profile-color="forum.author.profileColor"
                    size="sm"
                />
                <span class="text-sm font-semibold text-[var(--color-heading)] hover:text-[var(--primary-text)] transition-colors">
                    {{ forum.author.name }}
                </span>
            </button>
            <p v-else class="text-sm font-semibold text-[var(--color-heading)]">—</p>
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
import { useRouter } from 'vue-router'
import type { Forum } from '@/types'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

defineProps<{
    forum: Forum
    formattedDate: string
}>()

const router = useRouter()
</script>
