<template>
    <SectionPanelComponent icon="fas fa-users" title="Volgers & volgend">

        <!-- Tab toggle -->
        <div class="flex gap-1 p-1 bg-[var(--surface)] rounded-xl mb-5 w-fit">
            <button
                v-for="tab in tabs"
                :key="tab.key"
                @click="activeTab = tab.key"
                :class="[
                    'px-4 py-1.5 rounded-lg text-sm font-medium transition-colors',
                    activeTab === tab.key
                        ? 'bg-[var(--surface-card)] text-[var(--color-heading)] shadow-sm'
                        : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'
                ]"
            >
                {{ tab.label }}
                <span class="ml-1.5 text-xs font-semibold px-1.5 py-0.5 rounded-full"
                    :class="activeTab === tab.key
                        ? 'bg-[var(--primary-tint)] text-[var(--primary-text)]'
                        : 'bg-[var(--color-background-soft)] text-[var(--color-text-muted)]'"
                >
                    {{ tab.key === 'followers' ? followers.length : following.length }}
                </span>
            </button>
        </div>

        <!-- Loading -->
        <div v-if="loading" class="flex flex-col gap-3 animate-pulse">
            <div v-for="i in 3" :key="i" class="h-12 bg-[var(--color-background-soft)] rounded-xl"></div>
        </div>

        <!-- Empty state -->
        <p v-else-if="activeList.length === 0" class="text-sm text-[var(--color-text-muted)] py-2">
            {{ activeTab === 'followers' ? 'Nog geen volgers.' : 'Je volgt nog niemand.' }}
        </p>

        <!-- User list -->
        <div v-else class="flex flex-col gap-2">
            <div
                v-for="user in activeList"
                :key="user.id"
                class="flex items-center gap-3 p-3 rounded-xl hover:bg-[var(--primary-tint)] transition-colors cursor-pointer group"
                @click="router.push({ name: 'UserProfile', params: { id: user.id } })"
            >
                <UserAvatarComponent
                    :name="user.name"
                    :avatar-url="user.avatarUrl"
                    :profile-color="user.profileColor"
                    size="md"
                />
                <div class="flex-1 min-w-0">
                    <p class="text-sm font-semibold text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors truncate">
                        {{ user.name }}
                    </p>
                    <p class="text-xs text-[var(--color-text-muted)] truncate">{{ user.email }}</p>
                </div>
                <i class="fas fa-chevron-right text-xs text-[var(--color-text-muted)] group-hover:text-[var(--primary-text)] transition-colors shrink-0"></i>
            </div>
        </div>

    </SectionPanelComponent>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { Account } from '@/types'
import { getMyFollowers, getMyFollowing } from '@/services/userProfileService'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

const router = useRouter()

const followers = ref<Account[]>([])
const following = ref<Account[]>([])
const loading = ref(true)
const activeTab = ref<'followers' | 'following'>('followers')

const tabs = [
    { key: 'followers' as const, label: 'Volgers' },
    { key: 'following' as const, label: 'Volgend' },
]

const activeList = computed(() =>
    activeTab.value === 'followers' ? followers.value : following.value
)

onMounted(async () => {
    try {
        const [f1, f2] = await Promise.all([getMyFollowers(), getMyFollowing()])
        followers.value = f1
        following.value = f2
    } catch { /* non-critical */ }
    finally { loading.value = false }
})
</script>
