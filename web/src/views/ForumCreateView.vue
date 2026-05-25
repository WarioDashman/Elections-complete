<template>
    <div class="min-h-screen bg-[var(--surface)]">
        <ForumCreateHeaderComponent />

        <div class="max-w-2xl mx-auto px-6 py-10">
            <ForumCreateFormComponent
                :is-submitting="isSubmitting"
                :submit-error="submitError"
                @submit="handleSubmit"
                @cancel="router.push('/forums')"
            />
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createForum } from '@/services/forumService'
import ForumCreateHeaderComponent from '@/components/forums/ForumCreateHeaderComponent.vue'
import ForumCreateFormComponent from '@/components/forums/ForumCreateFormComponent.vue'

const router = useRouter()
const isSubmitting = ref(false)
const submitError = ref<string | null>(null)

async function handleSubmit(payload: { title: string; description: string; type: string; electionId: string; partyId: number | null }) {
    isSubmitting.value = true
    submitError.value = null
    try {
        const forum = await createForum(payload)
        router.push(forum?.id ? `/forums/${forum.id}` : '/forums')
    } catch {
        submitError.value = 'Het onderwerp kon niet worden gepubliceerd. Probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}
</script>
