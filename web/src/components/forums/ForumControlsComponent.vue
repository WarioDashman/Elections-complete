<template>
    <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
        <div class="max-w-6xl mx-auto flex items-center gap-3">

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

            <!-- Category filter dropdown -->
            <div class="relative" @click.stop>
                <button
                    class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:border-[#15365f] hover:text-[#15365f] transition-colors bg-white"
                    :class="activeCategory ? 'border-[#15365f] text-[#15365f] font-medium' : ''"
                    @click="categoryOpen = !categoryOpen"
                >
                    <i class="fas fa-filter text-xs"></i>
                    <span>{{ activeCategory || 'Categorie' }}</span>
                    <i
                        class="fas fa-chevron-down text-xs transition-transform duration-200"
                        :class="[categoryOpen ? 'rotate-180' : '', activeCategory ? 'text-[#C3A456]' : 'text-gray-400']"
                    ></i>
                </button>

                <div
                    v-if="categoryOpen"
                    class="absolute top-full left-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[140px] z-20"
                >
                    <button
                        class="flex items-center w-full px-4 py-2 text-sm transition-colors"
                        :class="!activeCategory ? 'font-semibold text-[#15365f]' : 'text-gray-500 hover:bg-gray-50'"
                        @click="emit('update:category', ''); categoryOpen = false"
                    >
                        Alle categorieën
                    </button>
                    <div class="my-1 border-t border-gray-100"></div>
                    <button
                        v-for="cat in categories"
                        :key="cat"
                        class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors"
                        :class="cat === activeCategory ? 'font-semibold text-[#15365f] bg-[#15365f]/5' : 'text-gray-500 hover:bg-gray-50'"
                        @click="emit('update:category', cat === activeCategory ? '' : cat); categoryOpen = false"
                    >
                        {{ cat }}
                        <i v-if="cat === activeCategory" class="fas fa-check text-xs text-[#C3A456]"></i>
                    </button>
                </div>
            </div>

            <!-- Sort dropdown -->
            <div class="relative" @click.stop>
                <button
                    class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:border-[#15365f] hover:text-[#15365f] transition-colors bg-white"
                    @click="sortOpen = !sortOpen"
                >
                    <i class="fas fa-arrow-down-wide-short text-xs"></i>
                    <span>{{ sortLabels[sort] }}</span>
                    <i
                        class="fas fa-chevron-down text-xs text-gray-400 transition-transform duration-200"
                        :class="sortOpen ? 'rotate-180' : ''"
                    ></i>
                </button>

                <div
                    v-if="sortOpen"
                    class="absolute top-full right-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[160px] z-20"
                >
                    <button
                        v-for="option in sortOptions"
                        :key="option.value"
                        class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors"
                        :class="sort === option.value ? 'font-semibold text-[#15365f] bg-[#15365f]/5' : 'text-gray-500 hover:bg-gray-50'"
                        @click="emit('update:sort', option.value); sortOpen = false"
                    >
                        <span class="flex items-center gap-2">
                            <i :class="['text-xs text-gray-400', option.icon]"></i>
                            {{ option.label }}
                        </span>
                        <i v-if="sort === option.value" class="fas fa-check text-xs text-[#C3A456]"></i>
                    </button>
                </div>
            </div>

        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'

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

const categoryOpen = ref(false)
const sortOpen = ref(false)

function closeAll() {
    categoryOpen.value = false
    sortOpen.value = false
}

onMounted(() => window.addEventListener('click', closeAll))
onUnmounted(() => window.removeEventListener('click', closeAll))

const sortOptions = [
    { value: 'newest', label: 'Nieuwste', icon: 'fas fa-clock' },
    { value: 'replies', label: 'Meeste reacties', icon: 'fas fa-comments' },
    { value: 'likes', label: 'Meeste likes', icon: 'fas fa-heart' },
]

const sortLabels: Record<string, string> = {
    newest: 'Nieuwste',
    replies: 'Meeste reacties',
    likes: 'Meeste likes',
}
</script>
