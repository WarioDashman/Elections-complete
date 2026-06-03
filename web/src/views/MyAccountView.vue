<template>
    <div class="min-h-screen bg-[var(--surface)]">
        <AccountHeaderComponent
            v-if="authStore.account"
            :account="authStore.account"
            :followers-count="followersCount"
            :following-count="followingCount"
        />

        <div class="max-w-3xl mx-auto px-6 py-12 flex flex-col gap-8">

            <AccountStatsComponent
                :forums-count="myForums.length"
                :replies-count="myReplies.length"
                :likes-count="likedForums.length"
            />

            <AccountFollowersComponent />

            <AccountAvatarUrlComponent v-if="authStore.account" />

            <AccountAvatarComponent
                v-if="authStore.account"
                :initial="authStore.account.name?.charAt(0).toUpperCase() ?? '?'"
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

            <AccountNotificationsComponent />

            <AccountMyForumsComponent :forums="myForums" />

            <AccountMyRepliesComponent :replies="myReplies" :loading="repliesLoading" />

            <AccountLikedForumsComponent :forums="likedForums" />

            <AccountBookmarksComponent />

            <AccountFollowedPartiesComponent />

            <AccountAdminSyncComponent v-if="authStore.isAdmin" />

            <AccountDangerZoneComponent
                :error-message="deleteError"
                @delete="handleDeleteAccount"
            />

        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { updateMe, changePassword, deleteMe, getMyReplies } from '@/services/myAccountService'
import { getAllForums } from '@/services/forumService'
import { logout } from '@/services/accountService'
import { getMyFollowers, getMyFollowing } from '@/services/userProfileService'
import type { Forum, Reply } from '@/types'

import AccountHeaderComponent from '@/components/account/AccountHeaderComponent.vue'
import AccountStatsComponent from '@/components/account/AccountStatsComponent.vue'
import AccountAvatarComponent from '@/components/account/AccountAvatarComponent.vue'
import AccountAvatarUrlComponent from '@/components/account/AccountAvatarUrlComponent.vue'
import AccountFollowersComponent from '@/components/account/AccountFollowersComponent.vue'
import AccountProfileFormComponent from '@/components/account/AccountProfileFormComponent.vue'
import AccountPasswordFormComponent from '@/components/account/AccountPasswordFormComponent.vue'
import AccountNotificationsComponent from '@/components/account/AccountNotificationsComponent.vue'
import AccountMyForumsComponent from '@/components/account/AccountMyForumsComponent.vue'
import AccountMyRepliesComponent from '@/components/account/AccountMyRepliesComponent.vue'
import AccountLikedForumsComponent from '@/components/account/AccountLikedForumsComponent.vue'
import AccountBookmarksComponent from '@/components/account/AccountBookmarksComponent.vue'
import AccountFollowedPartiesComponent from '@/components/account/AccountFollowedPartiesComponent.vue'
import AccountDangerZoneComponent from '@/components/account/AccountDangerZoneComponent.vue'
import AccountAdminSyncComponent from '@/components/account/AccountAdminSyncComponent.vue'

const authStore = useAuthStore()
const router = useRouter()

const profileSubmitting = ref(false)
const profileError = ref<string | null>(null)
const passwordSubmitting = ref(false)
const passwordError = ref<string | null>(null)
const deleteError = ref<string | null>(null)

const allForums = ref<Forum[]>([])
const myReplies = ref<Reply[]>([])
const repliesLoading = ref(false)
const followersCount = ref(0)
const followingCount = ref(0)

const myForums = computed(() =>
    allForums.value.filter((f) => f.author?.id === authStore.account?.id)
)
const likedForums = computed(() =>
    allForums.value.filter((f) => f.likedByMe)
)

onMounted(async () => {
    const [forums] = await Promise.allSettled([getAllForums()])
    if (forums.status === 'fulfilled') allForums.value = forums.value

    repliesLoading.value = true
    try { myReplies.value = await getMyReplies() } catch { /* non-critical */ }
    finally { repliesLoading.value = false }

    try {
        const [f1, f2] = await Promise.all([getMyFollowers(), getMyFollowing()])
        followersCount.value = f1.length
        followingCount.value = f2.length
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

async function handleDeleteAccount() {
    deleteError.value = null
    try {
        await deleteMe()
        await logout()
        authStore.clearAccount()
        router.push('/')
    } catch (e: any) {
        deleteError.value = e?.response?.data?.message ?? 'Verwijderen mislukt. Probeer opnieuw.'
    }
}
</script>
