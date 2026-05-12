<script lang="ts" setup>
defineOptions({ inheritAttrs: false })
import { computed, ref } from 'vue'
import type { Forum } from '@/types'
import { useAuthStore } from '@/stores/authStore'
import { toggleForumBookmark } from '@/services/bookmarkService'
import { useRouter } from 'vue-router'
import CardComponent from '@/components/CardComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'
import { formatDate } from '@/utils/formatters'

const props = defineProps<{ forum: Forum; bookmarked?: boolean }>()
const authStore = useAuthStore()
const router = useRouter()

const isBookmarked = ref(props.bookmarked ?? false)
const bookmarkLoading = ref(false)
const showLoginModal = ref(false)

const formattedDate = computed(() => formatDate(props.forum.dateCreated))

async function handleBookmark() {
    if (!authStore.isLoggedIn) {
        showLoginModal.value = true
        return
    }
    if (bookmarkLoading.value) return
    bookmarkLoading.value = true
    try {
        const result = await toggleForumBookmark(props.forum.id)
        isBookmarked.value = result.bookmarked
    } finally {
        bookmarkLoading.value = false
    }
}
</script>

<template>
    <CardComponent
        v-bind="$attrs"
        variant="grid"
        badge-color="blue"
        :badge="forum.type"
        :title="forum.title"
        :description="forum.description"
        :date="formattedDate"
        :author="forum.author?.name ?? 'Anoniem'"
        :reply-count="forum.replyCount"
        :bookmarked="isBookmarked"
        :show-bookmark="true"
        :to="{ name: 'ForumDetailPage', params: { id: forum.id } }"
        @bookmark="handleBookmark"
    />

    <ModalComponent
        v-if="showLoginModal"
        variant="info"
        title="Inloggen vereist"
        description="Je moet ingelogd zijn om forums op te slaan."
        confirm-text="Inloggen"
        cancel-text="Sluiten"
        @confirm="router.push('/login')"
        @cancel="showLoginModal = false"
    />
</template>
