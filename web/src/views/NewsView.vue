<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getLatestNews } from '@/services/newsService'
import type { NewsArticle } from '@/types'
import { getMyBookmarks, toggleNewsBookmark } from '@/services/bookmarkService'
import { useAuthStore } from '@/stores/authStore'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import FilterDropdownComponent from '@/components/FilterDropdownComponent.vue'
import SortDropdownComponent from '@/components/SortDropdownComponent.vue'
import type { SortOption } from '@/components/SortDropdownComponent.vue'

const authStore = useAuthStore()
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

// Set of bookmarked news URLs
const bookmarkedUrls = ref<Set<string>>(new Set())
const bookmarkLoading = ref<Set<string>>(new Set())

function isBookmarked(url: string) {
  return bookmarkedUrls.value.has(url)
}

async function handleNewsBookmark(article: NewsArticle, e: Event) {
  e.preventDefault()
  e.stopPropagation()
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
      day: 'numeric',
      month: 'long',
      year: 'numeric',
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
      <p class="text-white/60 mt-2 text-base m-0">
        Laatste berichten van NOS Politiek en NU.nl
      </p>
    </div>
  </div>

  <!-- Controls bar -->
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex items-center gap-3">
      <div class="flex-1">
        <SearchInputComponent v-model="query" placeholder="Zoek een artikel…" />
      </div>
      <FilterDropdownComponent
        v-model="activeSource"
        :options="sources"
        label="Bron"
        icon="fas fa-newspaper"
      />
      <SortDropdownComponent v-model="sort" :options="sortOptions" />
    </div>
  </div>

  <!-- Loading -->
  <div v-if="loading" class="max-w-6xl mx-auto px-6 py-16 flex justify-center text-[#6b7280]">
    <span>Laden…</span>
  </div>

  <!-- Error -->
  <div
    v-else-if="error"
    class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r"
  >
    {{ error }}
  </div>

  <!-- Articles grid -->
  <div v-else class="max-w-6xl mx-auto px-6 py-8">

    <!-- Featured article (first item) -->
    <a
      v-if="featured"
      :href="featured.url"
      target="_blank"
      rel="noopener noreferrer"
      class="no-underline block mb-6 group"
    >
      <div class="bg-white border border-[#e5e7eb] rounded-xl overflow-hidden shadow-sm hover:shadow-md transition-shadow">
        <div class="flex flex-col md:flex-row">
          <div
            v-if="featured.imageUrl"
            class="md:w-96 shrink-0 bg-[#f3f4f6] overflow-hidden"
          >
            <img
              :src="featured.imageUrl"
              :alt="featured.title"
              class="w-full h-56 md:h-full object-cover group-hover:scale-105 transition-transform duration-300"
            />
          </div>
          <div class="p-6 flex flex-col justify-between gap-3">
            <div>
              <span class="text-xs font-semibold uppercase tracking-widest text-[#C3A456]">
                {{ featured.source }}
              </span>
              <h2 class="text-2xl font-bold text-[#111827] mt-1 leading-snug group-hover:text-[#15365F] transition-colors">
                {{ featured.title }}
              </h2>
              <p v-if="featured.summary" class="text-[#6b7280] text-sm leading-relaxed mt-2 line-clamp-3">
                {{ featured.summary }}
              </p>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-xs text-[#9ca3af]">{{ formatDate(featured.publishedAt) }}</span>
              <div class="flex items-center gap-3">
                <button
                  v-if="authStore.isLoggedIn"
                  @click="(e) => handleNewsBookmark(featured!, e)"
                  :title="isBookmarked(featured.url) ? 'Verwijder bladwijzer' : 'Sla op'"
                  class="transition-colors duration-150"
                  :class="isBookmarked(featured.url) ? 'text-[#C3A456]' : 'text-[#9ca3af] hover:text-[#C3A456]'"
                >
                  <i class="fas fa-bookmark text-sm"></i>
                </button>
                <span class="text-sm text-[#15365F] font-medium">Lees meer →</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </a>

    <!-- Remaining articles grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <a
        v-for="article in rest"
        :key="article.url"
        :href="article.url"
        target="_blank"
        rel="noopener noreferrer"
        class="no-underline group"
      >
        <div class="bg-white border border-[#e5e7eb] rounded-xl overflow-hidden shadow-sm hover:shadow-md transition-shadow h-full flex flex-col">
          <div v-if="article.imageUrl" class="overflow-hidden bg-[#f3f4f6]">
            <img
              :src="article.imageUrl"
              :alt="article.title"
              class="w-full h-44 object-cover group-hover:scale-105 transition-transform duration-300"
            />
          </div>
          <div class="p-4 flex flex-col gap-2 flex-1">
            <span class="text-xs font-semibold uppercase tracking-widest text-[#C3A456]">
              {{ article.source }}
            </span>
            <h3 class="text-base font-semibold text-[#111827] leading-snug group-hover:text-[#15365F] transition-colors line-clamp-3">
              {{ article.title }}
            </h3>
            <p v-if="article.summary" class="text-[#6b7280] text-sm leading-relaxed line-clamp-2 flex-1">
              {{ article.summary }}
            </p>
            <div class="flex items-center justify-between mt-auto pt-1">
              <span class="text-xs text-[#9ca3af]">{{ formatDate(article.publishedAt) }}</span>
              <button
                v-if="authStore.isLoggedIn"
                @click="(e) => handleNewsBookmark(article, e)"
                :title="isBookmarked(article.url) ? 'Verwijder bladwijzer' : 'Sla op'"
                class="transition-colors duration-150"
                :class="isBookmarked(article.url) ? 'text-[#C3A456]' : 'text-[#9ca3af] hover:text-[#C3A456]'"
              >
                <i class="fas fa-bookmark text-xs"></i>
              </button>
            </div>
          </div>
        </div>
      </a>
    </div>

    <p v-if="filteredArticles.length === 0" class="text-[#6b7280] text-center py-12">
      {{ query ? `Geen artikelen gevonden voor "${query}".` : 'Geen artikelen gevonden.' }}
    </p>
  </div>
</template>
