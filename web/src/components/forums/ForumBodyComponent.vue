<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col gap-5">
        <div>
            <h2 class="text-sm font-bold text-gray-400 uppercase tracking-wider mb-4">Discussie</h2>
            <p class="text-sm text-gray-600 leading-relaxed whitespace-pre-line">{{ description }}</p>
        </div>

        <div class="flex items-center gap-4 pt-2 border-t border-gray-100">
            <button
                @click="$emit('toggleLike')"
                :disabled="!isLoggedIn"
                :title="isLoggedIn ? (liked ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                :class="[
                    'flex items-center gap-2 text-sm font-medium rounded-xl px-4 py-2 transition-all duration-150',
                    liked
                        ? 'bg-red-50 text-red-500 hover:bg-red-100'
                        : 'bg-gray-50 text-gray-400 hover:bg-gray-100 hover:text-gray-600',
                    !isLoggedIn && 'cursor-default opacity-60'
                ]"
            >
                <svg
                    :class="['w-5 h-5 transition-transform duration-150', liked ? 'scale-110' : '']"
                    :fill="liked ? 'currentColor' : 'none'"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                >
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                </svg>
                <span>{{ likeCount }} {{ likeCount === 1 ? 'like' : 'likes' }}</span>
            </button>
        </div>
    </div>
</template>

<script setup lang="ts">
defineProps<{
    description: string
    likeCount: number
    liked: boolean
    isLoggedIn: boolean
}>()

defineEmits<{ toggleLike: [] }>()
</script>
