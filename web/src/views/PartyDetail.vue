<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import FooterComponent from '../components/Layout/FooterComponent.vue'
import NavBarComponent from '../components/Layout/NavBarComponent.vue'
import { getCandidatesByParty } from '@/services/candidateService'
import { getParty } from '@/services/partyService'
import CandidatesTable from '@/components/Election/CandidatesTable.vue'
import PartyLogo from '@/components/Election/PartyLogo.vue'

type Candidate = {
  id: number
  listPosition: number
  firstName?: string
  lastName?: string
  elected?: boolean
  ranking?: number
  nationalVotes?: number
  result2023?: number
  result2021?: number
}

type BackendParty = {
  id: string
  elected?: boolean
  candidates?: Candidate[]
}

type PartyProfile = {
  name: string
  logoUrl: string
  baseDetails: string
  history: string
  positions: string
  websiteUrl: string
}

const props = defineProps<{ id: string }>()
const electionId = 'TK2023'

const PARTY_ALIASES: Record<string, string> = {
  d66: 'D66',
  vvd: 'VVD',
  groenlinks: 'GroenLinks',
  groenlinkspvda: 'GroenLinksPvdA',
  cda: 'CDA',
  bbb: 'BBB',
  bij1: 'BIJ1',
  bvnl: 'BVNL',
  denk: 'DENK',
  fvd: 'FvD',
  ja21: 'JA21',
  lp: 'LP',
  nsc: 'NSC',
  piratenpartij: 'PiratenPartij',
  pvda: 'PVDA',
  pvdd: 'PvDD',
  pvv: 'PVV',
  sgp: 'SGP',
  sp: 'SP',
  volt: 'Volt',
  christenunie: 'ChristenUnie',
  '50plus': '50PLUS',
}

const PARTY_PROFILES: Record<string, PartyProfile> = {
  D66: {
    name: 'D66',
    logoUrl: '/D66.png',
    baseDetails:
      'Democraten 66 is een progressieve partij die nadruk legt op onderwijs, democratische vernieuwing en gelijke kansen.',
    history:
      'D66 werd opgericht in 1966 en groeide uit tot een partij die zichzelf presenteert als sociaal-liberaal en hervormingsgericht.',
    positions:
      'Belangrijke speerpunten zijn onderwijs, klimaatbeleid, meer zeggenschap voor burgers en het versterken van de rechtsstaat.',
    websiteUrl: 'https://d66.nl',
  },
  VVD: {
    name: 'VVD',
    logoUrl: '/VVD.jpg',
    baseDetails:
      'De VVD profileert zich als liberale partij met nadruk op economie, ondernemerschap en veiligheid.',
    history:
      'De partij bestaat sinds 1948 en is jarenlang een belangrijke regeringspartij geweest binnen de Nederlandse politiek.',
    positions:
      'Speerpunten zijn belastingverlaging, meer ruimte voor bedrijven, strengere veiligheid en een beperkte overheid.',
    websiteUrl: 'https://www.vvd.nl',
  },
  GroenLinks: {
    name: 'GroenLinks',
    logoUrl: '/Groenlinks.png',
    baseDetails: 'GroenLinks legt de nadruk op duurzaamheid, solidariteit en sociale gelijkheid.',
    history:
      'De partij ontstond in 1989 uit een fusie van meerdere linkse partijen en groeide uit tot een groene progressieve speler.',
    positions:
      'Belangrijke onderwerpen zijn klimaat, bestaanszekerheid, betaalbare woningen en eerlijke kansen voor iedereen.',
    websiteUrl: 'https://groenlinks.nl',
  },
}

const party = ref<BackendParty | null>(null)
const candidates = ref<Candidate[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

const resolvedPartyId = computed(() => {
  const rawId = props.id?.trim() ?? ''
  return PARTY_ALIASES[rawId.toLowerCase()] ?? rawId
})

const profile = computed<PartyProfile>(() => {
  return (
    PARTY_PROFILES[resolvedPartyId.value] ?? {
      name: resolvedPartyId.value || 'Onbekende partij',
      logoUrl: '/favicon.ico',
      baseDetails: 'Er is nog geen partijomschrijving beschikbaar voor deze partij.',
      history: 'Voeg partijhistorie toe zodra deze gegevens beschikbaar zijn.',
      positions: 'Voeg partijstandpunten toe zodra deze gegevens beschikbaar zijn.',
      websiteUrl: 'https://www.kiesraad.nl',
    }
  )
})

const visibleCandidates = computed(() => {
  return [...candidates.value].sort((a, b) => {
    const aRanking = a.ranking ?? Number.MAX_SAFE_INTEGER
    const bRanking = b.ranking ?? Number.MAX_SAFE_INTEGER

    if (aRanking !== bRanking) {
      return aRanking - bRanking
    }

    return (a.listPosition ?? 0) - (b.listPosition ?? 0)
  })
})



async function loadParty() {
  loading.value = true
  error.value = null

  try {
    // Load 2023 data
    const [partyResponse, candidateResponse] = await Promise.all([
      getParty(electionId, resolvedPartyId.value),
      getCandidatesByParty(electionId, resolvedPartyId.value),
    ])

    party.value = partyResponse as BackendParty
    const candidates2023 = Array.isArray((partyResponse as BackendParty)?.candidates)
      ? ((partyResponse as BackendParty).candidates ?? [])
      : (candidateResponse as Candidate[])

    // Load 2021 data
    let candidates2021: Candidate[] = []
    try {
      const candidates2021Response = await getCandidatesByParty('TK2021', resolvedPartyId.value)
      candidates2021 = Array.isArray(candidates2021Response) ? candidates2021Response : []
    } catch (err2021) {
      console.warn('Could not load 2021 candidates:', err2021)
      // Continue with just 2023 data
    }

    // Merge 2023 and 2021 data by matching candidates
    const mergedCandidates = candidates2023.map((cand2023) => {
      const match2021 = candidates2021.find(
        (cand2021) =>
          (cand2021.firstName === cand2023.firstName && cand2021.lastName === cand2023.lastName) ||
          cand2021.listPosition === cand2023.listPosition,
      )

      return {
        ...cand2023,
        result2023: cand2023.nationalVotes,
        result2021: match2021?.nationalVotes,
      }
    })

    candidates.value = mergedCandidates
  } catch (err) {
    console.error('Failed to load party detail:', err)
    error.value = 'Kon partijdetails niet laden. De vaste partijgegevens blijven zichtbaar.'
    party.value = null
    candidates.value = []
  } finally {
    loading.value = false
  }
}

watch(resolvedPartyId, loadParty, { immediate: true })

const electedText = computed(() => {
  if (party.value?.elected === undefined || party.value?.elected === null) {
    return 'Resultaat nog niet beschikbaar'
  }

  return party.value.elected ? 'Gekozen' : 'Niet gekozen'
})
</script>

<template>
  <NavBarComponent />

  <main class="page">
    <section class="hero">
      <aside class="partyAside">
        <PartyLogo :name="profile.name" :logo-url="profile.logoUrl">
          <div class="partyNameSmall">{{ profile.name }}</div>
          <div class="status">{{ electedText }}</div>
        </PartyLogo>
      </aside>

      <section class="detailsCard">
        <h1 class="title">{{ profile.name }}</h1>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Basisinformatie</h2>
          <p>{{ profile.baseDetails }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Geschiedenis</h2>
          <p>{{ profile.history }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Standpunten</h2>
          <p>{{ profile.positions }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Website</h2>
          <a :href="profile.websiteUrl" target="_blank" rel="noreferrer">{{
            profile.websiteUrl
          }}</a>
        </div>
      </section>
    </section>

    <CandidatesTable :candidates="visibleCandidates" :loading="loading" :error="error" />
  </main>

  <FooterComponent />
</template>

<style scoped>
.page {
  padding: 32px 48px 48px;
  color: #111827;
}

.hero {
  display: grid;
  grid-template-columns: minmax(220px, 320px) 1fr;
  gap: 32px;
  align-items: start;
}

.partyCard,
.detailsCard,
.candidatesCard {
  border: 1px solid #c7cbd1;
  background: #f6f7f9;
  color: #111827;
}

.partyCard {
  padding: 18px;
}

.logoWrap {
  aspect-ratio: 1 / 1;
  min-height: 140px;
  display: grid;
  place-items: center;
  background: #fff;
}

.logo {
  max-width: 72%;
  max-height: 72%;
  object-fit: contain;
}

.partyNameSmall {
  margin-top: 12px;
  text-align: center;
  font-weight: 700;
}

.status {
  margin-top: 4px;
  text-align: center;
  color: #4b5563;
  font-size: 0.95rem;
}

.detailsCard {
  padding: 22px 24px;
}

.title {
  margin: 0 0 18px;
  font-size: 40px;
  font-weight: 600;
}

.sectionBlock + .sectionBlock {
  margin-top: 18px;
}

.sectionTitle {
  margin: 0 0 6px;
  font-size: 18px;
}

.sectionBlock p,
.sectionBlock a {
  font-size: 16px;
  line-height: 1.5;
}

.candidatesCard {
  margin-top: 32px;
  padding: 20px 24px 24px;
}

.headerRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.h2 {
  margin: 0;
  font-size: 22px;
}

.hint {
  color: #6b7280;
  font-size: 0.95rem;
}

.errorBox {
  margin: 0 0 14px;
  padding: 10px 12px;
  border-left: 4px solid #f59e0b;
  background: #fff7ed;
  color: #9a3412;
}

.table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  text-align: left;
  padding: 12px 10px;
  border-bottom: 1px solid #dde1e7;
}

.votesCell {
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.candidateName {
  font-weight: 600;
}

.candidateMeta {
  margin-top: 2px;
  color: #6b7280;
  font-size: 0.9rem;
}

.note {
  margin: 14px 0 0;
  color: #6b7280;
  font-size: 0.95rem;
}

.empty {
  color: #5b6472;
}

@media (max-width: 900px) {
  .page {
    padding: 24px 16px 40px;
  }

  .hero {
    grid-template-columns: 1fr;
  }

  .title {
    font-size: 32px;
  }
}
</style>
