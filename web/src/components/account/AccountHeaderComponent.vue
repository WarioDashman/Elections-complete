<template>
    <div class="bg-[var(--primary)] text-white px-6 py-12">
        <div class="max-w-3xl mx-auto flex items-center gap-6">

            <!-- Avatar -->
            <UserAvatarComponent
                :name="account.name"
                :avatar-url="account.avatarUrl"
                :profile-color="account.profileColor ?? avatarColor"
                size="xl"
                class="ring-4 ring-white/20 shrink-0"
            />

            <div class="flex-1 min-w-0">
                <p class="text-white/60 text-xs font-semibold uppercase tracking-widest mb-1">Mijn account</p>
                <h1 class="text-3xl font-bold leading-tight truncate">{{ account.name }}</h1>
                <div class="flex items-center gap-3 mt-1.5 flex-wrap">
                    <p class="text-white/70 text-sm">{{ account.email }}</p>
                    <span class="px-2 py-0.5 rounded-full text-xs font-semibold"
                        :class="account.role === 'ADMIN' ? 'bg-[var(--accent)] text-[var(--primary)]' : 'bg-white/10 text-white/70'"
                    >
                        {{ account.role }}
                    </span>
                </div>

                <!-- Followers / following -->
                <div class="flex items-center gap-5 mt-3">
                    <div>
                        <span class="text-white font-bold text-lg">{{ followersCount }}</span>
                        <span class="text-white/60 text-sm ml-1.5">volgers</span>
                    </div>
                    <div class="w-px h-4 bg-white/20"></div>
                    <div>
                        <span class="text-white font-bold text-lg">{{ followingCount }}</span>
                        <span class="text-white/60 text-sm ml-1.5">volgend</span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { Account } from '@/types'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

const COLORS: Record<string, string> = {
    '#C3A456': '#15365F', '#15365F': '#ffffff', '#2563eb': '#ffffff',
    '#16a34a': '#ffffff', '#dc2626': '#ffffff', '#9333ea': '#ffffff',
    '#0891b2': '#ffffff', '#374151': '#ffffff',
}

const props = defineProps<{
    account: Account
    followersCount?: number
    followingCount?: number
}>()

const initial = computed(() => props.account.name?.charAt(0).toUpperCase() ?? '?')
const avatarColor = ref(props.account.profileColor ?? '#C3A456')

onMounted(() => {
    const saved = localStorage.getItem('account_avatar_color')
    if (saved && COLORS[saved]) avatarColor.value = saved
})
</script>
