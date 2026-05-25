<template>
    <div class="min-h-screen bg-[var(--surface)]">

        <!-- ── Hero header ──────────────────────────────────────────── -->
        <div class="bg-[var(--primary)] text-white px-6 py-12">
            <div class="max-w-4xl mx-auto">
                <button
                    @click="router.back()"
                    class="flex items-center gap-2 text-white/60 hover:text-white text-sm mb-8 transition-colors group"
                >
                    <svg class="w-4 h-4 group-hover:-translate-x-0.5 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                    </svg>
                    Terug
                </button>

                <!-- Loading skeleton -->
                <div v-if="isLoading" class="animate-pulse flex items-center gap-5">
                    <div class="w-20 h-20 rounded-full bg-white/15"></div>
                    <div class="flex flex-col gap-2">
                        <div class="h-7 w-48 bg-white/15 rounded"></div>
                        <div class="h-4 w-32 bg-white/10 rounded"></div>
                    </div>
                </div>

                <!-- Profile header -->
                <div v-else-if="profile" class="flex flex-wrap items-center gap-6">
                    <!-- Avatar -->
                    <UserAvatarComponent
                        :name="profile.name"
                        :avatar-url="profile.avatarUrl"
                        :profile-color="profile.profileColor"
                        size="xl"
                        class="ring-4 ring-white/20"
                    />

                    <div class="flex-1 min-w-0">
                        <h1 class="text-3xl font-bold">{{ profile.name }}</h1>
                        <p v-if="profile.memberSince" class="text-white/60 text-sm mt-1">
                            Lid sinds {{ formatDateLong(profile.memberSince) }}
                        </p>

                        <!-- Follow button (only when logged in and not own profile) -->
                        <div v-if="authStore.isLoggedIn && !isOwnProfile" class="mt-4">
                            <button
                                @click="toggleFollow"
                                :disabled="followLoading"
                                :class="[
                                    'flex items-center gap-2 px-5 py-2 rounded-xl text-sm font-semibold transition-all',
                                    profile.followedByMe
                                        ? 'bg-white/10 text-white hover:bg-white/20 border border-white/20'
                                        : 'bg-[var(--accent)] text-[var(--primary)] hover:bg-[#d4b96a]',
                                    followLoading ? 'opacity-60 cursor-not-allowed' : ''
                                ]"
                            >
                                <i :class="profile.followedByMe ? 'fas fa-user-minus' : 'fas fa-user-plus'" class="text-xs"></i>
                                {{ profile.followedByMe ? 'Ontvolgen' : 'Volgen' }}
                            </button>
                        </div>
                        <p v-else-if="!authStore.isLoggedIn" class="mt-4">
                            <RouterLink to="/login" class="text-[var(--accent)] text-sm font-medium hover:underline">
                                Log in om te volgen
                            </RouterLink>
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <!-- ── Stats bar ─────────────────────────────────────────────── -->
        <div v-if="profile" class="bg-[var(--surface-card)] border-b border-[var(--color-border)]">
            <div class="max-w-4xl mx-auto px-6 py-5 flex flex-wrap gap-8">
                <div class="text-center">
                    <p class="text-2xl font-bold text-[var(--color-heading)]">{{ profile.forumCount }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Forums</p>
                </div>
                <div class="w-px bg-[var(--color-border)]"></div>
                <div class="text-center">
                    <p class="text-2xl font-bold text-[var(--color-heading)]">{{ profile.replyCount }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Reacties</p>
                </div>
                <div class="w-px bg-[var(--color-border)]"></div>
                <div class="text-center">
                    <p class="text-2xl font-bold text-[var(--color-heading)]">{{ profile.totalLikesReceived + profile.totalReplyLikesReceived }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Likes ontvangen</p>
                </div>
                <div class="w-px bg-[var(--color-border)]"></div>
                <div class="text-center">
                    <p class="text-2xl font-bold text-[var(--color-heading)]">{{ profile.followerCount }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Volgers</p>
                </div>
                <div class="w-px bg-[var(--color-border)]"></div>
                <div class="text-center">
                    <p class="text-2xl font-bold text-[var(--color-heading)]">{{ profile.followingCount }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Volgend</p>
                </div>
            </div>
        </div>

        <!-- ── Main content ───────────────────────────────────────────── -->
        <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-8">

            <!-- Error -->
            <div v-if="error" class="bg-[var(--surface-card)] border border-red-100 rounded-2xl p-10 text-center">
                <p class="text-red-500 text-sm">{{ error }}</p>
            </div>

            <!-- Loading skeleton -->
            <div v-else-if="isLoading" class="flex flex-col gap-4 animate-pulse">
                <div class="h-40 bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)]"></div>
                <div class="h-40 bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)]"></div>
            </div>

            <template v-else-if="profile">

                <!-- Recent forums -->
                <section class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
                    <div class="px-6 py-4 border-b border-[var(--color-border)]">
                        <h2 class="text-sm font-bold text-[var(--color-text-muted)] uppercase tracking-wider">
                            Recente forums
                            <span class="font-normal normal-case">({{ profile.forumCount }} totaal)</span>
                        </h2>
                    </div>

                    <div v-if="profile.recentForums.length === 0" class="px-6 py-8 text-center text-sm text-[var(--color-text-muted)]">
                        Nog geen forums geplaatst.
                    </div>

                    <div v-else class="divide-y divide-[var(--color-border)]">
                        <RouterLink
                            v-for="forum in profile.recentForums"
                            :key="forum.id"
                            :to="{ name: 'ForumDetailPage', params: { id: forum.id } }"
                            class="flex items-start gap-4 px-6 py-4 hover:bg-[var(--primary-tint)] transition-colors group"
                        >
                            <div class="flex-1 min-w-0">
                                <div class="flex items-center gap-2 flex-wrap mb-1">
                                    <span class="text-xs font-semibold px-2 py-0.5 rounded-full bg-[var(--accent-secondary-light)] text-[var(--accent-secondary)]">
                                        {{ forum.type }}
                                    </span>
                                    <span class="text-xs text-[var(--color-text-muted)]">{{ formatDate(forum.dateCreated) }}</span>
                                </div>
                                <p class="text-sm font-semibold text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors line-clamp-2">
                                    {{ forum.title }}
                                </p>
                                <p class="text-xs text-[var(--color-text-muted)] mt-1 line-clamp-1">
                                    {{ forum.description }}
                                </p>
                            </div>
                            <div class="shrink-0 flex flex-col items-end gap-1 text-xs text-[var(--color-text-muted)]">
                                <span class="flex items-center gap-1">
                                    <i class="fas fa-comment text-[10px]"></i>
                                    {{ forum.replyCount }}
                                </span>
                                <span class="flex items-center gap-1">
                                    <i class="fas fa-heart text-[10px]"></i>
                                    {{ forum.likeCount }}
                                </span>
                            </div>
                        </RouterLink>
                    </div>

                    <div v-if="profile.recentForums.length > 0 && profile.forumCount > 6" class="px-6 py-3 border-t border-[var(--color-border)] text-center">
                        <RouterLink
                            :to="{ name: 'ForumPage', query: { author: profile.id } }"
                            class="text-xs text-[var(--primary-text)] font-medium hover:underline"
                        >
                            Bekijk alle {{ profile.forumCount }} forums
                        </RouterLink>
                    </div>
                </section>

                <!-- About / activity card -->
                <section class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-6 flex flex-col gap-4">
                    <h2 class="text-sm font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Activiteit</h2>

                    <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
                        <div class="bg-[var(--surface)] rounded-xl p-4 text-center">
                            <p class="text-lg font-bold text-[var(--primary-text)]">{{ profile.forumCount }}</p>
                            <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Forums aangemaakt</p>
                        </div>
                        <div class="bg-[var(--surface)] rounded-xl p-4 text-center">
                            <p class="text-lg font-bold text-[var(--primary-text)]">{{ profile.replyCount }}</p>
                            <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Reacties geplaatst</p>
                        </div>
                        <div class="bg-[var(--surface)] rounded-xl p-4 text-center">
                            <p class="text-lg font-bold text-[var(--accent)]">{{ profile.totalLikesReceived }}</p>
                            <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Forum likes</p>
                        </div>
                        <div class="bg-[var(--surface)] rounded-xl p-4 text-center">
                            <p class="text-lg font-bold text-[var(--accent)]">{{ profile.totalReplyLikesReceived }}</p>
                            <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Reactie likes</p>
                        </div>
                    </div>
                </section>

            </template>
        </div>

        <!-- Login modal -->
        <ModalComponent
            v-if="showLoginModal"
            variant="info"
            title="Inloggen vereist"
            description="Je moet ingelogd zijn om gebruikers te volgen."
            confirm-text="Inloggen"
            cancel-text="Sluiten"
            @confirm="router.push('/login')"
            @cancel="showLoginModal = false"
        />
    </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import type { UserProfile } from '@/types'
import { getUserProfile, followUser, unfollowUser } from '@/services/userProfileService'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { formatDate, formatDateLong } from '@/utils/formatters'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const toastStore = useToastStore()

const profile = ref<UserProfile | null>(null)
const isLoading = ref(true)
const error = ref<string | null>(null)
const followLoading = ref(false)
const showLoginModal = ref(false)

const isOwnProfile = computed(() =>
    !!authStore.account && authStore.account.id === profile.value?.id
)

async function load() {
    const id = route.params.id as string
    try {
        profile.value = await getUserProfile(id)
    } catch {
        error.value = 'Gebruiker kon niet worden geladen.'
    } finally {
        isLoading.value = false
    }
}

async function toggleFollow() {
    if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
    if (!profile.value || followLoading.value) return

    followLoading.value = true
    const wasFollowing = profile.value.followedByMe

    // Optimistic update
    profile.value = {
        ...profile.value,
        followedByMe: !wasFollowing,
        followerCount: profile.value.followerCount + (wasFollowing ? -1 : 1),
    }

    try {
        if (wasFollowing) {
            await unfollowUser(profile.value.id)
            toastStore.show('Gebruiker ontvolgd', 'info')
        } else {
            await followUser(profile.value.id)
            toastStore.show('Je volgt nu ' + profile.value.name, 'success')
        }
    } catch {
        // Revert
        profile.value = {
            ...profile.value,
            followedByMe: wasFollowing,
            followerCount: profile.value.followerCount + (wasFollowing ? 1 : -1),
        }
        toastStore.show('Kon actie niet uitvoeren. Probeer opnieuw.', 'error')
    } finally {
        followLoading.value = false
    }
}

onMounted(load)
</script>
