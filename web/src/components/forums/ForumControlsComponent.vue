<template>
    <div class="sticky top-20 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm px-6 py-3">
        <div class="max-w-6xl mx-auto flex items-center gap-3">

            <div class="flex-1 min-w-[180px]">
                <SearchInputComponent
                    :model-value="search"
                    placeholder="Zoek een onderwerp…"
                    @update:model-value="emit('update:search', $event)"
                />
            </div>

            <FilterDropdownComponent
                :model-value="activeCategory"
                :options="categories"
                label="Categorie"
                @update:model-value="emit('update:category', $event)"
            />

            <SortDropdownComponent
                :model-value="sort"
                :options="sortOptions"
                @update:model-value="emit('update:sort', $event)"
            />

        </div>
    </div>
</template>

<script setup lang="ts">
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import FilterDropdownComponent from '@/components/FilterDropdownComponent.vue'
import SortDropdownComponent from '@/components/SortDropdownComponent.vue'
import type { SortOption } from '@/components/SortDropdownComponent.vue'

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

const sortOptions: SortOption[] = [
    { value: 'newest',  label: 'Nieuwste',        icon: 'fas fa-clock'    },
    { value: 'replies', label: 'Meeste reacties',  icon: 'fas fa-comments' },
    { value: 'likes',   label: 'Meeste likes',     icon: 'fas fa-heart'    },
]
</script>
