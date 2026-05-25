<template>
    <div class="bg-[var(--primary)] text-white px-6 py-14">
        <div class="max-w-3xl mx-auto flex items-center gap-6">
            <div
                class="w-16 h-16 rounded-full flex items-center justify-center shrink-0"
                :style="{ backgroundColor: avatarColor }"
            >
                <span class="text-2xl font-bold" :style="{ color: avatarTextColor }">{{ initial }}</span>
            </div>
            <div>
                <p class="text-white/60 text-xs font-semibold uppercase tracking-widest mb-1">Mijn account</p>
                <h1 class="text-3xl font-bold leading-tight">{{ account.name }}</h1>
                <div class="flex items-center gap-3 mt-1.5">
                    <p class="text-white/70 text-sm">{{ account.email }}</p>
                    <span class="px-2 py-0.5 rounded-full text-xs font-semibold"
                        :class="account.role === 'ADMIN' ? 'bg-[var(--accent)] text-[var(--primary)]' : 'bg-white/10 text-white/70'"
                    >
                        {{ account.role }}
                    </span>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { Account } from '@/types'

const COLORS: Record<string, string> = {
    '#C3A456': '#15365F', '#15365F': '#ffffff', '#2563eb': '#ffffff',
    '#16a34a': '#ffffff', '#dc2626': '#ffffff', '#9333ea': '#ffffff',
    '#0891b2': '#ffffff', '#374151': '#ffffff',
}

const props = defineProps<{ account: Account }>()
const initial = computed(() => props.account.name?.charAt(0).toUpperCase() ?? '?')
const avatarColor = ref('#C3A456')
const avatarTextColor = computed(() => COLORS[avatarColor.value] ?? '#15365F')

onMounted(() => {
    const saved = localStorage.getItem('account_avatar_color')
    if (saved && COLORS[saved]) avatarColor.value = saved
})
</script>
