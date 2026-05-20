<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useNewsStore } from '@/stores/newsStore'
import { useForumStore } from '@/stores/forumStore'
import { usePartyStore } from '@/stores/partyStore'
import { formatDate, formatDateLong, imageProxyUrl } from '@/utils/formatters'

const route = useRoute()
const router = useRouter()
const newsStore = useNewsStore()
const forumStore = useForumStore()
const partyStore = usePartyStore()

const query = ref((route.query.q as string) ?? '')
const inputRef = ref<HTMLInputElement | null>(null)

// Keep URL in sync with input
watch(query, (q) => {
  router.replace({ query: q.trim() ? { q: q.trim() } : {} })
})
watch(() => route.query.q, (q) => {
  if (q !== query.value) query.value = (q as string) ?? ''
})

onMounted(() => {
  inputRef.value?.focus()
  newsStore.fetchArticles()
  forumStore.fetchForums()
  partyStore.fetchParties('TK2023')
})

const q = computed(() => query.value.trim().toLowerCase())
const hasQuery = computed(() => q.value.length >= 2)

const partyResults = computed(() => {
  if (!hasQuery.value) return []
  return partyStore.getParties('TK2023')
    .filter((p) => p.name.toLowerCase().includes(q.value))
    .slice(0, 6)
})

const newsResults = computed(() => {
  if (!hasQuery.value) return []
  return newsStore.articles
    .filter((a) =>
      a.title?.toLowerCase().includes(q.value) ||
      a.summary?.toLowerCase().includes(q.value)
    )
    .slice(0, 6)
})

const forumResults = computed(() => {
  if (!hasQuery.value) return []
  return forumStore.allForums
    .filter((f) =>
      f.title.toLowerCase().includes(q.value) ||
      f.description?.toLowerCase().includes(q.value)
    )
    .slice(0, 6)
})

const totalResults = computed(() =>
  partyResults.value.length + newsResults.value.length + forumResults.value.length
)
</script>

<template>
  <!-- Hero search bar -->
  <div class="bg-[var(--primary)] px-6 py-12">
    <div class="max-w-2xl mx-auto">
      <h1 class="text-3xl font-bold text-white mb-6 text-center">Zoeken</h1>
      <div class="relative">
        <i class="fas fa-search absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 text-sm" />
        <input
          ref="inputRef"
          v-model="query"
          type="search"
          placeholder="Zoek partijen, nieuws, forums…"
          class="w-full pl-10 pr-4 py-3.5 rounded-xl bg-white text-gray-800 text-base placeholder:text-gray-400 outline-none shadow-lg focus:ring-2 focus:ring-[var(--accent)]"
        />
      </div>
      <p v-if="hasQuery && totalResults > 0" class="text-white/50 text-sm text-center mt-3">
        {{ totalResults }} resultaten voor "{{ query.trim() }}"
      </p>
    </div>
  </div>

  <!-- Results -->
  <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-10">

    <!-- Empty state -->
    <div v-if="!hasQuery" class="text-center py-16">
      <i class="fas fa-search text-4xl text-gray-200 mb-4 block" />
      <p class="text-gray-400">Typ minimaal 2 tekens om te zoeken.</p>
    </div>

    <div v-else-if="totalResults === 0" class="text-center py-16">
      <i class="fas fa-face-frown text-4xl text-gray-200 mb-4 block" />
      <p class="text-gray-500 font-medium">Geen resultaten voor "{{ query.trim() }}"</p>
      <p class="text-gray-400 text-sm mt-1">Probeer een andere zoekterm.</p>
    </div>

    <!-- Partijen -->
    <section v-if="partyResults.length">
      <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-4 flex items-center gap-2">
        <i class="fas fa-flag text-[var(--primary)]" /> Partijen
        <span class="ml-auto text-gray-300 font-normal normal-case">{{ partyResults.length }}</span>
      </h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <RouterLink
          v-for="party in partyResults"
          :key="party.id"
          :to="`/parties/${party.id}`"
          class="flex items-center gap-3 bg-white rounded-xl px-4 py-3 border border-gray-100 shadow-sm hover:shadow-md hover:border-[var(--primary)]/30 transition-all no-underline group"
        >
          <div class="w-10 h-10 rounded-lg bg-gray-50 border border-gray-100 flex items-center justify-center shrink-0 overflow-hidden">
            <img v-if="party.logoUrl" :src="imageProxyUrl(party.logoUrl)!" :alt="party.name" class="w-full h-full object-contain p-1" />
            <span v-else class="text-sm font-bold text-[var(--primary)]">{{ party.name.charAt(0) }}</span>
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-semibold text-gray-800 truncate group-hover:text-[var(--primary)] transition-colors">{{ party.name }}</p>
            <p class="text-xs text-gray-400">{{ party.electionId }}</p>
          </div>
          <i class="fas fa-chevron-right text-gray-300 text-xs shrink-0" />
        </RouterLink>
      </div>
    </section>

    <!-- Nieuws -->
    <section v-if="newsResults.length">
      <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-4 flex items-center gap-2">
        <i class="fas fa-newspaper text-[var(--accent)]" /> Nieuws
        <span class="ml-auto text-gray-300 font-normal normal-case">{{ newsResults.length }}</span>
      </h2>
      <div class="flex flex-col gap-2">
        <a
          v-for="article in newsResults"
          :key="article.url"
          :href="article.url"
          target="_blank"
          rel="noopener noreferrer"
          class="flex items-start gap-4 bg-white rounded-xl px-4 py-3 border border-gray-100 shadow-sm hover:shadow-md hover:border-[var(--accent)]/30 transition-all no-underline group"
        >
          <div v-if="article.imageUrl" class="w-16 h-12 rounded-lg overflow-hidden shrink-0 bg-gray-100">
            <img :src="article.imageUrl" :alt="article.title" class="w-full h-full object-cover" />
          </div>
          <div class="flex-1 min-w-0">
            <span class="text-[10px] font-semibold uppercase tracking-wider text-[var(--accent)]">{{ article.source }}</span>
            <p class="text-sm font-semibold text-gray-800 leading-snug line-clamp-2 group-hover:text-[var(--primary)] transition-colors">{{ article.title }}</p>
            <p class="text-xs text-gray-400 mt-0.5">{{ formatDateLong(article.publishedAt) }}</p>
          </div>
          <i class="fas fa-external-link-alt text-gray-300 text-xs shrink-0 mt-1" />
        </a>
      </div>
    </section>

    <!-- Forums -->
    <section v-if="forumResults.length">
      <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-4 flex items-center gap-2">
        <i class="fas fa-comments text-green-600" /> Forums
        <span class="ml-auto text-gray-300 font-normal normal-case">{{ forumResults.length }}</span>
      </h2>
      <div class="flex flex-col gap-2">
        <RouterLink
          v-for="forum in forumResults"
          :key="forum.id"
          :to="`/forums/${forum.id}`"
          class="flex items-start gap-4 bg-white rounded-xl px-4 py-3 border border-gray-100 shadow-sm hover:shadow-md hover:border-green-200 transition-all no-underline group"
        >
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2 mb-0.5">
              <span class="text-[10px] font-bold uppercase tracking-wider text-[var(--primary)] bg-[var(--primary)]/8 px-1.5 py-0.5 rounded-full">{{ forum.type }}</span>
              <span class="text-xs text-gray-400">{{ formatDate(forum.dateCreated) }}</span>
            </div>
            <p class="text-sm font-semibold text-gray-800 leading-snug line-clamp-1 group-hover:text-[var(--primary)] transition-colors">{{ forum.title }}</p>
            <p class="text-xs text-gray-400 line-clamp-1 mt-0.5">{{ forum.description }}</p>
          </div>
          <div class="shrink-0 flex items-center gap-1 text-xs text-gray-400">
            <i class="fas fa-comment text-[10px]" /> {{ forum.replyCount }}
          </div>
        </RouterLink>
      </div>
    </section>
  </div>
</template>
