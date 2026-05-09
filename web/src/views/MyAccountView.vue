<template>
    <div class="min-h-screen bg-gray-50">
        <AccountHeaderComponent v-if="authStore.account" :account="authStore.account" />

        <div class="max-w-3xl mx-auto px-6 py-12 flex flex-col gap-8">

            <AccountStatsComponent
                :forums-count="myForumsCount"
                :replies-count="myRepliesCount"
                :likes-count="myLikesCount"
            />

            <AccountProfileFormComponent
                v-if="authStore.account"
                :account="authStore.account"
                :is-submitting="profileSubmitting"
                :error-message="profileError"
                @submit="handleProfileSubmit"
            />

            <AccountPasswordFormComponent
                :is-submitting="passwordSubmitting"
                :error-message="passwordError"
                @submit="handlePasswordSubmit"
            />

            <AccountBookmarksComponent />

        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { updateMe, changePassword } from '@/services/myAccountService'
import { getAllForums } from '@/services/forumService'
import AccountHeaderComponent from '@/components/account/AccountHeaderComponent.vue'
import AccountProfileFormComponent from '@/components/account/AccountProfileFormComponent.vue'
import AccountPasswordFormComponent from '@/components/account/AccountPasswordFormComponent.vue'
import AccountStatsComponent from '@/components/account/AccountStatsComponent.vue'
import AccountBookmarksComponent from '@/components/account/AccountBookmarksComponent.vue'
import type { Forum } from '@/types'

const authStore = useAuthStore()

const profileSubmitting = ref(false)
const profileError = ref<string | null>(null)
const passwordSubmitting = ref(false)
const passwordError = ref<string | null>(null)

const allForums = ref<Forum[]>([])

const myForumsCount = computed(() =>
    allForums.value.filter((f) => f.author?.id === authStore.account?.id).length
)
const myRepliesCount = ref(0)
const myLikesCount = computed(() =>
    allForums.value.filter((f) => f.likedByMe).length
)

onMounted(async () => {
    try {
        allForums.value = await getAllForums()
    } catch { /* non-critical */ }
})

async function handleProfileSubmit(payload: { name: string; email: string }) {
    profileSubmitting.value = true
    profileError.value = null
    try {
        const updated = await updateMe(payload)
        authStore.setAccount({ ...authStore.account!, ...updated })
    } catch (e: any) {
        profileError.value = e?.response?.data?.message ?? 'Opslaan mislukt. Probeer opnieuw.'
    } finally {
        profileSubmitting.value = false
    }
}

async function handlePasswordSubmit(payload: { currentPassword: string; newPassword: string }) {
    passwordSubmitting.value = true
    passwordError.value = null
    try {
        await changePassword(payload)
    } catch (e: any) {
        passwordError.value = e?.response?.data?.message ?? 'Wachtwoord wijzigen mislukt.'
    } finally {
        passwordSubmitting.value = false
    }
}
</script>
