<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import type { CandidateDetail, TkPersonProfile } from '@/types'
import { useCandidateStore } from '@/stores/candidateStore'
import { getTkPersonProfile } from '@/services/tkProfileService'
import AlertBannerComponent from '@/components/AlertBannerComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import InfoCardComponent from '@/components/InfoCardComponent.vue'
import TagListComponent from '@/components/TagListComponent.vue'
import StatusBadgeComponent from '@/components/StatusBadgeComponent.vue'
import { formatDateLong, formatDateMonthYear, formatNumber, imageProxyUrl, candidateDisplayName } from '@/utils/formatters'

const props = defineProps<{ electionId: string; id: string }>()
const router = useRouter()
const candidateStore = useCandidateStore()

const candidate = ref<CandidateDetail | null>(null)
const tkProfile  = ref<TkPersonProfile | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

const fullName = computed(() =>
    candidate.value ? candidateDisplayName(candidate.value) : ''
)

const formattedBirthDate = computed(() =>
    candidate.value?.birthDate ? formatDateLong(candidate.value.birthDate) : null
)

const avatarLetter = computed(() =>
    (candidate.value?.firstName ?? candidate.value?.initials ?? candidate.value?.lastName ?? '?').charAt(0).toUpperCase()
)

const personalItems = computed(() => [
    { label: 'Geboortedatum', value: formattedBirthDate.value,    hidden: !formattedBirthDate.value },
    { label: 'Geboorteplaats', value: candidate.value?.birthPlace, hidden: !candidate.value?.birthPlace },
    { label: 'Nationaliteit',  value: candidate.value?.nationality, hidden: !candidate.value?.nationality },
    { label: 'Etniciteit',     value: candidate.value?.ethnicity,  hidden: !candidate.value?.ethnicity },
    { label: 'Geslacht',       value: candidate.value?.gender === 'male' ? 'Man' : candidate.value?.gender === 'female' ? 'Vrouw' : candidate.value?.gender, hidden: !candidate.value?.gender },
    { label: 'Lengte',         value: candidate.value?.height,     hidden: !candidate.value?.height },
    { label: 'Partner',        value: candidate.value?.spouse,     hidden: !candidate.value?.spouse },
    { label: 'Religie',        value: candidate.value?.religion,   hidden: !candidate.value?.religion },
    { label: 'Woonplaats',     value: candidate.value?.locality,   hidden: !candidate.value?.locality },
])

const electionItems = computed(() => [
    { label: 'Partij',              value: candidate.value?.partyName,    hidden: !candidate.value?.partyName },
    { label: 'Lid van partij sinds', value: candidate.value?.partyStartYear, hidden: !candidate.value?.partyStartYear },
    { label: 'Lijstpositie',        value: candidate.value?.listPosition ? `#${candidate.value.listPosition}` : null, hidden: !candidate.value?.listPosition },
    { label: `Stemmen (${candidate.value?.electionId})`, value: candidate.value?.nationalVotes != null ? formatNumber(candidate.value.nationalVotes) : undefined, hidden: !candidate.value?.nationalVotes },
    { label: 'Status',              value: candidate.value?.elected ? 'Gekozen' : 'Niet gekozen',
      valueClass: candidate.value?.elected ? 'text-[var(--color-success-text)]' : '' },
])

onMounted(async () => {
    try {
        await candidateStore.fetchCandidateDetail(props.electionId, props.id)
        candidate.value = candidateStore.getCandidateDetail(props.electionId, props.id)
        if (candidate.value?.firstName && candidate.value?.lastName) {
            getTkPersonProfile(candidate.value.firstName, candidate.value.lastName)
                .then((profile) => { tkProfile.value = profile })
        }
    } catch {
        error.value = 'Kandidaatinformatie kon niet worden geladen.'
    } finally {
        loading.value = false
    }
})
</script>

<template>
    <!-- Hero -->
    <div class="bg-[var(--primary)] text-white px-6 py-10">
        <div class="max-w-6xl mx-auto flex items-center gap-8 max-md:flex-col max-md:text-center">

            <!-- Avatar / photo -->
            <div class="shrink-0 w-32 h-32 rounded-2xl overflow-hidden shadow-lg bg-[var(--surface-card)] flex items-center justify-center max-md:w-24 max-md:h-24">
                <img v-if="candidate?.imageUrl" :src="imageProxyUrl(candidate.imageUrl)!" :alt="fullName" class="w-full h-full object-cover" />
                <span v-else class="text-4xl font-bold text-[var(--primary-text)] select-none">{{ avatarLetter }}</span>
            </div>

            <!-- Name + meta -->
            <div class="flex flex-col gap-2">
                <div v-if="loading" class="h-10 w-64 bg-white/20 rounded animate-pulse" />
                <h1 v-else class="text-4xl font-bold leading-tight m-0 max-md:text-3xl">
                    {{ fullName || 'Onbekende kandidaat' }}
                    <span v-if="candidate?.nickname" class="text-2xl font-normal text-white/50 ml-2">"{{ candidate.nickname }}"</span>
                </h1>
                <div class="flex items-center gap-3 flex-wrap max-md:justify-center">
                    <StatusBadgeComponent v-if="candidate?.elected !== undefined" :elected="candidate.elected" variant="dark" />
                    <span v-if="candidate?.partyName" class="text-white/70 text-sm">{{ candidate.partyName }}</span>
                    <span v-if="candidate?.electionId" class="text-white/40 text-sm">{{ candidate.electionId }}</span>
                    <a v-if="candidate?.twitterHandle" :href="`https://twitter.com/${candidate.twitterHandle}`"
                       target="_blank" rel="noopener noreferrer"
                       class="text-sm text-[var(--accent)] hover:text-[#d4b96a] transition-colors no-underline">
                        <i class="fab fa-x-twitter mr-1"></i>@{{ candidate.twitterHandle }}
                    </a>
                    <a v-if="candidate?.wikipediaTitle" :href="`https://nl.wikipedia.org/wiki/${candidate.wikipediaTitle}`"
                       target="_blank" rel="noopener noreferrer"
                       class="text-sm text-[var(--accent)] hover:text-[#d4b96a] transition-colors no-underline">
                        Wikipedia →
                    </a>
                </div>
            </div>

            <button @click="router.back()"
                class="ml-auto shrink-0 px-4 py-2 border border-white/30 text-white/70 text-sm rounded-lg hover:bg-white/10 transition-colors max-md:ml-0">
                ← Terug
            </button>
        </div>
    </div>

    <div v-if="loading" class="max-w-6xl mx-auto px-6">
        <LoadingComponent size="lg" message="Kandidaat laden…" />
    </div>
    <div v-else-if="error" class="max-w-6xl mx-auto px-6">
        <AlertBannerComponent variant="error" :message="error" />
    </div>

    <!-- Content -->
    <div v-else-if="candidate" class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-6">

        <InfoCardComponent v-if="candidate.description" :title="`Over ${candidate.firstName ?? candidate.initials ?? candidate.lastName}`">
            <p class="text-[var(--color-heading)] leading-relaxed m-0">{{ candidate.description }}</p>
        </InfoCardComponent>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">

            <InfoCardComponent title="Persoonlijke gegevens" :items="personalItems" />
            <InfoCardComponent title="Verkiezingsgegevens"   :items="electionItems" />

            <InfoCardComponent v-if="candidate.languages?.length" title="Talen">
                <TagListComponent :tags="candidate.languages" color="blue" />
            </InfoCardComponent>

            <InfoCardComponent v-if="candidate.educatedAt?.length" title="Opleiding">
                <div class="flex flex-col gap-1.5">
                    <div v-for="school in candidate.educatedAt" :key="school" class="flex items-center gap-2 text-sm text-[var(--color-heading)]">
                        <i class="fas fa-graduation-cap text-[var(--accent)] text-xs"></i> {{ school }}
                    </div>
                </div>
            </InfoCardComponent>

            <InfoCardComponent v-if="candidate.occupations?.length" title="Beroepen">
                <TagListComponent :tags="candidate.occupations" color="blue" />
            </InfoCardComponent>

            <InfoCardComponent v-if="candidate.positionsHeld?.length" title="Politieke functies">
                <div class="flex flex-col gap-1.5">
                    <div v-for="pos in candidate.positionsHeld" :key="pos" class="flex items-center gap-2 text-sm text-[var(--color-heading)]">
                        <span class="w-1.5 h-1.5 rounded-full bg-[var(--accent)] shrink-0"></span> {{ pos }}
                    </div>
                </div>
            </InfoCardComponent>

            <InfoCardComponent v-if="candidate.notableWorks?.length" title="Bekende werken">
                <div class="flex flex-col gap-1.5">
                    <div v-for="work in candidate.notableWorks" :key="work" class="flex items-center gap-2 text-sm text-[var(--color-heading)]">
                        <i class="fas fa-book text-[var(--accent)] text-xs"></i> {{ work }}
                    </div>
                </div>
            </InfoCardComponent>

            <InfoCardComponent v-if="candidate.awards?.length" title="Onderscheidingen">
                <div class="flex flex-col gap-1.5">
                    <div v-for="award in candidate.awards" :key="award" class="flex items-center gap-2 text-sm text-[var(--color-heading)]">
                        <i class="fas fa-award text-[var(--accent)] text-xs"></i> {{ award }}
                    </div>
                </div>
            </InfoCardComponent>

        </div>

        <!-- No Wikidata -->
        <div v-if="!candidate.description && !candidate.birthDate && !candidate.occupations?.length && !candidate.positionsHeld?.length"
             class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-8 shadow-sm text-center text-[var(--color-text-muted)] text-sm">
            Geen aanvullende informatie gevonden voor deze kandidaat via Wikipedia/Wikidata.
        </div>

        <!-- TK committee memberships -->
        <InfoCardComponent v-if="tkProfile?.committees?.length" title="Commissies (Tweede Kamer)">
            <div class="flex flex-col gap-2">
                <div
                    v-for="c in tkProfile.committees"
                    :key="c.naamNL"
                    class="flex items-start gap-3 py-2 border-b border-[var(--color-border)] last:border-0"
                >
                    <div class="w-8 h-8 rounded-lg bg-[var(--primary-tint)] flex items-center justify-center shrink-0">
                        <i class="fas fa-users text-[var(--primary-text)] text-xs" />
                    </div>
                    <div>
                        <p class="text-sm font-medium text-[var(--color-heading)] leading-snug">{{ c.naamNL }}</p>
                        <p v-if="c.functie" class="text-xs text-[var(--color-text-muted)] mt-0.5">{{ c.functie }}</p>
                    </div>
                    <span v-if="c.afkorting" class="ml-auto text-xs font-semibold text-[var(--primary-text)] bg-[var(--primary-tint)] px-2 py-0.5 rounded-full shrink-0">
                        {{ c.afkorting }}
                    </span>
                </div>
            </div>
        </InfoCardComponent>

        <!-- TK nevenfuncties (side positions) -->
        <InfoCardComponent v-if="tkProfile?.nevenfuncties?.length" title="Nevenfuncties (Tweede Kamer)">
            <div class="flex flex-col gap-2">
                <div
                    v-for="(n, i) in tkProfile.nevenfuncties"
                    :key="i"
                    class="flex items-start gap-3 py-2 border-b border-[var(--color-border)] last:border-0"
                >
                    <div class="w-8 h-8 rounded-lg bg-[var(--accent)]/10 flex items-center justify-center shrink-0">
                        <i class="fas fa-briefcase text-[var(--accent)] text-xs" />
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="text-sm font-medium text-[var(--color-heading)] leading-snug">{{ n.functie ?? 'Functie onbekend' }}</p>
                        <p v-if="n.werkgever" class="text-xs text-[var(--color-text-muted)] mt-0.5">{{ n.werkgever }}</p>
                        <p v-if="n.vergoedingSoort" class="text-xs text-[var(--color-text-muted)] mt-0.5">{{ n.vergoedingSoort }}</p>
                    </div>
                    <div v-if="n.van" class="text-right shrink-0">
                        <span class="text-xs text-[var(--color-text-muted)]">
                            {{ formatDateMonthYear(n.van) }}
                            <template v-if="n.totEnMet">
                                – {{ formatDateMonthYear(n.totEnMet) }}
                            </template>
                            <template v-else>– heden</template>
                        </span>
                    </div>
                </div>
            </div>
            <p class="text-xs text-[var(--color-text-muted)] mt-3">Bron: Tweede Kamer OData API</p>
        </InfoCardComponent>

    </div>
</template>
