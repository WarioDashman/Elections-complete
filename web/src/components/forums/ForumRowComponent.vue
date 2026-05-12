<script setup lang="ts">
import { computed, ref } from 'vue'
// ref still needed for showLoginModal
import type { Forum } from '@/types'
import { useAuthStore } from '@/stores/authStore'
import { useForumStore } from '@/stores/forumStore'
import { useRouter } from 'vue-router'
import CardComponent from '@/components/CardComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'
import { formatDate } from '@/utils/formatters'

const props = defineProps<{ forum: Forum; bookmarked?: boolean }>()
const authStore = useAuthStore()
const forumStore = useForumStore()
const router = useRouter()

const showLoginModal = ref(false)

const formattedDate = computed(() => formatDate(props.forum.dateCreated))

// Derive bookmarked state from the store so it stays in sync everywhere
const isBookmarked = computed(() => forumStore.isBookmarked(props.forum.id))

async function handleBookmark() {
    if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
    await forumStore.toggleBookmark(props.forum.id)
}
</script>

<template>
    <CardComponent
        variant="row"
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
