<template>
    <div class="min-h-screen bg-[var(--surface)]">
        <ForumDetailHeaderComponent
            :forum="forum"
            :is-loading="isLoading"
            :formatted-date="formattedDate"
            :bookmarked="isBookmarked"
            @bookmark="handleBookmark"
        />

        <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-8">

            <!-- Loading skeleton -->
            <div v-if="isLoading" class="flex flex-col gap-6 animate-pulse">
                <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-2xl p-5 flex gap-8">
                    <div v-for="i in 3" :key="i" class="flex flex-col gap-2">
                        <div class="h-3 w-16 bg-[var(--color-background-soft)] rounded"></div>
                        <div class="h-4 w-24 bg-[var(--color-background-mute)] rounded"></div>
                    </div>
                </div>
                <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-2xl p-6 flex flex-col gap-3">
                    <div class="h-3 w-full bg-[var(--color-background-soft)] rounded"></div>
                    <div class="h-3 w-3/4 bg-[var(--color-background-soft)] rounded"></div>
                </div>
            </div>

            <!-- Error state -->
            <div v-else-if="error" class="bg-[var(--surface-card)] border border-red-100 rounded-2xl p-10 text-center shadow-sm">
                <p class="text-red-500 text-sm mb-4">{{ error }}</p>
                <button @click="router.push('/forums')" class="text-sm text-[var(--primary-text)] font-medium hover:underline">
                    Terug naar forums
                </button>
            </div>

            <!-- Not found -->
            <div v-else-if="!forum" class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-2xl p-10 text-center shadow-sm">
                <p class="text-[var(--color-text-muted)] text-sm">Dit onderwerp kon niet worden gevonden.</p>
                <button @click="router.push('/forums')" class="mt-4 text-sm text-[var(--primary-text)] font-medium hover:underline">
                    Terug naar forums
                </button>
            </div>

            <!-- Content -->
            <template v-else>
                <!-- Owner menu (only visible to the author) -->
                <ForumOwnerMenuComponent
                    v-if="isOwnForum"
                    :forum="forum"
                    @edit="handleEdit"
                    @delete="handleDelete"
                />

                <ForumMetaCardComponent :forum="forum" :formatted-date="formattedDate" />

                <ForumBodyComponent
                    :description="forum.description"
                    :like-count="forum.likeCount"
                    :liked="forum.likedByMe"
                    :is-logged-in="authStore.isLoggedIn"
                    :is-own-forum="isOwnForum"
                    @toggle-like="handleForumLike"
                    @report="openReportModal('forum', forum.id)"
                    @require-login="showLoginModal = true"
                />

                <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-6 flex flex-col gap-6">
                    <h2 class="text-sm font-bold text-[var(--color-text-muted)] uppercase tracking-wider">
                        Reacties <span class="text-[var(--color-text-muted)] font-normal normal-case">({{ replies.length }})</span>
                    </h2>

                    <ForumReplyListComponent
                        :replies="replies"
                        :current-account-id="authStore.account?.id ?? null"
                        :is-logged-in="authStore.isLoggedIn"
                        @toggle-like="handleReplyLike"
                        @report="(replyId) => openReportModal('reply', replyId)"
                        @require-login="showLoginModal = true"
                        @submit-reply="({ content, parentReplyId }) => handleReplySubmit({ content, parentReplyId })"
                    />

                    <hr class="border-[var(--color-border)]" />

                    <ForumReplyFormComponent
                        v-if="authStore.isLoggedIn"
                        :is-submitting="isSubmitting"
                        :submit-error="submitError"
                        @submit="handleReplySubmit"
                    />
                    <p v-else class="text-sm text-[var(--color-text-muted)]">
                        <RouterLink to="/login" class="text-[var(--primary-text)] font-medium hover:underline">Log in</RouterLink>
                        om een reactie te plaatsen.
                    </p>
                </div>
            </template>
        </div>

        <!-- Delete confirmation modal -->
        <ModalComponent
            v-if="showDeleteModal"
            variant="danger"
            title="Onderwerp verwijderen?"
            description="Dit kan niet ongedaan worden gemaakt."
            confirm-text="Verwijderen"
            :loading="isDeleting"
            @confirm="confirmDelete"
            @cancel="showDeleteModal = false"
        />

        <!-- Report modal -->
        <ModalComponent
            v-if="showReportModal"
            variant="danger"
            :title="reportTarget.type === 'forum' ? 'Onderwerp melden' : 'Reactie melden'"
            description="Selecteer een reden voor je melding."
            confirm-text="Melden"
            :confirm-disabled="!reportReason || reportSuccess"
            :loading="isReporting"
            @confirm="submitReport"
            @cancel="closeReportModal"
        >
            <!-- Reason options -->
            <div class="flex flex-col gap-2">
                <label
                    v-for="option in REPORT_REASONS"
                    :key="option"
                    class="flex items-center gap-3 p-3 rounded-xl border cursor-pointer transition-colors"
                    :class="reportReason === option ? 'border-[var(--primary-text)] bg-[var(--primary-tint)]' : 'border-[var(--color-border)] hover:border-[var(--color-border-hover)]'"
                >
                    <input type="radio" :value="option" v-model="reportReason" class="accent-[var(--primary)]" />
                    <span class="text-sm text-[var(--color-text)]">{{ option }}</span>
                </label>
            </div>

            <!-- Anonymous toggle -->
            <label class="flex items-center gap-3 cursor-pointer select-none mt-1">
                <div
                    @click="reportAnonymous = !reportAnonymous"
                    :class="[
                        'w-10 h-5 rounded-full transition-colors duration-200 relative shrink-0',
                        reportAnonymous ? 'bg-[var(--accent-secondary)]' : 'bg-[var(--color-background-mute)]'
                    ]"
                >
                    <span
                        :class="[
                            'absolute top-0.5 w-4 h-4 rounded-full bg-[var(--surface-card)] shadow transition-transform duration-200',
                            reportAnonymous ? 'translate-x-5' : 'translate-x-0.5'
                        ]"
                    ></span>
                </div>
                <span class="text-sm text-[var(--color-text)]">Anoniem melden</span>
            </label>

            <p v-if="reportError" class="text-xs text-red-500 -mt-1">{{ reportError }}</p>
            <p v-if="reportSuccess" class="text-xs text-[var(--color-success-text)] -mt-1">Melding ingediend. Bedankt!</p>
        </ModalComponent>

        <!-- Login required modal -->
        <ModalComponent
            v-if="showLoginModal"
            variant="info"
            title="Inloggen vereist"
            description="Je moet ingelogd zijn om te liken of op te slaan."
            confirm-text="Inloggen"
            cancel-text="Sluiten"
            @confirm="router.push('/login')"
            @cancel="showLoginModal = false"
        />
    </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { RouterLink } from 'vue-router'
import type { Reply, Forum } from '@/types'
import { getForumById, deleteForum, toggleForumLike } from '@/services/forumService'
import { getMyBookmarks, toggleForumBookmark } from '@/services/bookmarkService'
import { getAllRepliesByForumId, createReply, toggleReplyLike } from '@/services/replyService'
import { reportForum, reportReply } from '@/services/reportService'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { formatDateLong } from '@/utils/formatters'
import { REPORT_REASONS } from '@/utils/constants'
import ForumDetailHeaderComponent from '@/components/forums/ForumDetailHeaderComponent.vue'
import ForumMetaCardComponent from '@/components/forums/ForumMetaCardComponent.vue'
import ForumBodyComponent from '@/components/forums/ForumBodyComponent.vue'
import ForumReplyListComponent from '@/components/forums/ForumReplyListComponent.vue'
import ForumReplyFormComponent from '@/components/forums/ForumReplyFormComponent.vue'
import ForumOwnerMenuComponent from '@/components/forums/ForumOwnerMenuComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'

const forum = ref<Forum | null>(null)
const replies = ref<Reply[]>([])
const formId = ref<string | null>(null)
const error = ref<string | null>(null)
const isLoading = ref(true)
const isSubmitting = ref(false)
const submitError = ref<string | null>(null)
const showDeleteModal = ref(false)
const isDeleting = ref(false)
const showLoginModal = ref(false)
const isBookmarked = ref(false)
const bookmarkLoading = ref(false)
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const toastStore = useToastStore()

// Report modal state
const showReportModal = ref(false)
const reportTarget = ref<{ type: 'forum' | 'reply'; id: number }>({ type: 'forum', id: 0 })
const reportReason = ref('')
const reportAnonymous = ref(false)
const reportError = ref<string | null>(null)
const reportSuccess = ref(false)
const isReporting = ref(false)

const isOwnForum = computed(() =>
    !!authStore.account && !!forum.value && forum.value.author?.id === authStore.account.id
)

function openReportModal(type: 'forum' | 'reply', id: number) {
    reportTarget.value = { type, id }
    reportReason.value = ''
    reportAnonymous.value = false
    reportError.value = null
    reportSuccess.value = false
    showReportModal.value = true
}

function closeReportModal() {
    showReportModal.value = false
}

async function submitReport() {
    if (!reportReason.value) return
    isReporting.value = true
    reportError.value = null
    try {
        const payload = { reason: reportReason.value, anonymous: reportAnonymous.value }
        if (reportTarget.value.type === 'forum') {
            await reportForum(reportTarget.value.id, payload)
        } else {
            await reportReply(reportTarget.value.id, payload)
        }
        reportSuccess.value = true
        setTimeout(() => closeReportModal(), 1500)
    } catch {
        reportError.value = 'Melding kon niet worden verstuurd. Probeer opnieuw.'
    } finally {
        isReporting.value = false
    }
}

async function fetchForum() {
    if (!formId.value) {
        isLoading.value = false
        return
    }
    try {
        forum.value = await getForumById(formId.value)
    } catch {
        error.value = 'Het onderwerp kon niet worden geladen.'
    } finally {
        isLoading.value = false
    }

    if (authStore.isLoggedIn && forum.value) {
        try {
            const bookmarks = await getMyBookmarks()
            isBookmarked.value = bookmarks.forumIds.includes(forum.value.id)
        } catch { /* non-critical */ }
    }
}

async function fetchReplies() {
    if (!formId.value) return
    try {
        replies.value = await getAllRepliesByForumId(formId.value)
    } catch {
        // non-blocking: replies section will just be empty
    }
}

async function handleReplySubmit(payload: { content: string; parentReplyId?: number | null }) {
    if (!formId.value) return
    isSubmitting.value = true
    submitError.value = null
    try {
        const created = await createReply({
            forumId: formId.value,
            content: payload.content.trim(),
            parentReplyId: payload.parentReplyId ?? null,
        })
        replies.value.push(created)
    } catch {
        submitError.value = 'Reactie kon niet worden verstuurd. Probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}

async function handleForumLike() {
    if (!formId.value || !forum.value) return
    const wasLiked = forum.value.likedByMe
    // Optimistic update
    forum.value = {
        ...forum.value,
        likeCount: forum.value.likeCount + (wasLiked ? -1 : 1),
        likedByMe: !wasLiked,
    }
    try {
        const result = await toggleForumLike(formId.value)
        forum.value = { ...forum.value, likeCount: result.likeCount, likedByMe: result.liked }
    } catch {
        // Revert
        forum.value = { ...forum.value, likeCount: forum.value.likeCount + (wasLiked ? 1 : -1), likedByMe: wasLiked }
        toastStore.show('Kon like niet opslaan', 'error')
    }
}

async function handleReplyLike(replyId: number) {
    const idx = replies.value.findIndex(r => r.id === replyId)
    if (idx === -1) return
    const prev = replies.value[idx]!
    const wasLiked = prev.likedByMe
    // Optimistic update
    replies.value[idx] = { ...prev, likeCount: prev.likeCount + (wasLiked ? -1 : 1), likedByMe: !wasLiked }
    try {
        const result = await toggleReplyLike(String(replyId))
        replies.value[idx] = { ...replies.value[idx]!, likeCount: result.likeCount, likedByMe: result.liked }
    } catch {
        // Revert
        replies.value[idx] = prev
        toastStore.show('Kon like niet opslaan', 'error')
    }
}

async function handleBookmark() {
    if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
    if (bookmarkLoading.value || !forum.value) return
    const prev = isBookmarked.value
    isBookmarked.value = !isBookmarked.value  // Optimistic
    bookmarkLoading.value = true
    try {
        const result = await toggleForumBookmark(forum.value.id)
        isBookmarked.value = result.bookmarked
        toastStore.show(result.bookmarked ? 'Forum opgeslagen' : 'Bladwijzer verwijderd', result.bookmarked ? 'success' : 'info')
    } catch {
        isBookmarked.value = prev  // Revert
        toastStore.show('Kon bladwijzer niet opslaan', 'error')
    } finally {
        bookmarkLoading.value = false
    }
}

function handleEdit() {
    router.push(`/forums/${formId.value}/edit`)
}

function handleDelete() {
    showDeleteModal.value = true
}

async function confirmDelete() {
    if (!formId.value) return
    isDeleting.value = true
    try {
        await deleteForum(formId.value)
        router.replace('/forums')
    } catch {
        showDeleteModal.value = false
    } finally {
        isDeleting.value = false
    }
}

const formattedDate = computed(() =>
    forum.value?.dateCreated ? formatDateLong(forum.value.dateCreated) : '—'
)

onMounted(() => {
    const id = route.params.id as string
    if (!id || id === 'undefined' || isNaN(Number(id))) {
        router.replace('/forums')
        return
    }
    formId.value = id
    fetchForum()
    fetchReplies()
})
</script>
