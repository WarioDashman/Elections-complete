import type { ChesParty, Party } from '@/types'

const API_BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8081'

/** Routes an external image URL through the backend proxy to avoid browser-side rate limiting. */
export function imageProxyUrl(url: string | null | undefined): string | null {
  if (!url) return null
  return `${API_BASE}/image-proxy?url=${encodeURIComponent(url)}`
}

/** Returns a display name for a candidate, falling back to initials when firstName is absent (e.g. FvD). */
export function candidateDisplayName(
  candidate: { firstName?: string | null; initials?: string | null; lastName?: string | null },
  fallback = 'Onbekende kandidaat',
): string {
  const first = candidate.firstName?.trim() || candidate.initials?.trim() || null
  const last  = candidate.lastName?.trim() || null
  return [first, last].filter(Boolean).join(' ') || fallback
}

// ── Shared types ──────────────────────────────────────────────────────────────

export type Badge = { label: string; color: string }

/** A single column in the CHES comparison grid (one party's data). */
export interface Column {
  party: Party
  ches:  ChesParty | null
  color: string
  seats: number | null
}

/** One row definition in the policy-topic comparison table. */
export interface TopicRow {
  id:          string
  label:       string
  icon:        string
  description: string
  scoreKey:    keyof ChesParty
  getBadge:    (v: number) => Badge
  lowLabel:    string
  highLabel:   string
  min?:        number
  max?:        number
  /** Denominator shown in the score text (defaults to max ?? 10). */
  maxDisplay?: number
}

// ── Date formatters ───────────────────────────────────────────────────────────

/**
 * Formats a date string as "12 jan 2024" (day numeric, month short, year numeric).
 * Used for forum posts, replies, news cards, account pages.
 */
export function formatDate(dateStr: string | null | undefined): string {
  if (!dateStr) return ''
  try {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
      day: 'numeric', month: 'short', year: 'numeric',
    })
  } catch {
    return dateStr
  }
}

/**
 * Formats a date string as "12 januari 2024" (day numeric, month long, year numeric).
 * Used for forum detail headers, news articles, candidate birth dates.
 */
export function formatDateLong(dateStr: string | null | undefined): string {
  if (!dateStr) return ''
  try {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
      day: 'numeric', month: 'long', year: 'numeric',
    })
  } catch {
    return dateStr
  }
}

/**
 * Formats a date string as "maandag 12 januari 2024" (weekday long, day numeric, month long, year numeric).
 * Used for debate calendar date group headers.
 */
export function formatDateWeekday(dateStr: string | null | undefined): string {
  if (!dateStr) return ''
  try {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
      weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
    })
  } catch {
    return dateStr
  }
}

/**
 * Formats a date string as "12 jan" (day numeric, month short, no year).
 * Used for compact reminder date badges in the notification bell.
 */
export function formatDateDayMonth(dateStr: string | null | undefined): string {
  if (!dateStr) return ''
  try {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
      day: 'numeric', month: 'short',
    })
  } catch {
    return dateStr
  }
}

/**
 * Formats a date string as "jan 2024" (month short, year numeric).
 * Used for MP side-role start/end dates.
 */
export function formatDateMonthYear(dateStr: string | null | undefined): string {
  if (!dateStr) return ''
  try {
    return new Date(dateStr).toLocaleDateString('nl-NL', {
      month: 'short', year: 'numeric',
    })
  } catch {
    return dateStr
  }
}

// ── Number formatter ──────────────────────────────────────────────────────────

/**
 * Formats a number with Dutch thousands separators, e.g. 1.234.567.
 * Returns '—' for null/undefined.
 */
export function formatNumber(n: number | null | undefined): string {
  if (n == null) return '—'
  return n.toLocaleString('nl-NL')
}

// ── Text formatter ────────────────────────────────────────────────────────────

/** Truncates text to maxLength characters, appending '…' if cut. */
export function truncate(text: string, maxLength: number): string {
  if (text.length <= maxLength) return text
  return text.slice(0, maxLength).trimEnd() + '…'
}

// ── CHES utility ──────────────────────────────────────────────────────────────

/** Maps a score on [min, max] to a fill percentage clamped to [0, 100]. */
export function barPct(score: number | null | undefined, min = 0, max = 10): number {
  if (score == null) return 0
  return Math.round(Math.min(Math.max(((score - min) / (max - min)) * 100, 0), 100))
}

// ── CHES badge functions ──────────────────────────────────────────────────────

export function environmentBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Topprioriteit',    color: '#15803d' }
  if (v >= 5.5) return { label: 'Hoge prioriteit',  color: '#16a34a' }
  if (v >= 3.5) return { label: 'Gemiddeld',        color: '#d97706' }
  return               { label: 'Lage prioriteit',  color: '#6b7280' }
}

export function immigrationBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Sterk restrictief', color: '#991b1b' }
  if (v >= 5.5) return { label: 'Restrictief',       color: '#dc2626' }
  if (v >= 3.5) return { label: 'Gematigd',          color: '#d97706' }
  return               { label: 'Pro-immigratie',    color: '#2563eb' }
}

export function lawOrderBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Sterke wet&orde',  color: '#4338ca' }
  if (v >= 5.5) return { label: 'Wet & orde',       color: '#2563eb' }
  if (v >= 3.5) return { label: 'Gematigd',         color: '#d97706' }
  return               { label: 'Burgerrechten',    color: '#16a34a' }
}

export function redistributionBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Sterk pro',           color: '#15803d' }
  if (v >= 5.5) return { label: 'Pro-herverdeling',    color: '#16a34a' }
  if (v >= 3.5) return { label: 'Gematigd',            color: '#d97706' }
  return               { label: 'Tegen herverdeling',  color: '#dc2626' }
}

export function spendingBadge(v: number): Badge {
  if (v <= 2.5) return { label: 'Veel overheidsgeld', color: '#15803d' }
  if (v <= 4.5) return { label: 'Pro-uitgaven',       color: '#16a34a' }
  if (v <= 6.5) return { label: 'Gematigd',           color: '#d97706' }
  return               { label: 'Bezuinigingsgezind', color: '#dc2626' }
}

export function galtanBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Autoritair',   color: '#4338ca' }
  if (v >= 5.5) return { label: 'Traditioneel', color: '#6d28d9' }
  if (v >= 3.5) return { label: 'Gematigd',     color: '#d97706' }
  return               { label: 'Progressief',  color: '#16a34a' }
}

export function euBadge(v: number): Badge {
  if (v >= 5.5) return { label: 'Pro-Europa',    color: '#2563eb' }
  if (v >= 3.5) return { label: 'Gematigd',      color: '#d97706' }
  return               { label: 'Eurosceptisch', color: '#dc2626' }
}

export function populismBadge(v: number): Badge {
  if (v >= 7.5) return { label: 'Sterk populistisch', color: '#dc2626' }
  if (v >= 5.5) return { label: 'Populistisch',       color: '#ea580c' }
  if (v >= 3.5) return { label: 'Enigszins',          color: '#d97706' }
  return               { label: 'Niet populistisch',  color: '#6b7280' }
}
