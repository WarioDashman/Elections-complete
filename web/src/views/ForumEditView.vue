<template>
    <div class="min-h-screen bg-[var(--surface)]">
        <ForumEditHeaderComponent />

        <div class="max-w-2xl mx-auto px-6 py-10">

            <!-- Loading skeleton -->
            <div v-if="isLoading" class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8 flex flex-col gap-6 animate-pulse">
                <div v-for="i in 3" :key="i" class="flex flex-col gap-2">
                    <div class="h-3 w-24 bg-[var(--color-background-soft)] rounded"></div>
                    <div class="h-10 w-full bg-[var(--color-background-soft)] rounded-xl"></div>
                </div>
            </div>

            <!-- Not allowed -->
            <div v-else-if="notAllowed" class="bg-[var(--surface-card)] rounded-2xl border border-red-100 shadow-sm p-10 text-center">
                <p class="text-red-400 text-sm mb-4">Je hebt geen toegang om dit onderwerp te bewerken.</p>
                <button @click="router.push('/forums')" class="text-sm text-[var(--primary-text)] font-medium hover:underline">
                    Terug naar forums
                </button>
            </div>

            <!-- Edit form -->
            <ForumEditFormComponent
                v-else
                :initial-title="initialTitle"
                :initial-description="initialDescription"
                :initial-type="initialType"
                :is-submitting="isSubmitting"
                :submit-error="submitError"
                @submit="handleSubmit"
                @cancel="router.push(`/forums/${forumId}`)"
            />
        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getForumById, updateForum } from '@/services/forumService'
import { useAuthStore } from '@/stores/authStore'
import ForumEditHeaderComponent from '@/components/forums/ForumEditHeaderComponent.vue'
import ForumEditFormComponent from '@/components/forums/ForumEditFormComponent.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const forumId = ref<string | null>(null)
const isLoading = ref(true)
const notAllowed = ref(false)
const isSubmitting = ref(false)
const submitError = ref<string | null>(null)

const initialTitle = ref('')
const initialDescription = ref('')
const initialType = ref('')
const initialElectionId = ref('')

async function handleSubmit(payload: { title: string; description: string; type: string }) {
    if (!forumId.value) return
    isSubmitting.value = true
    submitError.value = null
    try {
        await updateForum(forumId.value, { ...payload, electionId: initialElectionId.value })
        router.push(`/forums/${forumId.value}`)
    } catch {
        submitError.value = 'Het onderwerp kon niet worden opgeslagen. Probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}

onMounted(async () => {
    const id = route.params.id as string
    if (!id || id === 'undefined' || isNaN(Number(id))) {
        router.replace('/forums')
        return
    }
    forumId.value = id

    try {
        const forum = await getForumById(id)
        if (!forum) {
            router.replace('/forums')
            return
        }
        const accountId = authStore.account?.id
        if (!accountId || forum.author?.id !== accountId) {
            notAllowed.value = true
            return
        }
        initialTitle.value = forum.title
        initialDescription.value = forum.description
        initialType.value = forum.type
        initialElectionId.value = forum.electionId ?? ''
    } catch {
        router.replace('/forums')
    } finally {
        isLoading.value = false
    }
})
</script>
