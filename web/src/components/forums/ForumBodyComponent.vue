<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col gap-5">
        <div>
            <h2 class="text-sm font-bold text-gray-400 uppercase tracking-wider mb-4">Discussie</h2>
            <p class="text-sm text-gray-600 leading-relaxed whitespace-pre-line">{{ description }}</p>
        </div>

        <div class="flex items-center gap-4 pt-2 border-t border-gray-100">
            <button
                @click="handleLikeClick"
                :title="isLoggedIn ? (liked ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                :class="[
                    'flex items-center gap-2 text-sm font-medium rounded-xl px-4 py-2 transition-all duration-150',
                    liked
                        ? 'bg-red-50 text-red-500 hover:bg-red-100'
                        : 'bg-gray-50 text-gray-400 hover:bg-gray-100 hover:text-gray-600',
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

            <!-- 3-dots report menu (logged-in, not own forum) -->
            <div v-if="isLoggedIn && !isOwnForum" class="relative ml-auto" @click.stop>
                <button
                    @click="menuOpen = !menuOpen"
                    class="w-8 h-8 flex items-center justify-center rounded-lg text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors"
                    title="Opties"
                >
                    <i class="fas fa-ellipsis-v text-sm"></i>
                </button>
                <div
                    v-if="menuOpen"
                    class="absolute right-0 top-9 z-20 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[140px]"
                >
                    <button
                        @click="onReport"
                        class="w-full text-left px-4 py-2 text-sm text-red-500 hover:bg-red-50 flex items-center gap-2 transition-colors"
                    >
                        <i class="fas fa-flag text-xs"></i>
                        Melden
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const props = defineProps<{
    description: string
    likeCount: number
    liked: boolean
    isLoggedIn: boolean
    isOwnForum: boolean
}>()

const emit = defineEmits<{
    toggleLike: []
    report: []
    requireLogin: []
}>()

const menuOpen = ref(false)

function onReport() {
    menuOpen.value = false
    emit('report')
}

function handleLikeClick() {
    if (!props.isLoggedIn) {
        emit('requireLogin')
    } else {
        emit('toggleLike')
    }
}

function closeMenu() {
    menuOpen.value = false
}

onMounted(() => window.addEventListener('click', closeMenu))
onUnmounted(() => window.removeEventListener('click', closeMenu))
</script>
