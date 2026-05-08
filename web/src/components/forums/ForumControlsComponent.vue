<template>
    <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
        <div class="max-w-6xl mx-auto flex flex-wrap items-center gap-3">

            <!-- Search -->
            <div class="relative flex-1 min-w-[180px]">
                <i class="fas fa-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-xs pointer-events-none"></i>
                <input
                    :value="search"
                    @input="emit('update:search', ($event.target as HTMLInputElement).value)"
                    type="search"
                    placeholder="Zoek een onderwerp…"
                    class="w-full pl-8 pr-4 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                />
            </div>

            <!-- Category filter -->
            <div class="flex items-center gap-1.5 flex-wrap">
                <button
                    v-for="cat in categories"
                    :key="cat"
                    @click="emit('update:category', cat === activeCategory ? '' : cat)"
                    class="px-3 py-1.5 rounded-lg text-xs font-medium transition-colors border"
                    :class="cat === activeCategory
                        ? 'bg-[#15365f] text-white border-[#15365f]'
                        : 'bg-white text-gray-500 border-gray-200 hover:border-[#15365f] hover:text-[#15365f]'"
                >
                    {{ cat }}
                </button>
            </div>

            <!-- Sort -->
            <select
                :value="sort"
                @change="emit('update:sort', ($event.target as HTMLSelectElement).value)"
                class="ml-auto pl-3 pr-8 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 bg-white focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors appearance-none cursor-pointer"
            >
                <option value="newest">Nieuwste</option>
                <option value="replies">Meeste reacties</option>
                <option value="likes">Meeste likes</option>
            </select>

        </div>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    search: string
    activeCategory: string
    sort: string
    categories: string[]
}>()

const emit = defineEmits<{
    'update:search': [value: string]
    'update:category': [value: string]
    'update:sort': [value: string]
}>()
</script>
