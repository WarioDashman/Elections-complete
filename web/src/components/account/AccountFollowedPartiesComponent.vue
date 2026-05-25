<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFollowedPartyIds, unfollowParty } from '@/services/followService'
import { getAllParties } from '@/services/partyService'
import type { Party } from '@/types'
import { imageProxyUrl } from '@/utils/formatters'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'

const router = useRouter()
const loading = ref(true)
const parties = ref<Party[]>([])
const ELECTION_ID = 'TK2023'

async function load() {
    loading.value = true
    try {
        const ids = await getFollowedPartyIds()
        if (ids.length === 0) return
        const allParties = await getAllParties(ELECTION_ID)
        parties.value = allParties.filter((p) => ids.includes(p.id))
    } catch {
        parties.value = []
    } finally {
        loading.value = false
    }
}

async function unfollow(party: Party) {
    await unfollowParty(ELECTION_ID, party.id)
    parties.value = parties.value.filter((p) => p.id !== party.id)
}

onMounted(load)
</script>

<template>
    <SectionPanelComponent icon="fas fa-bell" title="Gevolgde partijen">
        <LoadingComponent v-if="loading" size="sm" />

        <div v-else-if="parties.length === 0" class="text-sm text-[var(--color-text-muted)] text-center py-6">
            Je volgt nog geen partijen.
            <RouterLink to="/partylist" class="block mt-2 text-[var(--primary-text)] font-medium hover:underline text-xs no-underline">
                Bekijk alle partijen
            </RouterLink>
        </div>

        <div v-else class="flex flex-col divide-y divide-[var(--color-border)] rounded-xl border border-[var(--color-border)] overflow-hidden">
            <div
                v-for="party in parties"
                :key="party.id"
                class="flex items-center gap-3 px-4 py-3 hover:bg-[var(--primary-tint)] transition-colors cursor-pointer group"
                @click="router.push(`/parties/${party.id}`)"
            >
                <div class="shrink-0 w-9 h-9 rounded-lg bg-[var(--surface-card)] border border-[var(--color-border)] flex items-center justify-center p-1">
                    <img
                        v-if="party.logoUrl"
                        :src="imageProxyUrl(party.logoUrl)!"
                        :alt="party.name"
                        class="max-w-full max-h-full object-contain"
                        @error="(e) => ((e.target as HTMLImageElement).style.display = 'none')"
                    />
                    <span v-else class="text-xs font-bold text-[var(--primary-text)]">{{ party.name.charAt(0) }}</span>
                </div>
                <span class="flex-1 text-sm font-medium text-[var(--color-heading)] group-hover:text-[var(--primary-text)] transition-colors truncate">
                    {{ party.name }}
                </span>
                <button
                    @click.stop="unfollow(party)"
                    title="Ontvolgen"
                    class="shrink-0 text-[var(--color-text-muted)] hover:text-red-400 transition-colors"
                >
                    <i class="fas fa-bell-slash text-xs" />
                </button>
            </div>
        </div>
    </SectionPanelComponent>
</template>
