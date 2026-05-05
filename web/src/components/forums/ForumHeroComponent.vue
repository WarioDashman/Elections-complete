<template>
    <div class="bg-[#15365f] text-white px-6 py-16">
        <div class="max-w-6xl mx-auto">
            <p class="text-blue-300 text-sm font-semibold uppercase tracking-widest mb-3">
                Tweede Kamer
            </p>
            <h1 class="text-4xl font-bold mb-3">Politieke Discussies</h1>
            <p class="text-blue-200 text-base max-w-xl">
                Actuele moties, schriftelijke vragen en debatten uit de Tweede Kamer over
                verkiezingen, formatie en coalitievorming.
            </p>

            <div v-if="error" class="mt-6 bg-red-500/20 border border-red-400/40 rounded-lg px-4 py-3 text-red-200 text-sm">
                {{ error }}
            </div>

            <div class="mt-10 flex gap-8">
                <div>
                    <p class="text-2xl font-bold">{{ forumCount }}</p>
                    <p class="text-blue-300 text-xs mt-0.5">Onderwerpen</p>
                </div>
                <div class="w-px bg-blue-700"></div>
                <div>
                    <p class="text-2xl font-bold">3</p>
                    <p class="text-blue-300 text-xs mt-0.5">Uitgelicht</p>
                </div>
                <div class="w-px bg-blue-700"></div>
                <div>
                    <p class="text-2xl font-bold">2023–2024</p>
                    <p class="text-blue-300 text-xs mt-0.5">Vergaderjaar</p>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    forumCount: number
    error: string | null
}>()
</script>
