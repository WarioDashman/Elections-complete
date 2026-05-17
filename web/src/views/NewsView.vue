<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLatestNews } from '@/services/newsService'
import type { NewsArticle } from '@/types'
import { getMyBookmarks, toggleNewsBookmark } from '@/services/bookmarkService'
import { useAuthStore } from '@/stores/authStore'
import CardComponent from '@/components/CardComponent.vue'
import ModalComponent from '@/components/ModalComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import FilterDropdownComponent from '@/components/FilterDropdownComponent.vue'
import SortDropdownComponent from '@/components/SortDropdownComponent.vue'
import type { SortOption } from '@/components/SortDropdownComponent.vue'

const authStore = useAuthStore()
const router = useRouter()
const showLoginModal = ref(false)
const articles = ref<NewsArticle[]>([])
const query = ref('')
const activeSource = ref('')
const sort = ref('newest')
const loading = ref(true)
const error = ref<string | null>(null)

const sources = computed(() => [...new Set(articles.value.map((a) => a.source).filter(Boolean))])

const sortOptions: SortOption[] = [
  { value: 'newest', label: 'Nieuwste eerst', icon: 'fas fa-clock' },
  { value: 'oldest', label: 'Oudste eerst',   icon: 'fas fa-clock-rotate-left' },
]

const filteredArticles = computed(() => {
  let result = articles.value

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

const featured = computed(() => filteredArticles.value[0] ?? null)
const rest = computed(() => filteredArticles.value.slice(1))

// ── Bookmarks ────────────────────────────────────────────────────────────────
const bookmarkedUrls = ref<Set<string>>(new Set())
const bookmarkLoading = ref<Set<string>>(new Set())

function isBookmarked(url: string) {
  return bookmarkedUrls.value.has(url)
}

async function handleNewsBookmark(article: NewsArticle, e: Event) {
  if (!authStore.isLoggedIn) {
    showLoginModal.value = true
    return
  }
  if (bookmarkLoading.value.has(article.url)) return
  bookmarkLoading.value = new Set([...bookmarkLoading.value, article.url])
  try {
    const result = await toggleNewsBookmark({
      url: article.url,
      title: article.title,
      imageUrl: article.imageUrl ?? null,
      source: article.source ?? null,
      publishedAt: article.publishedAt ?? null,
    })
    if (result.bookmarked) {
      bookmarkedUrls.value = new Set([...bookmarkedUrls.value, article.url])
    } else {
      const next = new Set(bookmarkedUrls.value)
      next.delete(article.url)
      bookmarkedUrls.value = next
    }
  } finally {
    const next = new Set(bookmarkLoading.value)
    next.delete(article.url)
    bookmarkLoading.value = next
  }
}

function formatDate(iso: string | null): string {
  if (!iso) return ''
  try {
    return new Date(iso).toLocaleDateString('nl-NL', {
      day: 'numeric', month: 'long', year: 'numeric',
    })
  } catch {
    return iso
  }
}

onMounted(async () => {
  try {
    articles.value = await getLatestNews()
  } catch {
    error.value = 'Kon het nieuws niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
  if (authStore.isLoggedIn) {
    try {
      const bookmarks = await getMyBookmarks()
      bookmarkedUrls.value = new Set(bookmarks.news.map((n) => n.url))
    } catch { /* non-critical */ }
  }
})
</script>

<template>
  <!-- Header banner -->
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold leading-tight m-0">Politiek Nieuws</h1>
      <p class="text-white/60 mt-2 text-base m-0">Laatste berichten van NOS Politiek en NU.nl</p>
    </div>
  </div>

  <!-- Controls bar -->
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex items-center gap-3">
      <div class="flex-1">
        <SearchInputComponent v-model="query" placeholder="Zoek een artikel…" />
      </div>
      <FilterDropdownComponent v-model="activeSource" :options="sources" label="Bron" icon="fas fa-newspaper" />
      <SortDropdownComponent v-model="sort" :options="sortOptions" />
    </div>
  </div>

  <!-- Loading -->
  <LoadingComponent v-if="loading" size="lg" message="Nieuws laden…" />

  <!-- Error -->
  <div v-else-if="error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r">
    {{ error }}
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
        :date="formatDate(featured.publishedAt)"
        :href="featured.url"
        :bookmarked="isBookmarked(featured.url)"
        :show-bookmark="true"
        @bookmark="handleNewsBookmark(featured!, $event)"
      />
    </div>

    <!-- Grid articles -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <CardComponent
        v-for="article in rest"
        :key="article.url"
        variant="grid"
        badge-color="gold"
        :image="article.imageUrl"
        :badge="article.source"
        :title="article.title"
        :description="article.summary"
        :date="formatDate(article.publishedAt)"
        :href="article.url"
        :bookmarked="isBookmarked(article.url)"
        :show-bookmark="true"
        @bookmark="handleNewsBookmark(article, $event)"
      />
    </div>

    <p v-if="filteredArticles.length === 0" class="text-[#6b7280] text-center py-12">
      {{ query ? `Geen artikelen gevonden voor "${query}".` : 'Geen artikelen gevonden.' }}
    </p>
  </div>

  <!-- Login required modal -->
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
