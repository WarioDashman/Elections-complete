<template>
    <div class="min-h-screen bg-gray-50">
        <ForumDetailHeaderComponent
            :forum="forum"
            :is-loading="isLoading"
            :formatted-date="formattedDate"
        />

        <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-8">

            <!-- Loading skeleton -->
            <div v-if="isLoading" class="flex flex-col gap-8 animate-pulse">
                <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 grid grid-cols-3 gap-6">
                    <div v-for="i in 3" :key="i" class="flex flex-col gap-2">
                        <div class="h-3 w-16 bg-gray-100 rounded"></div>
                        <div class="h-4 w-24 bg-gray-200 rounded"></div>
                    </div>
                </div>
                <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col gap-3">
                    <div class="h-4 w-20 bg-gray-200 rounded"></div>
                    <div class="h-3 w-full bg-gray-100 rounded"></div>
                    <div class="h-3 w-3/4 bg-gray-100 rounded"></div>
                </div>
            </div>

            <!-- Error state -->
            <div v-else-if="error" class="bg-white rounded-2xl border border-red-100 shadow-sm p-10 text-center">
                <p class="text-red-500 text-sm mb-4">{{ error }}</p>
                <button
                    @click="router.push('/forums')"
                    class="text-sm text-[#15365f] font-medium hover:underline"
                >
                    Terug naar forums
                </button>
            </div>

            <!-- Not found -->
            <div v-else-if="!forum" class="bg-white rounded-2xl border border-gray-100 shadow-sm p-10 text-center">
                <p class="text-gray-400 text-sm">Dit onderwerp kon niet worden gevonden.</p>
                <button
                    @click="router.push('/forums')"
                    class="mt-4 text-sm text-[#15365f] font-medium hover:underline"
                >
                    Terug naar forums
                </button>
            </div>

            <!-- Content -->
            <template v-else>
                <ForumMetaCardComponent :forum="forum" :formatted-date="formattedDate" />

                <ForumBodyComponent :description="forum.description" />

                <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col gap-6">
                    <h2 class="text-base font-bold text-gray-800">
                        Reacties <span class="text-gray-400 font-normal">({{ replies.length }})</span>
                    </h2>

                    <ForumReplyListComponent :replies="replies" />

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
    </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { RouterLink } from 'vue-router'
import type { Reply, Forum } from '@/types'
import { getForumById } from '@/services/forumService'
import { getAllRepliesByForumId, createReply } from '@/services/replyService'
import { useAuthStore } from '@/stores/authStore'
import ForumDetailHeaderComponent from '@/components/forums/ForumDetailHeaderComponent.vue'
import ForumMetaCardComponent from '@/components/forums/ForumMetaCardComponent.vue'
import ForumBodyComponent from '@/components/forums/ForumBodyComponent.vue'
import ForumReplyListComponent from '@/components/forums/ForumReplyListComponent.vue'
import ForumReplyFormComponent from '@/components/forums/ForumReplyFormComponent.vue'

const forum = ref<Forum | null>(null)
const replies = ref<Reply[]>([])
const formId = ref<string | null>(null)
const error = ref<string | null>(null)
const isLoading = ref(true)
const isSubmitting = ref(false)
const submitError = ref<string | null>(null)
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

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

const formattedDate = computed(() => {
    if (!forum.value?.dateCreated) return '—'
    return new Date(forum.value.dateCreated).toLocaleDateString('nl-NL', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
    })
})

onMounted(() => {
    formId.value = route.params.id as string
    fetchForum()
    fetchReplies()
})
</script>
