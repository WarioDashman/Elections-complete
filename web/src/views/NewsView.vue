<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useNewsStore } from '@/stores/newsStore'
import CardComponent from '@/components/CardComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import FilterDropdownComponent from '@/components/FilterDropdownComponent.vue'
import SortDropdownComponent from '@/components/SortDropdownComponent.vue'
import SkeletonNewsCardComponent from '@/components/skeletons/SkeletonNewsCardComponent.vue'
import SkeletonNewsHeroComponent from '@/components/skeletons/SkeletonNewsHeroComponent.vue'
import type { SortOption } from '@/components/SortDropdownComponent.vue'
import { formatDateLong } from '@/utils/formatters'

const authStore = useAuthStore()
const newsStore = useNewsStore()
const router = useRouter()

const showLoginModal = ref(false)
const query = ref('')
const activeSource = ref('')
const sort = ref('newest')

// ── Infinite scroll ───────────────────────────────────────────────────────────
const PAGE_SIZE = 12
const displayCount = ref(PAGE_SIZE)
const sentinelRef = ref<HTMLElement | null>(null)
let observer: IntersectionObserver | null = null

const sources = computed(() => [...new Set(newsStore.articles.map((a) => a.source).filter(Boolean))])

const sortOptions: SortOption[] = [
  { value: 'newest', label: 'Nieuwste eerst', icon: 'fas fa-clock' },
  { value: 'oldest', label: 'Oudste eerst',   icon: 'fas fa-clock-rotate-left' },
]

const filteredArticles = computed(() => {
  let result = newsStore.articles

  if (query.value.trim()) {
    const q = query.value.toLowerCase()
    result = result.filter(
      (a) => a.title?.toLowerCase().includes(q) || a.summary?.toLowerCase().includes(q)
    )
  }

  if (activeSource.value) {
    result = result.filter((a) => a.source === activeSource.value)
  }

  if (sort.value === 'oldest') {
    result = [...result].sort((a, b) =>
      new Date(a.publishedAt ?? 0).getTime() - new Date(b.publishedAt ?? 0).getTime()
    )
  } else {
    result = [...result].sort((a, b) =>
      new Date(b.publishedAt ?? 0).getTime() - new Date(a.publishedAt ?? 0).getTime()
    )
  }
  return result
})

// Reset scroll when filters change
watch([query, activeSource, sort], () => { displayCount.value = PAGE_SIZE })

const featured = computed(() => filteredArticles.value[0] ?? null)
const displayedRest = computed(() => filteredArticles.value.slice(1, displayCount.value))
const hasMore = computed(() => displayCount.value < filteredArticles.value.length)

function handleBookmark(article: typeof newsStore.articles[number]) {
  if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
  newsStore.toggleBookmark(article)
}

function setupObserver() {
  observer = new IntersectionObserver(
    (entries) => {
      if (entries[0].isIntersecting && hasMore.value) {
        displayCount.value += PAGE_SIZE
      }
    },
    { rootMargin: '200px' }
  )
  if (sentinelRef.value) observer.observe(sentinelRef.value)
}

onMounted(async () => {
  await newsStore.fetchArticles()
  if (authStore.isLoggedIn) newsStore.fetchBookmarks()
  setupObserver()
})

onUnmounted(() => observer?.disconnect())
</script>

<template>
  <!-- Header banner -->
  <div class="bg-[var(--primary)] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold leading-tight m-0 flex items-center gap-3"><i class="fas fa-newspaper text-[var(--accent)] text-lg"></i>Politiek Nieuws</h1>
      <p class="text-white/60 mt-2 text-base m-0">Laatste berichten van NOS Politiek en NU.nl</p>
    </div>
  </div>

  <!-- Controls bar -->
  <div class="sticky top-24 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex items-center gap-3">
      <div class="flex-1">
        <SearchInputComponent v-model="query" placeholder="Zoek een artikel…" />
      </div>
      <FilterDropdownComponent v-model="activeSource" :options="sources" label="Bron" icon="fas fa-newspaper" />
      <SortDropdownComponent v-model="sort" :options="sortOptions" />
    </div>
  </div>

  <!-- Skeleton loading -->
  <div v-if="newsStore.loading" class="max-w-6xl mx-auto px-6 py-8">
    <div class="mb-6">
      <SkeletonNewsHeroComponent />
    </div>
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <SkeletonNewsCardComponent v-for="n in 6" :key="n" />
    </div>
  </div>

  <!-- Error -->
  <div v-else-if="newsStore.error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-[var(--color-error-bg)] text-[var(--color-error-text)] rounded-r">
    {{ newsStore.error }}
  </div>

  <!-- Articles -->
  <div v-else class="max-w-6xl mx-auto px-6 py-8">
    <!-- Featured article -->
    <div v-if="featured" class="mb-6">
      <CardComponent
        variant="hero"
        badge-color="gold"
        :image="featured.imageUrl"
        :badge="featured.source"
        :title="featured.title"
        :description="featured.summary"
        :date="formatDateLong(featured.publishedAt)"
        :href="featured.url"
        :bookmarked="newsStore.isBookmarked(featured.url)"
        :show-bookmark="true"
        @bookmark="handleBookmark(featured!)"
      />
    </div>

    <!-- Grid articles -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <CardComponent
        v-for="article in displayedRest"
        :key="article.url"
        variant="grid"
        badge-color="gold"
        :image="article.imageUrl"
        :badge="article.source"
        :title="article.title"
        :description="article.summary"
        :date="formatDateLong(article.publishedAt)"
        :href="article.url"
        :bookmarked="newsStore.isBookmarked(article.url)"
        :show-bookmark="true"
        @bookmark="handleBookmark(article)"
      />
    </div>

    <!-- Sentinel for infinite scroll -->
    <div ref="sentinelRef" class="h-1 mt-4" />

    <!-- Loading more indicator -->
    <div v-if="hasMore" class="flex justify-center py-8">
      <div class="w-6 h-6 rounded-full border-2 border-[var(--primary)] border-t-transparent animate-spin" />
    </div>

    <p v-if="filteredArticles.length === 0" class="text-[var(--color-text-muted)] text-center py-12">
      {{ query ? `Geen artikelen gevonden voor "${query}".` : 'Geen artikelen gevonden.' }}
    </p>
  </div>

  <ModalComponent
    v-if="showLoginModal"
    variant="info"
    title="Inloggen vereist"
    description="Je moet ingelogd zijn om artikelen op te slaan."
    confirm-text="Inloggen"
    cancel-text="Sluiten"
    @confirm="router.push('/login')"
    @cancel="showLoginModal = false"
  />
</template>
