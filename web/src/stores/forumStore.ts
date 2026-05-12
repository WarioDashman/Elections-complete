import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAllForums } from '@/services/forumService'
import { getMyBookmarks, toggleForumBookmark } from '@/services/bookmarkService'
import type { Forum } from '@/types'

export const useForumStore = defineStore('forums', () => {
  const allForums = ref<Forum[]>([])
  const bookmarkedForumIds = ref<number[]>([])
  const error = ref<string | null>(null)

  /** Fetches all forums from the API. No-ops if data is already loaded. */
  async function fetchForums() {
    if (allForums.value.length) return
    try {
      allForums.value = await getAllForums()
    } catch {
      error.value = 'Kon forums niet laden.'
    }
  }

  /** Loads the user's bookmarked forum IDs. Should only be called when logged in. */
  async function fetchBookmarks() {
    try {
      const data = await getMyBookmarks()
      bookmarkedForumIds.value = data.forumIds
    } catch {
      /* non-critical */
    }
  }

  function isBookmarked(id: number): boolean {
    return bookmarkedForumIds.value.includes(id)
  }

  async function toggleBookmark(id: number) {
    const result = await toggleForumBookmark(id)
    if (result.bookmarked) {
      bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
    } else {
      bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
    }
  }

  return {
    allForums,
    bookmarkedForumIds,
    error,
    fetchForums,
    fetchBookmarks,
    isBookmarked,
    toggleBookmark,
  }
})
