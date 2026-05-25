<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import type { Party, Candidate, TkCommittee } from '@/types'
import { getTkPersonProfile } from '@/services/tkProfileService'
import { useDebateStore } from '@/stores/debateStore'
import { useNewsStore } from '@/stores/newsStore'
import { formatDateDayMonth, formatDateLong } from '@/utils/formatters'

const props = defineProps<{
  party: Party
  candidates: Candidate[]
}>()

const debateStore = useDebateStore()
const newsStore = useNewsStore()

const committees = ref<TkCommittee[]>([])
const loadingCommittees = ref(false)

// ── Top 5 upcoming debates (all TK debates are relevant) ─────────────────────
const upcomingDebates = computed(() =>
  debateStore.debates.slice(0, 5)
)

// ── News mentioning the party ─────────────────────────────────────────────────
const partyKeyword = computed(() => {
  // Use the first meaningful word of the party name for matching
  const name = props.party.name.toLowerCase()
  // Try common abbreviations from the name
  const words = name.split(/[\s\-]+/).filter((w) => w.length > 2)
  return words[0] ?? name
})

const relatedNews = computed(() =>
  newsStore.articles
    .filter((a) =>
      a.title?.toLowerCase().includes(partyKeyword.value) ||
      a.summary?.toLowerCase().includes(partyKeyword.value)
    )
    .slice(0, 4)
)

// ── Committee memberships from elected MPs ────────────────────────────────────
onMounted(async () => {
  // Ensure debates and news are loaded
  debateStore.fetchDebates()
  newsStore.fetchArticles()

  // Fetch TK profiles for top 5 elected MPs and aggregate unique committees
  const elected = props.candidates
    .filter((c) => c.elected && c.firstName && c.lastName)
    .sort((a, b) => (a.ranking ?? 999) - (b.ranking ?? 999))
    .slice(0, 5)

  if (!elected.length) return
  loadingCommittees.value = true
  try {
    const profiles = await Promise.all(
      elected.map((c) => getTkPersonProfile(c.firstName!, c.lastName!))
    )
    const seen = new Set<string>()
    const result: TkCommittee[] = []
    for (const profile of profiles) {
      for (const committee of profile?.committees ?? []) {
        if (!seen.has(committee.naamNL)) {
          seen.add(committee.naamNL)
          result.push(committee)
        }
      }
    }
    committees.value = result
  } finally {
    loadingCommittees.value = false
  }
})
</script>

<template>
  <div class="grid grid-cols-1 md:grid-cols-3 gap-4">

    <!-- Commissies -->
    <div class="md:col-span-1 bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-5 flex flex-col gap-4">
      <h3 class="text-xs font-bold uppercase tracking-widest text-[var(--color-text-muted)] flex items-center gap-2">
        <i class="fas fa-users text-[var(--primary-text)]" /> Commissies
      </h3>

      <div v-if="loadingCommittees" class="flex flex-col gap-2 animate-pulse">
        <div v-for="n in 4" :key="n" class="h-10 bg-[var(--color-background-soft)] rounded-xl" />
      </div>

      <div v-else-if="committees.length" class="flex flex-col gap-2">
        <div
          v-for="c in committees"
          :key="c.naamNL"
          class="flex items-center gap-2.5 p-2.5 rounded-xl bg-[var(--surface)] hover:bg-[var(--primary)]/5 transition-colors"
        >
          <div class="w-7 h-7 rounded-lg bg-[var(--primary)]/10 flex items-center justify-center shrink-0">
            <i class="fas fa-landmark text-[var(--primary-text)] text-[10px]" />
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-xs font-semibold text-[var(--color-text)] leading-snug line-clamp-2">{{ c.naamNL }}</p>
            <p v-if="c.functie" class="text-[10px] text-[var(--color-text-muted)] mt-0.5">{{ c.functie }}</p>
          </div>
          <span v-if="c.afkorting" class="shrink-0 text-[10px] font-bold text-[var(--primary-text)] bg-[var(--primary-tint)] px-1.5 py-0.5 rounded-full">
            {{ c.afkorting }}
          </span>
        </div>
      </div>

      <p v-else class="text-xs text-[var(--color-text-muted)] text-center py-4">
        Geen commissiedata beschikbaar.
      </p>

      <p class="text-[10px] text-[var(--color-text-muted)] mt-auto">Bron: Tweede Kamer OData API</p>
    </div>

    <!-- Right column: debates + news -->
    <div class="md:col-span-2 flex flex-col gap-4">

      <!-- Upcoming debates -->
      <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-5 flex flex-col gap-3">
        <h3 class="text-xs font-bold uppercase tracking-widest text-[var(--color-text-muted)] flex items-center gap-2">
          <i class="fas fa-calendar text-[var(--accent)]" /> Aankomende debatten
        </h3>

        <div v-if="!debateStore.debates.length" class="flex gap-2 animate-pulse">
          <div v-for="n in 3" :key="n" class="h-14 flex-1 bg-[var(--color-background-soft)] rounded-xl" />
        </div>

        <div v-else-if="upcomingDebates.length" class="flex flex-col gap-2">
          <RouterLink
            v-for="debate in upcomingDebates"
            :key="debate.id"
            to="/debattenkalender"
            class="flex items-center gap-3 p-2.5 rounded-xl hover:bg-[var(--surface)] transition-colors no-underline group"
          >
            <div class="shrink-0 text-center w-12">
              <p class="text-xs font-bold text-[var(--primary-text)]">{{ formatDateDayMonth(debate.date) }}</p>
              <p class="text-[10px] text-[var(--color-text-muted)]">{{ debate.time ?? 'Gehele dag' }}</p>
            </div>
            <div class="w-px h-8 bg-[var(--color-background-soft)] shrink-0" />
            <div class="flex-1 min-w-0">
              <p class="text-xs font-semibold text-[var(--color-text)] line-clamp-1 group-hover:text-[var(--primary-text)] transition-colors">
                {{ debate.title.replace(/\[.*?\]/g, '').trim() }}
              </p>
              <p v-if="debate.location" class="text-[10px] text-[var(--color-text-muted)] mt-0.5">
                <i class="fas fa-location-dot mr-1" />{{ debate.location }}
              </p>
            </div>
          </RouterLink>
          <RouterLink to="/debattenkalender" class="text-xs text-[var(--primary-text)] hover:underline mt-1 no-underline self-start">
            Bekijk alle debatten →
          </RouterLink>
        </div>

        <p v-else class="text-xs text-[var(--color-text-muted)]">Geen aankomende debatten gevonden.</p>
      </div>

      <!-- Related news -->
      <div v-if="relatedNews.length" class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-5 flex flex-col gap-3">
        <h3 class="text-xs font-bold uppercase tracking-widest text-[var(--color-text-muted)] flex items-center gap-2">
          <i class="fas fa-newspaper text-amber-500" /> In het nieuws
        </h3>

        <div class="flex flex-col gap-2">
          <a
            v-for="article in relatedNews"
            :key="article.url"
            :href="article.url"
            target="_blank"
            rel="noopener noreferrer"
            class="flex items-start gap-3 p-2.5 rounded-xl hover:bg-[var(--surface)] transition-colors no-underline group"
          >
            <div v-if="article.imageUrl" class="w-14 h-10 rounded-lg overflow-hidden shrink-0 bg-[var(--color-background-soft)]">
              <img :src="article.imageUrl" :alt="article.title" class="w-full h-full object-cover" />
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-xs font-semibold text-[var(--color-text)] line-clamp-2 group-hover:text-[var(--primary-text)] transition-colors leading-snug">
                {{ article.title }}
              </p>
              <p class="text-[10px] text-[var(--color-text-muted)] mt-0.5">{{ article.source }} · {{ formatDateLong(article.publishedAt) }}</p>
            </div>
            <i class="fas fa-arrow-up-right-from-square text-[var(--color-text-muted)] text-[10px] shrink-0 mt-1" />
          </a>
        </div>
      </div>

    </div>
  </div>
</template>
