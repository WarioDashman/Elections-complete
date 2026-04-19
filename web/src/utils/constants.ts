import type { PostStatus } from "../types"

export const BASE_URL = 'https://jsonplaceholder.typicode.com'

export const POST_STATUSES: PostStatus[] = ['draft', 'published', 'archived']

export const STATUS_LABELS: Record<PostStatus, string> = {
  draft: 'Draft',
  published: 'Published',
  archived: 'Archived',
}

export const STATUS_COLORS: Record<PostStatus, string> = {
  published: '#d4edda',
  draft: '#fff3cd',
  archived: '#e2e3e5',
}

export function truncate(text: string, maxLength: number): string {
  if (text.length <= maxLength) return text
  return text.slice(0, maxLength).trimEnd() + '…'
}

export function formatDate(dateStr: string): string {
  return new Date(dateStr).toLocaleDateString('nl-NL', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })
}
