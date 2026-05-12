import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getLatestNews } from '@/services/newsService'
import { getMyBookmarks, toggleNewsBookmark } from '@/services/bookmarkService'
import { useToastStore } from '@/stores/toastStore'
import type { NewsArticle } from '@/types'

export const useNewsStore = defineStore('news', () => {
  const articles = ref<NewsArticle[]>([])
  const loading = ref(true)
  const error = ref<string | null>(null)

  // Sets are not deeply reactive — always replace with a new Set to trigger updates
  const bookmarkedUrls = ref<Set<string>>(new Set())
  const bookmarkLoading = ref<Set<string>>(new Set())

  /** Fetches articles from the API. No-ops if data is already loaded. */
  async function fetchArticles() {
    if (articles.value.length) return
    loading.value = true
    error.value = null
    try {
      articles.value = await getLatestNews()
    } catch {
      error.value = 'Kon het nieuws niet laden. Probeer het later opnieuw.'
    } finally {
      loading.value = false
    }
  }

  /** Loads the user's saved bookmarks. Should only be called when logged in. */
  async function fetchBookmarks() {
    try {
      const data = await getMyBookmarks()
      bookmarkedUrls.value = new Set(data.news.map((n) => n.url))
    } catch {
      /* non-critical — bookmarks just won't be highlighted */
    }
  }

  function isBookmarked(url: string): boolean {
    return bookmarkedUrls.value.has(url)
  }

  async function toggleBookmark(article: NewsArticle) {
    const toast = useToastStore()
    if (bookmarkLoading.value.has(article.url)) return

    const wasBookmarked = bookmarkedUrls.value.has(article.url)

    // Optimistic update
    if (wasBookmarked) {
      const next = new Set(bookmarkedUrls.value)
      next.delete(article.url)
      bookmarkedUrls.value = next
    } else {
      bookmarkedUrls.value = new Set([...bookmarkedUrls.value, article.url])
    }

    bookmarkLoading.value = new Set([...bookmarkLoading.value, article.url])
    try {
      const result = await toggleNewsBookmark({
        url: article.url,
        title: article.title,
        imageUrl: article.imageUrl ?? null,
        source: article.source ?? null,
        publishedAt: article.publishedAt ?? null,
      })
      // Reconcile with server response
      if (result.bookmarked) {
        bookmarkedUrls.value = new Set([...bookmarkedUrls.value, article.url])
      } else {
        const next = new Set(bookmarkedUrls.value)
        next.delete(article.url)
        bookmarkedUrls.value = next
      }
      toast.show(result.bookmarked ? 'Artikel opgeslagen' : 'Bladwijzer verwijderd', result.bookmarked ? 'success' : 'info')
    } catch {
      // Revert on error
      if (wasBookmarked) {
        bookmarkedUrls.value = new Set([...bookmarkedUrls.value, article.url])
      } else {
        const next = new Set(bookmarkedUrls.value)
        next.delete(article.url)
        bookmarkedUrls.value = next
      }
      toast.show('Kon bladwijzer niet opslaan', 'error')
    } finally {
      const next = new Set(bookmarkLoading.value)
      next.delete(article.url)
      bookmarkLoading.value = next
    }
  }

  return {
    articles,
    loading,
    error,
    bookmarkedUrls,
    bookmarkLoading,
    fetchArticles,
    fetchBookmarks,
    isBookmarked,
    toggleBookmark,
  }
})
