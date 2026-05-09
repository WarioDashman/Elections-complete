<template>
    <div class="min-h-screen bg-gray-50">
        <ForumDetailHeaderComponent
            :forum="forum"
            :is-loading="isLoading"
            :formatted-date="formattedDate"
        />

        <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-8">

            <!-- Loading skeleton -->
            <div v-if="isLoading" class="flex flex-col gap-6 animate-pulse">
                <div class="bg-white border border-gray-100 rounded-2xl p-5 flex gap-8">
                    <div v-for="i in 3" :key="i" class="flex flex-col gap-2">
                        <div class="h-3 w-16 bg-gray-100 rounded"></div>
                        <div class="h-4 w-24 bg-gray-200 rounded"></div>
                    </div>
                </div>
                <div class="bg-white border border-gray-100 rounded-2xl p-6 flex flex-col gap-3">
                    <div class="h-3 w-full bg-gray-100 rounded"></div>
                    <div class="h-3 w-3/4 bg-gray-100 rounded"></div>
                </div>
            </div>

            <!-- Error state -->
            <div v-else-if="error" class="bg-white border border-red-100 rounded-2xl p-10 text-center shadow-sm">
                <p class="text-red-500 text-sm mb-4">{{ error }}</p>
                <button @click="router.push('/forums')" class="text-sm text-[#15365f] font-medium hover:underline">
                    Terug naar forums
                </button>
            </div>

            <!-- Not found -->
            <div v-else-if="!forum" class="bg-white border border-gray-100 rounded-2xl p-10 text-center shadow-sm">
                <p class="text-gray-400 text-sm">Dit onderwerp kon niet worden gevonden.</p>
                <button @click="router.push('/forums')" class="mt-4 text-sm text-[#15365f] font-medium hover:underline">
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
                />

                <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col gap-6">
                    <h2 class="text-sm font-bold text-gray-500 uppercase tracking-wider">
                        Reacties <span class="text-gray-400 font-normal normal-case">({{ replies.length }})</span>
                    </h2>

                    <ForumReplyListComponent
                        :replies="replies"
                        :current-account-id="authStore.account?.id ?? null"
                        :is-logged-in="authStore.isLoggedIn"
                        @toggle-like="handleReplyLike"
                        @report="(replyId) => openReportModal('reply', replyId)"
                    />

                    <hr class="border-gray-100" />

                    <ForumReplyFormComponent
                        v-if="authStore.isLoggedIn"
                        :is-submitting="isSubmitting"
                        :submit-error="submitError"
                        @submit="handleReplySubmit"
                    />
                    <p v-else class="text-sm text-gray-400">
                        <RouterLink to="/login" class="text-[#15365f] font-medium hover:underline">Log in</RouterLink>
                        om een reactie te plaatsen.
                    </p>
                </div>
            </template>
        </div>

        <!-- Delete confirmation modal -->
        <div
            v-if="showDeleteModal"
            class="fixed inset-0 bg-black/40 flex items-center justify-center z-50 px-4"
            @click.self="showDeleteModal = false"
        >
            <div class="bg-white rounded-2xl shadow-xl p-6 max-w-sm w-full flex flex-col gap-5">
                <div>
                    <h3 class="text-base font-bold text-gray-900 mb-1">Onderwerp verwijderen?</h3>
                    <p class="text-sm text-gray-500">Dit kan niet ongedaan worden gemaakt.</p>
                </div>
                <div class="flex gap-3">
                    <button
                        @click="showDeleteModal = false"
                        class="flex-1 px-4 py-2.5 rounded-xl border border-gray-200 text-sm text-gray-600 hover:bg-gray-50 transition-colors"
                    >
                        Annuleren
                    </button>
                    <button
                        @click="confirmDelete"
                        :disabled="isDeleting"
                        class="flex-1 px-4 py-2.5 rounded-xl bg-red-500 text-white text-sm font-medium hover:bg-red-600 transition-colors disabled:opacity-50"
                    >
                        {{ isDeleting ? 'Verwijderen...' : 'Verwijderen' }}
                    </button>
                </div>
            </div>
        </div>

        <!-- Report modal -->
        <div
            v-if="showReportModal"
            class="fixed inset-0 bg-black/40 flex items-center justify-center z-50 px-4"
            @click.self="closeReportModal"
        >
            <div class="bg-white rounded-2xl shadow-xl p-6 max-w-sm w-full flex flex-col gap-5">
                <div>
                    <h3 class="text-base font-bold text-gray-900 mb-1">
                        {{ reportTarget.type === 'forum' ? 'Onderwerp melden' : 'Reactie melden' }}
                    </h3>
                    <p class="text-sm text-gray-500">Selecteer een reden voor je melding.</p>
                </div>

                <!-- Reason options -->
                <div class="flex flex-col gap-2">
                    <label
                        v-for="option in reportReasons"
                        :key="option"
                        class="flex items-center gap-3 p-3 rounded-xl border cursor-pointer transition-colors"
                        :class="reportReason === option ? 'border-[#15365f] bg-[#15365f]/5' : 'border-gray-100 hover:border-gray-200'"
                    >
                        <input type="radio" :value="option" v-model="reportReason" class="accent-[#15365f]" />
                        <span class="text-sm text-gray-700">{{ option }}</span>
                    </label>
                </div>

                <!-- Anonymous toggle -->
                <label class="flex items-center gap-3 cursor-pointer select-none">
                    <div
                        @click="reportAnonymous = !reportAnonymous"
                        :class="[
                            'w-10 h-5 rounded-full transition-colors duration-200 relative shrink-0',
                            reportAnonymous ? 'bg-[#15365f]' : 'bg-gray-200'
                        ]"
                    >
                        <span
                            :class="[
                                'absolute top-0.5 w-4 h-4 rounded-full bg-white shadow transition-transform duration-200',
                                reportAnonymous ? 'translate-x-5' : 'translate-x-0.5'
                            ]"
                        ></span>
                    </div>
                    <span class="text-sm text-gray-600">Anoniem melden</span>
                </label>

                <p v-if="reportError" class="text-xs text-red-500">{{ reportError }}</p>
                <p v-if="reportSuccess" class="text-xs text-green-600">Melding ingediend. Bedankt!</p>

                <div class="flex gap-3">
                    <button
                        @click="closeReportModal"
                        class="flex-1 px-4 py-2.5 rounded-xl border border-gray-200 text-sm text-gray-600 hover:bg-gray-50 transition-colors"
                    >
                        Annuleren
                    </button>
                    <button
                        @click="submitReport"
                        :disabled="!reportReason || isReporting"
                        class="flex-1 px-4 py-2.5 rounded-xl bg-red-500 text-white text-sm font-medium hover:bg-red-600 transition-colors disabled:opacity-50"
                    >
                        {{ isReporting ? 'Verzenden...' : 'Melden' }}
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { RouterLink } from 'vue-router'
import type { Reply, Forum } from '@/types'
import { getForumById, deleteForum, toggleForumLike } from '@/services/forumService'
import { getAllRepliesByForumId, createReply, toggleReplyLike } from '@/services/replyService'
import { reportForum, reportReply } from '@/services/reportService'
import { useAuthStore } from '@/stores/authStore'
import ForumDetailHeaderComponent from '@/components/forums/ForumDetailHeaderComponent.vue'
import ForumMetaCardComponent from '@/components/forums/ForumMetaCardComponent.vue'
import ForumBodyComponent from '@/components/forums/ForumBodyComponent.vue'
import ForumReplyListComponent from '@/components/forums/ForumReplyListComponent.vue'
import ForumReplyFormComponent from '@/components/forums/ForumReplyFormComponent.vue'
import ForumOwnerMenuComponent from '@/components/forums/ForumOwnerMenuComponent.vue'

const forum = ref<Forum | null>(null)
const replies = ref<Reply[]>([])
const formId = ref<string | null>(null)
const error = ref<string | null>(null)
const isLoading = ref(true)
const isSubmitting = ref(false)
const submitError = ref<string | null>(null)
const showDeleteModal = ref(false)
const isDeleting = ref(false)
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// Report modal state
const showReportModal = ref(false)
const reportTarget = ref<{ type: 'forum' | 'reply'; id: number }>({ type: 'forum', id: 0 })
const reportReason = ref('')
const reportAnonymous = ref(false)
const reportError = ref<string | null>(null)
const reportSuccess = ref(false)
const isReporting = ref(false)

const reportReasons = ['Beledigend', 'Spam', 'Misinformatie', 'Haatzaaiend', 'Anders']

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
}

async function fetchReplies() {
    if (!formId.value) return
    try {
        replies.value = await getAllRepliesByForumId(formId.value)
    } catch {
        // non-blocking: replies section will just be empty
    }
}

async function handleReplySubmit(payload: { content: string }) {
    if (!formId.value) return
    isSubmitting.value = true
    submitError.value = null
    try {
        const created = await createReply({
            forumId: formId.value,
            content: payload.content.trim(),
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
    try {
        const result = await toggleForumLike(formId.value)
        forum.value = { ...forum.value, likeCount: result.likeCount, likedByMe: result.liked }
    } catch { /* silent */ }
}

async function handleReplyLike(replyId: number) {
    try {
        const result = await toggleReplyLike(String(replyId))
        const idx = replies.value.findIndex(r => r.id === replyId)
        if (idx !== -1) {
            replies.value[idx] = { ...replies.value[idx], likeCount: result.likeCount, likedByMe: result.liked }
        }
    } catch { /* silent */ }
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

const formattedDate = computed(() => {
    if (!forum.value?.dateCreated) return '—'
    return new Date(forum.value.dateCreated).toLocaleDateString('nl-NL', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
    })
})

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
