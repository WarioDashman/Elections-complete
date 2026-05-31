<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import AlertBannerComponent from '@/components/AlertBannerComponent.vue'
import PartyPickerComponent from '@/components/partijprogramma/PartyPickerComponent.vue'
import PartyCompareCardComponent from '@/components/partijprogramma/PartyCompareCardComponent.vue'
import ChesPositionRowComponent from '@/components/partijprogramma/ChesPositionRowComponent.vue'
import ChesTopicRowComponent from '@/components/partijprogramma/ChesTopicRowComponent.vue'
import ChesPopulismRowComponent from '@/components/partijprogramma/ChesPopulismRowComponent.vue'
import { usePartyStore } from '@/stores/partyStore'
import { getNlChesParties, findChesByDutchName } from '@/services/chesService'
import { getFractieByAfkorting } from '@/services/fractieService'
import { POSITION_COLORS, TOPIC_ROWS, MAX_COMPARE_PARTIES, ELECTION_YEARS } from '@/utils/constants'
import type { Column } from '@/utils/formatters'
import type { Party, ChesParty, Fractie } from '@/types'

// ── Constants ─────────────────────────────────────────────────────────────────


// ── State ─────────────────────────────────────────────────────────────────────

const partyStore = usePartyStore()

const selectedYear = ref<number | string>(2023)
const allParties   = ref<Party[]>([])
const allChes      = ref<ChesParty[]>([])
const fractieMap   = ref<Map<string, Fractie>>(new Map())
const loading      = ref(false)
const error        = ref<string | null>(null)
const selectedIds  = ref<number[]>([])
const wikiExtracts = ref<Record<number, string>>({})
const loadingWiki  = ref<Record<number, boolean>>({})

// ── Data loading ──────────────────────────────────────────────────────────────

async function load() {
  loading.value = true
  error.value   = null
  wikiExtracts.value = {}
  try {
    const electionId = `TK${selectedYear.value}`
    const [, ches, fracties] = await Promise.all([
      partyStore.fetchParties(electionId),
      getNlChesParties().catch(() => [] as ChesParty[]),
      getFractieByAfkorting().catch(() => new Map<string, Fractie>()),
    ])
    const parties     = partyStore.getParties(electionId)
    allParties.value  = parties.filter((p) => p.elected).sort((a, b) => a.name.localeCompare(b.name))
    allChes.value     = ches
    fractieMap.value  = fracties
    selectedIds.value = allParties.value.slice(0, MAX_COMPARE_PARTIES).map((p) => p.id)
  } catch {
    error.value = 'Kon partijgegevens niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(selectedYear, load)

// ── Lookups ───────────────────────────────────────────────────────────────────

function getChesByParty(party: Party): ChesParty | null {
  return findChesByDutchName(party.name, allChes.value)
}

function getLiveSeats(party: Party): number | null {
  const nameLower = party.name.toLowerCase()
  for (const [, f] of fractieMap.value) {
    if ((f.naamNL ?? '').toLowerCase().includes(nameLower) ||
        nameLower.includes((f.afkorting ?? '').toLowerCase())) {
      return f.aantalZetels
    }
  }
  return null
}

function cardColor(party: Party): string {
  const ches = getChesByParty(party)
  const pos  = ches?.position ?? party.politicalPosition?.toLowerCase() ?? ''
  return POSITION_COLORS[pos] ?? '#15365F'
}

// ── Wikipedia extracts ────────────────────────────────────────────────────────

async function fetchWikiExtract(party: Party) {
  if (wikiExtracts.value[party.id] !== undefined || loadingWiki.value[party.id]) return
  if (party.description) {
    const d = party.description
    wikiExtracts.value = { ...wikiExtracts.value, [party.id]: d.length > 220 ? d.slice(0, 220).trimEnd() + '…' : d }
    return
  }
  loadingWiki.value = { ...loadingWiki.value, [party.id]: true }
  try {
    const res  = await fetch(`https://nl.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(party.name)}`)
    if (!res.ok) return
    const data = await res.json()
    if (data.extract) {
      const ex: string = data.extract
      wikiExtracts.value = { ...wikiExtracts.value, [party.id]: ex.length > 220 ? ex.slice(0, 220).trimEnd() + '…' : ex }
    }
  } catch { /* non-critical */ } finally {
    const next = { ...loadingWiki.value }; delete next[party.id]; loadingWiki.value = next
  }
}

// ── Computed ──────────────────────────────────────────────────────────────────

const selectedParties = computed(() =>
  allParties.value.filter((p) => selectedIds.value.includes(p.id)),
)

watch(selectedParties, (ps) => ps.forEach(fetchWikiExtract), { immediate: true })

/** Pre-built column objects passed as props to each row component. */
const columns = computed<Column[]>(() =>
  selectedParties.value.map((p) => ({
    party: p,
    ches:  getChesByParty(p),
    color: cardColor(p),
    seats: getLiveSeats(p),
  })),
)

/** Options list for the party picker. */
const partyOptions = computed(() =>
  allParties.value.map((p) => ({
    id:       p.id,
    name:     p.name,
    color:    cardColor(p),
    seats:    getLiveSeats(p),
    selected: selectedIds.value.includes(p.id),
    disabled: !selectedIds.value.includes(p.id) && selectedIds.value.length >= MAX_COMPARE_PARTIES,
  })),
)

// ── UI helpers ────────────────────────────────────────────────────────────────

function toggleParty(id: number) {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter((x) => x !== id)
  } else if (selectedIds.value.length < MAX_COMPARE_PARTIES) {
    selectedIds.value = [...selectedIds.value, id]
  }
}
</script>

<template>
  <!-- Hero -->
  <PageHeroComponent
    title="Partijprogramma Vergelijker"
    icon="fas fa-book-open"
    :description="`Vergelijk tot ${MAX_COMPARE_PARTIES} partijen op basis van de Chapel Hill Expert Survey (CHES) 2024 — expertscores op meer dan 20 politieke dimensies.`"
    :stat-value="loading ? '—' : allParties.length"
    stat-label="Partijen"
    :selected-year="selectedYear"
    :years="ELECTION_YEARS"
    @select-year="selectedYear = $event"
  />

  <div v-if="loading" class="max-w-6xl mx-auto px-6 py-8">
    <AlertBannerComponent variant="loading" message="Partijgegevens laden…" />
  </div>
  <div v-else-if="error" class="max-w-6xl mx-auto px-6">
    <AlertBannerComponent variant="error" :message="error ?? ''" />
  </div>

  <template v-else>
    <!-- Party picker -->
    <PartyPickerComponent
      :party-options="partyOptions"
      :max-parties="MAX_COMPARE_PARTIES"
      :selected-count="selectedIds.length"
      @toggle="toggleParty"
    />

    <div v-if="selectedIds.length === 0" class="flex items-center justify-center py-24 text-[var(--color-text-muted)] text-sm">
      Selecteer minimaal één partij om te vergelijken.
    </div>

    <div v-else class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-8">

      <!-- Party header cards -->
      <div
        class="grid gap-4"
        :style="{ gridTemplateColumns: `repeat(${selectedParties.length}, minmax(0, 1fr))` }"
      >
        <RouterLink
          v-for="col in columns"
          :key="col.party.id"
          :to="{ name: 'PartyDetail', params: { id: col.party.name } }"
        >
          <PartyCompareCardComponent
            :party="col.party"
            :ches="col.ches"
            :color="col.color"
            :seats="col.seats"
            :wiki-extract="wikiExtracts[col.party.id]"
            :loading-wiki="loadingWiki[col.party.id] ?? false"
            @remove="toggleParty(col.party.id)"
          />
        </RouterLink>
      </div>

      <!-- Comparison rows -->
      <ChesPositionRowComponent :columns="columns" />

      <ChesTopicRowComponent
        v-for="topic in TOPIC_ROWS"
        :key="topic.id"
        :topic="topic"
        :columns="columns"
      />

      <ChesPopulismRowComponent :columns="columns" />

      <!-- Footer attribution -->
      <p class="text-xs text-[var(--color-text-muted)] text-center pb-4">
        Partijlijst: TK{{ selectedYear }} verkiezingsuitslag.
        Politieke scores:
        <a href="https://www.chesdata.eu" target="_blank" class="text-[var(--primary-text)] hover:underline">
          Chapel Hill Expert Survey (CHES) 2024
        </a>
        — expertscores op basis van enquête oct–dec 2024.
        Zetels: live data van de Tweede Kamer OData API.
        Beschrijvingen: Wikipedia.
      </p>

    </div>
  </template>
</template>
