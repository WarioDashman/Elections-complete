<template>
    <div class="bg-[#15365F] text-white px-6 py-14">
        <div class="max-w-3xl mx-auto flex items-center gap-6">
            <div class="w-16 h-16 rounded-full bg-[#C3A456] flex items-center justify-center shrink-0">
                <span class="text-2xl font-bold text-[#15365F]">{{ initial }}</span>
            </div>
            <div>
                <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-1">Mijn account</p>
                <h1 class="text-3xl font-bold leading-tight">{{ account.name }}</h1>
                <div class="flex items-center gap-3 mt-1.5">
                    <p class="text-blue-200 text-sm">{{ account.email }}</p>
                    <span class="px-2 py-0.5 rounded-full text-xs font-semibold"
                        :class="account.role === 'ADMIN' ? 'bg-[#C3A456] text-[#15365F]' : 'bg-white/10 text-white/70'"
                    >
                        {{ account.role }}
                    </span>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Account } from '@/types'

const props = defineProps<{ account: Account }>()

const initial = computed(() => props.account.name?.charAt(0).toUpperCase() ?? '?')
</script>
