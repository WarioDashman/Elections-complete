<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import type { CandidateDetail } from '@/types'
import { getCandidateById } from '@/services/candidateService'

const props = defineProps<{ electionId: string; id: string }>()
const router = useRouter()

const candidate = ref<CandidateDetail | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

const fullName = computed(() =>
    [candidate.value?.firstName, candidate.value?.lastName].filter(Boolean).join(' ')
)

const formattedBirthDate = computed(() => {
    const d = candidate.value?.birthDate
    if (!d) return null
    try {
        return new Date(d).toLocaleDateString('nl-NL', { day: 'numeric', month: 'long', year: 'numeric' })
    } catch { return d }
})

const avatarLetter = computed(() =>
    (candidate.value?.firstName ?? candidate.value?.lastName ?? '?').charAt(0).toUpperCase()
)

onMounted(async () => {
    try {
        candidate.value = await getCandidateById(props.electionId, props.id)
    } catch {
        error.value = 'Kandidaatinformatie kon niet worden geladen.'
    } finally {
        loading.value = false
    }
})
</script>

<template>
    <!-- Hero -->
    <div class="bg-[#15365F] text-white px-6 py-10">
        <div class="max-w-6xl mx-auto flex items-center gap-8 max-md:flex-col max-md:text-center">

            <!-- Avatar / photo -->
            <div class="shrink-0 w-32 h-32 rounded-2xl overflow-hidden shadow-lg bg-white flex items-center justify-center max-md:w-24 max-md:h-24">
                <img v-if="candidate?.imageUrl" :src="candidate.imageUrl" :alt="fullName" class="w-full h-full object-cover" />
                <span v-else class="text-4xl font-bold text-[#15365F] select-none">{{ avatarLetter }}</span>
            </div>

            <!-- Name + meta -->
            <div class="flex flex-col gap-2">
                <div v-if="loading" class="h-10 w-64 bg-white/20 rounded animate-pulse" />
                <h1 v-else class="text-4xl font-bold leading-tight m-0 max-md:text-3xl">
                    {{ fullName || 'Onbekende kandidaat' }}
                    <span v-if="candidate?.nickname" class="text-2xl font-normal text-white/50 ml-2">"{{ candidate.nickname }}"</span>
                </h1>

                <div class="flex items-center gap-3 flex-wrap max-md:justify-center">
                    <span v-if="candidate?.elected" class="text-sm font-medium px-3 py-1 rounded-full bg-green-500/20 text-green-300">
                        ✓ Gekozen
                    </span>
                    <span v-if="candidate?.partyName" class="text-white/70 text-sm">{{ candidate.partyName }}</span>
                    <span v-if="candidate?.electionId" class="text-white/40 text-sm">{{ candidate.electionId }}</span>
                    <a
                        v-if="candidate?.twitterHandle"
                        :href="`https://twitter.com/${candidate.twitterHandle}`"
                        target="_blank" rel="noopener noreferrer"
                        class="text-sm text-[#C3A456] hover:text-[#d4b96a] transition-colors no-underline"
                    >
                        <i class="fab fa-x-twitter mr-1"></i>@{{ candidate.twitterHandle }}
                    </a>
                    <a
                        v-if="candidate?.wikipediaTitle"
                        :href="`https://nl.wikipedia.org/wiki/${candidate.wikipediaTitle}`"
                        target="_blank" rel="noopener noreferrer"
                        class="text-sm text-[#C3A456] hover:text-[#d4b96a] transition-colors no-underline"
                    >
                        Wikipedia →
                    </a>
                </div>
            </div>

            <button
                @click="router.back()"
                class="ml-auto shrink-0 px-4 py-2 border border-white/30 text-white/70 text-sm rounded-lg hover:bg-white/10 transition-colors max-md:ml-0"
            >
                ← Terug
            </button>
        </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="max-w-6xl mx-auto px-6 py-16 flex justify-center text-[#6b7280]">
        <span class="animate-pulse">Laden…</span>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r">
        {{ error }}
    </div>

    <!-- Content -->
    <div v-else-if="candidate" class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-6">

        <!-- Wikipedia description -->
        <div v-if="candidate.description" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
            <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Over {{ candidate.firstName }}</h2>
            <p class="text-[#111827] leading-relaxed m-0">{{ candidate.description }}</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">

            <!-- Personal facts -->
            <div class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Persoonlijke gegevens</h2>
                <div class="flex flex-col gap-2.5">
                    <div v-if="formattedBirthDate" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Geboortedatum</span>
                        <span class="font-medium text-[#111827]">{{ formattedBirthDate }}</span>
                    </div>
                    <div v-if="candidate.birthPlace" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Geboorteplaats</span>
                        <span class="font-medium text-[#111827]">{{ candidate.birthPlace }}</span>
                    </div>
                    <div v-if="candidate.nationality" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Nationaliteit</span>
                        <span class="font-medium text-[#111827]">{{ candidate.nationality }}</span>
                    </div>
                    <div v-if="candidate.ethnicity" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Etniciteit</span>
                        <span class="font-medium text-[#111827]">{{ candidate.ethnicity }}</span>
                    </div>
                    <div v-if="candidate.gender" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Geslacht</span>
                        <span class="font-medium text-[#111827]">{{ candidate.gender === 'male' ? 'Man' : candidate.gender === 'female' ? 'Vrouw' : candidate.gender }}</span>
                    </div>
                    <div v-if="candidate.height" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Lengte</span>
                        <span class="font-medium text-[#111827]">{{ candidate.height }}</span>
                    </div>
                    <div v-if="candidate.spouse" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Partner</span>
                        <span class="font-medium text-[#111827]">{{ candidate.spouse }}</span>
                    </div>
                    <div v-if="candidate.religion" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Religie</span>
                        <span class="font-medium text-[#111827]">{{ candidate.religion }}</span>
                    </div>
                    <div v-if="candidate.locality" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Woonplaats</span>
                        <span class="font-medium text-[#111827]">{{ candidate.locality }}</span>
                    </div>
                </div>
            </div>

            <!-- Election facts -->
            <div class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Verkiezingsgegevens</h2>
                <div class="flex flex-col gap-2.5">
                    <div v-if="candidate.partyName" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Partij</span>
                        <span class="font-medium text-[#111827]">{{ candidate.partyName }}</span>
                    </div>
                    <div v-if="candidate.partyStartYear" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Lid van partij sinds</span>
                        <span class="font-medium text-[#111827]">{{ candidate.partyStartYear }}</span>
                    </div>
                    <div v-if="candidate.listPosition" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Lijstpositie</span>
                        <span class="font-medium text-[#111827]">#{{ candidate.listPosition }}</span>
                    </div>
                    <div v-if="candidate.nationalVotes" class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Stemmen ({{ candidate.electionId }})</span>
                        <span class="font-medium text-[#111827]">{{ candidate.nationalVotes.toLocaleString('nl-NL') }}</span>
                    </div>
                    <div class="flex justify-between text-sm">
                        <span class="text-[#6b7280]">Status</span>
                        <span :class="candidate.elected ? 'text-green-600 font-medium' : 'text-[#6b7280] font-medium'">
                            {{ candidate.elected ? 'Gekozen' : 'Niet gekozen' }}
                        </span>
                    </div>
                </div>
            </div>

            <!-- Languages -->
            <div v-if="candidate.languages?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Talen</h2>
                <div class="flex flex-wrap gap-1.5">
                    <span v-for="lang in candidate.languages" :key="lang"
                        class="px-2.5 py-1 bg-[#15365F]/10 text-[#15365F] text-xs font-medium rounded-full">
                        {{ lang }}
                    </span>
                </div>
            </div>

            <!-- Education -->
            <div v-if="candidate.educatedAt?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Opleiding</h2>
                <div class="flex flex-col gap-1.5">
                    <div v-for="school in candidate.educatedAt" :key="school" class="flex items-center gap-2 text-sm text-[#111827]">
                        <i class="fas fa-graduation-cap text-[#C3A456] text-xs"></i>
                        {{ school }}
                    </div>
                </div>
            </div>

            <!-- Occupations -->
            <div v-if="candidate.occupations?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Beroepen</h2>
                <div class="flex flex-wrap gap-1.5">
                    <span v-for="occ in candidate.occupations" :key="occ"
                        class="px-2.5 py-1 bg-[#15365F]/10 text-[#15365F] text-xs font-medium rounded-full">
                        {{ occ }}
                    </span>
                </div>
            </div>

            <!-- Positions held -->
            <div v-if="candidate.positionsHeld?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Politieke functies</h2>
                <div class="flex flex-col gap-1.5">
                    <div v-for="pos in candidate.positionsHeld" :key="pos" class="flex items-center gap-2 text-sm text-[#111827]">
                        <span class="w-1.5 h-1.5 rounded-full bg-[#C3A456] shrink-0"></span>
                        {{ pos }}
                    </div>
                </div>
            </div>

            <!-- Notable works -->
            <div v-if="candidate.notableWorks?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Bekende werken</h2>
                <div class="flex flex-col gap-1.5">
                    <div v-for="work in candidate.notableWorks" :key="work" class="flex items-center gap-2 text-sm text-[#111827]">
                        <i class="fas fa-book text-[#C3A456] text-xs"></i>
                        {{ work }}
                    </div>
                </div>
            </div>

            <!-- Awards -->
            <div v-if="candidate.awards?.length" class="bg-white border border-[#e5e7eb] rounded-xl p-5 shadow-sm">
                <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-3">Onderscheidingen</h2>
                <div class="flex flex-col gap-1.5">
                    <div v-for="award in candidate.awards" :key="award" class="flex items-center gap-2 text-sm text-[#111827]">
                        <i class="fas fa-award text-[#C3A456] text-xs"></i>
                        {{ award }}
                    </div>
                </div>
            </div>

        </div>

        <!-- No Wikidata found -->
        <div
            v-if="!candidate.description && !candidate.birthDate && !candidate.occupations?.length && !candidate.positionsHeld?.length"
            class="bg-white border border-[#e5e7eb] rounded-xl p-8 shadow-sm text-center text-[#6b7280] text-sm"
        >
            Geen aanvullende informatie gevonden voor deze kandidaat via Wikipedia/Wikidata.
        </div>
    </div>
</template>
