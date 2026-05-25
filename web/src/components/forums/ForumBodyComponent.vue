<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-6 flex flex-col gap-5">
        <div>
            <h2 class="text-sm font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-4">Discussie</h2>
            <p class="text-sm text-[var(--color-text)] leading-relaxed whitespace-pre-line">{{ description }}</p>
        </div>

        <div class="flex items-center gap-4 pt-2 border-t border-[var(--color-border)]">
            <button
                @click="handleLikeClick"
                :title="isLoggedIn ? (liked ? 'Like verwijderen' : 'Like geven') : 'Log in om te liken'"
                :class="[
                    'flex items-center gap-2 text-sm font-medium rounded-xl px-4 py-2 transition-all duration-150',
                    liked
                        ? 'bg-red-500/10 text-[var(--color-danger-text)] hover:bg-red-500/20'
                        : 'bg-[var(--surface)] text-[var(--color-text-muted)] hover:bg-[var(--color-background-soft)] hover:text-[var(--color-text)]',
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
                    class="w-8 h-8 flex items-center justify-center rounded-lg text-[var(--color-text-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-background-soft)] transition-colors"
                    title="Opties"
                >
                    <i class="fas fa-ellipsis-vertical text-sm"></i>
                </button>
                <div
                    v-if="menuOpen"
                    class="absolute right-0 top-9 z-20 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-lg py-1 min-w-[140px]"
                >
                    <button
                        @click="onReport"
                        class="w-full text-left px-4 py-2 text-sm text-[var(--color-danger-text)] hover:bg-[var(--danger-bg-hover)] flex items-center gap-2 transition-colors"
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
