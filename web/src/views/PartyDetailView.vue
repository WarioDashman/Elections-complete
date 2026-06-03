<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import type { Candidate, Party, ChesParty, Fractie } from '@/types'
import { useCandidateStore } from '@/stores/candidateStore'
import { useAuthStore } from '@/stores/authStore'
import { getParty } from '@/services/partyService'
import { getNlChesParties, findChesByDutchName, lrgenToPercent } from '@/services/chesService'
import { getActiveFracties } from '@/services/fractieService'
import { followParty, unfollowParty, isFollowingParty } from '@/services/followService'
import { formatNumber, imageProxyUrl } from '@/utils/formatters'
import CandidatesTable from '@/components/parties/CandidatesTable.vue'
import AlertBannerComponent from '@/components/AlertBannerComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import InfoCardComponent from '@/components/InfoCardComponent.vue'
import TagListComponent from '@/components/TagListComponent.vue'
import StatusBadgeComponent from '@/components/StatusBadgeComponent.vue'
import PartyTimelineComponent from '@/components/parties/PartyTimelineComponent.vue'
import PartyActivityFeedComponent from '@/components/parties/PartyActivityFeedComponent.vue'

type CandidateWithHistory = Candidate & {
  result2023?: number
  result2021?: number
}

const props = defineProps<{ id: string }>()
const ELECTION_ID = 'TK2023'

const candidateStore = useCandidateStore()
const authStore = useAuthStore()
const router = useRouter()

const following = ref(false)
const followLoading = ref(false)

async function toggleFollow() {
  if (!party.value) return
  followLoading.value = true
  try {
    if (following.value) {
      await unfollowParty(ELECTION_ID, party.value.id)
      following.value = false
    } else {
      await followParty(ELECTION_ID, party.value.id)
      following.value = true
    }
  } finally {
    followLoading.value = false
  }
}

const party = ref<Party | null>(null)
const candidates = ref<CandidateWithHistory[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const ches = ref<ChesParty | null>(null)
const fractie   = ref<Fractie | null>(null)

// Filter & Sort state
const filterElected = ref<'all' | 'elected' | 'not-elected'>('all')
const sortBy = ref<'listPosition' | 'firstName' | 'nationalVotes' | 'ranking'>('listPosition')
const sortOrder = ref<'asc' | 'desc'>('asc')

const onLogoError = (event: Event) => {
  ;(event.target as HTMLImageElement).src = '/favicon.ico'
}

const visibleCandidates = computed(() => {
  let filtered = candidates.value

  // Filter op search query
  if (candidateStore.searchQuery) {
    const query = candidateStore.searchQuery
    filtered = filtered.filter(c => {
      const fullName = `${c.firstName ?? ''} ${c.lastName ?? ''}`.toLowerCase()
      const initials = (c.initials ?? '').toLowerCase()
      const city = (c.locality ?? '').toLowerCase()
      return fullName.includes(query) || initials.includes(query) || city.includes(query)
    })
  }

  // Filter op elected status
  if (filterElected.value === 'elected') {
    filtered = filtered.filter(c => c.elected === true)
  } else if (filterElected.value === 'not-elected') {
    filtered = filtered.filter(c => c.elected === false)
  }

  // Sort
  const sorted = [...filtered].sort((a, b) => {
    let compareValue = 0

    switch (sortBy.value) {
      case 'listPosition':
        compareValue = (a.listPosition ?? 0) - (b.listPosition ?? 0)
        break
      case 'firstName':
        compareValue = (a.firstName ?? '').localeCompare(b.firstName ?? '', 'nl')
        break
      case 'nationalVotes':
        compareValue = (b.nationalVotes ?? 0) - (a.nationalVotes ?? 0)
        break
      case 'ranking':
        compareValue = (a.ranking ?? Number.MAX_SAFE_INTEGER) - (b.ranking ?? Number.MAX_SAFE_INTEGER)
        break
    }

    return sortOrder.value === 'asc' ? compareValue : -compareValue
  })

  return sorted
})

const factsItems = computed(() => [
  { label: 'Verkiezing',    value: party.value?.electionId },
  { label: 'Kandidaten',   value: visibleCandidates.value.length },
  { label: 'Status',       value: party.value?.elected ? 'Gekozen' : 'Niet gekozen',
    valueClass: party.value?.elected ? 'text-[var(--color-success-text)]' : '' },
  { label: 'Opgericht',    value: party.value?.foundingYear,  hidden: !party.value?.foundingYear },
  { label: 'Leider',       value: party.value?.leader,        hidden: !party.value?.leader },
  { label: 'Hoofdkantoor', value: party.value?.headquarters,  hidden: !party.value?.headquarters },
])

async function loadParty() {
  loading.value = true
  error.value = null
  try {
    const [partyResponse, , allChes, allFracties] = await Promise.all([
      getParty(ELECTION_ID, props.id),
      Promise.all([
        candidateStore.fetchCandidatesByParty(ELECTION_ID, props.id),
        candidateStore.fetchCandidatesByParty('TK2021', props.id),
      ]),
      getNlChesParties().catch(() => [] as ChesParty[]),
      getActiveFracties().catch(() => []),
    ])
    party.value = partyResponse

    if (authStore.isLoggedIn) {
      following.value = await isFollowingParty(ELECTION_ID, partyResponse.id).catch(() => false)
    }

    const nameLower = partyResponse.name?.toLowerCase() ?? ''
    ches.value = findChesByDutchName(nameLower, allChes)

    fractie.value = allFracties.find(
      (f) => (f.naamNL ?? '').toLowerCase().includes(nameLower) ||
              nameLower.includes((f.afkorting ?? '').toLowerCase()),
    ) ?? null

    const candidateResponse = candidateStore.getPartyCandidates(ELECTION_ID, props.id)
    const candidates2021    = candidateStore.getPartyCandidates('TK2021', props.id)

    candidates.value = candidateResponse.map((cand2023) => {
      const match2021 = candidates2021.find(
        (c) => (c.firstName === cand2023.firstName && c.lastName === cand2023.lastName) ||
                c.listPosition === cand2023.listPosition,
      )
      return { ...cand2023, result2023: cand2023.nationalVotes, result2021: match2021?.nationalVotes }
    })
  } catch {
    error.value = 'Kon partijdetails niet laden. Probeer het later opnieuw.'
    party.value = null
    candidates.value = []
  } finally {
    loading.value = false
  }
}

watch(() => props.id, () => {
  candidateStore.setSearchQuery('')
  filterElected.value = 'all'
  sortBy.value = 'listPosition'
  sortOrder.value = 'asc'
  loadParty()
}, { immediate: true })
</script>

<template>
  <!-- Hero banner -->
  <div class="bg-[var(--primary)] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto flex items-center gap-8 max-md:flex-col max-md:text-center">

      <!-- Logo -->
      <div class="shrink-0 w-32 h-32 bg-[var(--surface-card)] rounded-2xl flex items-center justify-center shadow-lg p-3 max-md:w-24 max-md:h-24">
        <img v-if="party?.logoUrl" class="max-w-full max-h-full object-contain"
             :src="imageProxyUrl(party.logoUrl)!" :alt="party.name" @error="onLogoError" />
        <div v-else class="text-4xl text-[var(--primary-text)] font-bold select-none max-md:text-3xl">
          {{ (party?.name ?? props.id).charAt(0) }}
        </div>
      </div>

      <!-- Title + meta -->
      <div class="flex flex-col gap-2">
        <div v-if="loading" class="h-10 w-48 bg-white/20 rounded animate-pulse" />
        <h1 v-else class="text-4xl font-bold leading-tight m-0 max-md:text-3xl">
          {{ party?.name ?? props.id }}
        </h1>
        <div class="flex items-center gap-3 flex-wrap max-md:justify-center">
          <StatusBadgeComponent v-if="party" :elected="party.elected ?? false" variant="dark" />
          <span v-if="party?.electionId" class="text-white/50 text-sm">{{ party.electionId }}</span>
          <a v-if="party?.websiteUrl" :href="party.websiteUrl" target="_blank" rel="noopener noreferrer"
             class="text-sm text-[var(--accent)] hover:text-[#d4b96a] transition-colors no-underline">
            Website →
          </a>
        </div>
        <button
          v-if="authStore.isLoggedIn && party"
          @click="toggleFollow"
          :disabled="followLoading"
          class="mt-3 flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold transition-colors disabled:opacity-60 w-fit"
          :class="following
            ? 'bg-white/20 text-white hover:bg-white/30'
            : 'bg-[var(--accent)] text-[var(--primary)] hover:bg-[#d4b96a]'"
        >
          <i :class="following ? 'fas fa-bell-slash' : 'fas fa-bell'" />
          {{ following ? 'Ontvolgen' : 'Volgen' }}
        </button>
      </div>

      <button @click="router.back()"
          class="ml-auto shrink-0 px-4 py-2 border border-white/30 text-white/70 text-sm rounded-lg hover:bg-white/10 transition-colors max-md:ml-0">
          ← Terug
      </button>
    </div>
  </div>

  <div v-if="loading" class="max-w-6xl mx-auto px-6">
    <LoadingComponent size="lg" message="Partij laden…" />
  </div>
  <div v-else-if="error" class="max-w-6xl mx-auto px-6">
    <AlertBannerComponent variant="error" :message="error" />
  </div>

  <template v-else-if="party">
    <div class="max-w-6xl mx-auto px-6 py-8">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">

        <!-- Description -->
        <InfoCardComponent v-if="party.description" title="Over deze partij" class="md:col-span-2">
          <p class="text-[var(--color-heading)] leading-relaxed m-0">{{ party.description }}</p>
        </InfoCardComponent>

        <!-- Facts — spans full width when there's no ideology/position data to show alongside -->
        <InfoCardComponent
          title="Feiten"
          :items="factsItems"
          :class="!(party.politicalPosition || party.ideologies?.length || party.websiteUrl) ? 'md:col-span-2' : ''"
        />

        <!-- Ideology + position + website (only when there's something to show) -->
        <InfoCardComponent
          v-if="party.politicalPosition || party.ideologies?.length || party.websiteUrl"
          title="" class="flex flex-col gap-4"
        >
          <div v-if="party.politicalPosition">
            <h2 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-2">Politieke positie</h2>
            <TagListComponent :tags="[party.politicalPosition]" color="blue" />
          </div>
          <div v-if="party.ideologies?.length">
            <h2 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-2">Ideologie</h2>
            <TagListComponent :tags="party.ideologies" color="gold" />
          </div>
          <div v-if="party.websiteUrl" class="mt-auto pt-2">
            <a :href="party.websiteUrl" target="_blank" rel="noopener noreferrer"
               class="inline-flex items-center gap-1.5 px-4 py-2 bg-[var(--primary)] text-white text-sm font-medium rounded-lg no-underline hover:bg-[#1d4a80] transition-colors">
              Bezoek website →
            </a>
          </div>
        </InfoCardComponent>


        <!-- CHES 2024 political position -->
        <InfoCardComponent v-if="ches" title="Politieke positie (CHES 2024)" class="md:col-span-2">
          <div class="flex flex-col gap-4">
            <!-- Links-rechts bar -->
            <div class="flex items-center gap-4 flex-wrap">
              <div class="flex flex-col gap-0.5">
                <span class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">Links-rechts</span>
                <span class="text-2xl font-bold text-[var(--primary-text)]">{{ ches.lrgen?.toFixed(1) ?? '—' }}</span>
                <span class="text-xs text-[var(--color-text-muted)]">/ 10 · CHES 2024</span>
              </div>
              <div class="flex-1 min-w-[200px]">
                <div class="flex justify-between text-xs text-[var(--color-text-muted)] mb-1">
                  <span>← Links</span><span>Rechts →</span>
                </div>
                <div class="h-3 rounded-full bg-gradient-to-r from-red-200 via-gray-100 to-indigo-200 relative">
                  <div
                    class="absolute top-1/2 -translate-y-1/2 w-4 h-4 rounded-full border-2 border-white shadow-md bg-[var(--primary)]"
                    :style="{ left: `calc(${lrgenToPercent(ches.lrgen ?? 5)}% - 8px)` }"
                  />
                </div>
                <p class="text-xs text-[var(--color-text-muted)] mt-1 text-center">
                  Positie: <strong class="text-[var(--color-text)]">{{ ches.position }}</strong>
                </p>
              </div>
            </div>
            <!-- Key CHES scores grid -->
            <div class="grid grid-cols-2 sm:grid-cols-4 gap-3 text-center">
              <div class="bg-[var(--surface)] rounded-xl p-3">
                <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">Economisch L/R</p>
                <p class="text-lg font-bold text-[var(--primary-text)]">{{ ches.lrecon?.toFixed(1) ?? '—' }}</p>
              </div>
              <div class="bg-[var(--surface)] rounded-xl p-3">
                <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">GAL-TAN</p>
                <p class="text-lg font-bold text-[var(--primary-text)]">{{ ches.galtan?.toFixed(1) ?? '—' }}</p>
              </div>
              <div class="bg-[var(--surface)] rounded-xl p-3">
                <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">EU-positie</p>
                <p class="text-lg font-bold text-[var(--primary-text)]">{{ ches.euPosition?.toFixed(1) ?? '—' }} <span class="text-xs font-normal">/7</span></p>
              </div>
              <div class="bg-[var(--surface)] rounded-xl p-3">
                <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">Populisme</p>
                <p class="text-lg font-bold text-[var(--primary-text)]">{{ ches.antieliteSalience?.toFixed(1) ?? '—' }}</p>
              </div>
            </div>
            <p class="text-xs text-[var(--color-text-muted)]">
              Scores zijn gemiddelde expertschattingen (Chapel Hill Expert Survey 2024, enquête okt–dec 2024).
              Links-rechts: 0 = uiterst links, 10 = uiterst rechts. GAL-TAN: 0 = progressief, 10 = traditioneel.
              Bron: <a href="https://www.chesdata.eu" target="_blank" class="text-[var(--primary-text)] hover:underline">chesdata.eu</a>
            </p>
          </div>
        </InfoCardComponent>

        <!-- Live seat count from Fractie API -->
        <InfoCardComponent v-if="fractie" title="Huidige zetels (live)" class="md:col-span-2">
          <div class="flex items-center gap-6">
            <div class="text-center">
              <p class="text-4xl font-bold text-[var(--primary-text)]">{{ fractie.aantalZetels }}</p>
              <p class="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">zetels</p>
            </div>
            <div class="flex-1 h-2 rounded-full bg-[var(--color-background-soft)] overflow-hidden">
              <div
                class="h-full rounded-full bg-[var(--primary)]"
                :style="{ width: `${(fractie.aantalZetels / 150) * 100}%` }"
              />
            </div>
            <div class="text-center">
              <p class="text-sm font-semibold text-[var(--color-text-muted)]">van 150</p>
              <p class="text-xs text-[var(--color-text-muted)]">{{ ((fractie.aantalZetels / 150) * 100).toFixed(1) }}%</p>
            </div>
          </div>
          <p v-if="fractie.aantalStemmen" class="text-xs text-[var(--color-text-muted)] mt-3">
            {{ formatNumber(fractie.aantalStemmen) }} stemmen ontvangen bij de verkiezing.
            Bron: Tweede Kamer OData API.
          </p>
        </InfoCardComponent>

      </div>
    </div>

    <!-- Filter & Sort Panel -->
    <div class="max-w-6xl mx-auto px-6 py-6">
      <div class="bg-white border border-gray-200 rounded-xl p-4 shadow-sm">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <!-- Filter by elected status -->
          <div class="flex flex-col gap-2">
            <label class="text-xs font-semibold uppercase tracking-widest text-gray-500">Status</label>
            <div class="flex gap-2">
              <button
                v-for="option in [
                  { value: 'all', label: 'Alle' },
                  { value: 'elected', label: 'Gekozen' },
                  { value: 'not-elected', label: 'Niet gekozen' }
                ]"
                :key="option.value"
                @click="filterElected = option.value as any"
                :class="[
                  'px-3 py-1.5 text-sm font-medium rounded-lg transition-colors',
                  filterElected === option.value
                    ? 'bg-[var(--primary)] text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                ]"
              >
                {{ option.label }}
              </button>
            </div>
          </div>

          <!-- Sort by field -->
          <div class="flex flex-col gap-2">
            <label for="sortBy" class="text-xs font-semibold uppercase tracking-widest text-gray-500">Sorteren op</label>
            <select
              id="sortBy"
              v-model="sortBy"
              class="px-3 py-1.5 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-[var(--primary)]"
            >
              <option value="listPosition">Positie</option>
              <option value="firstName">Naam (A-Z)</option>
              <option value="nationalVotes">Stemmen</option>
              <option value="ranking">Ranking</option>
            </select>
          </div>

          <!-- Sort order toggle -->
          <div class="flex flex-col gap-2">
            <label class="text-xs font-semibold uppercase tracking-widest text-gray-500">Volgorde</label>
            <div class="flex gap-2">
              <button
                @click="sortOrder = 'asc'"
                :class="[
                  'flex-1 px-3 py-1.5 text-sm font-medium rounded-lg transition-colors',
                  sortOrder === 'asc'
                    ? 'bg-[var(--primary)] text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                ]"
              >
                <i class="fas fa-arrow-up mr-1" /> Oplopend
              </button>
              <button
                @click="sortOrder = 'desc'"
                :class="[
                  'flex-1 px-3 py-1.5 text-sm font-medium rounded-lg transition-colors',
                  sortOrder === 'desc'
                    ? 'bg-[var(--primary)] text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                ]"
              >
                <i class="fas fa-arrow-down mr-1" /> Aflopend
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Search Input -->
    <div class="max-w-6xl mx-auto px-6 pb-4">
      <SearchInputComponent :model-value="candidateStore.searchQuery" placeholder="Zoek een kandidaat…" class="max-w-sm" @update:model-value="(value) => candidateStore.setSearchQuery(value)" />
    </div>

    <!-- Candidates table — sits right below the info cards -->
    <div class="max-w-6xl mx-auto px-6 pb-2">
      <CandidatesTable
        :candidates="visibleCandidates"
        :loading="loading"
        :error="error"
        :search-query="candidateStore.searchQuery"
        @update:search-query="candidateStore.setSearchQuery"
      />
    </div>

    <div class="max-w-6xl mx-auto px-6 pb-6">
      <PartyTimelineComponent :party="party" />
    </div>

    <!-- Activity feed: committees, upcoming debates, news -->
    <div v-if="party.elected" class="max-w-6xl mx-auto px-6 pb-8">
      <h2 class="text-xs font-bold uppercase tracking-widest text-[var(--color-text-muted)] mb-4">Partij in de Kamer</h2>
      <PartyActivityFeedComponent :party="party" :candidates="candidates" />
    </div>

  </template>
</template>
