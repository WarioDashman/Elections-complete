import type { ChesParty, Party } from '@/types'

// ── Types ─────────────────────────────────────────────────────────────────────

export type Badge = { label: string; color: string }

/** A single column in the comparison grid (one party's data). */
export interface Column {
  party: Party
  ches: ChesParty | null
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

// ── Constants ─────────────────────────────────────────────────────────────────

export const POSITION_COLORS: Record<string, string> = {
  left:           '#dc2626',
  'centre-left':  '#ea580c',
  centre:         '#4b5563',
  'centre-right': '#2563eb',
  right:          '#4338ca',
}

export const POSITION_LABELS: Record<string, string> = {
  left:           'Links',
  'centre-left':  'Centrum-links',
  centre:         'Centrum',
  'centre-right': 'Centrum-rechts',
  right:          'Rechts',
}

// ── Utility ───────────────────────────────────────────────────────────────────

/** Maps a score on [min, max] to a fill percentage clamped to [0, 100]. */
export function barPct(score: number | null | undefined, min = 0, max = 10): number {
  if (score == null) return 0
  return Math.round(Math.min(Math.max(((score - min) / (max - min)) * 100, 0), 100))
}

// ── Badge functions ───────────────────────────────────────────────────────────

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
  if (v >= 7.5) return { label: 'Sterk pro',            color: '#15803d' }
  if (v >= 5.5) return { label: 'Pro-herverdeling',     color: '#16a34a' }
  if (v >= 3.5) return { label: 'Gematigd',             color: '#d97706' }
  return               { label: 'Tegen herverdeling',   color: '#dc2626' }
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

// ── Topic rows ────────────────────────────────────────────────────────────────

export const TOPIC_ROWS: TopicRow[] = [
  {
    id: 'klimaat', label: 'Klimaat & Milieu', icon: 'fas fa-leaf',
    description: 'Mate waarin de partij milieu- en klimaatbeleid prioriteit geeft (CHES: environment, 0–10)',
    scoreKey: 'environment', getBadge: environmentBadge,
    lowLabel: 'Lage prioriteit', highLabel: 'Topprioriteit',
  },
  {
    id: 'migratie', label: 'Migratie & Diversiteit', icon: 'fas fa-globe-europe',
    description: 'Mate van restrictief migratiebeleid (CHES: immigrate_policy, 0=open, 10=restrictief)',
    scoreKey: 'immigratePolicy', getBadge: immigrationBadge,
    lowLabel: 'Pro-immigratie', highLabel: 'Sterk restrictief',
  },
  {
    id: 'veiligheid', label: 'Veiligheid & Rechtsstaat', icon: 'fas fa-shield-alt',
    description: 'Nadruk op wet & orde versus burgerrechten (CHES: civlib_laworder, 0=burgerrechten, 10=wet&orde)',
    scoreKey: 'civlibLaworder', getBadge: lawOrderBadge,
    lowLabel: 'Burgerrechten', highLabel: 'Wet & orde',
  },
  {
    id: 'zorg', label: 'Sociale zekerheid & Zorg', icon: 'fas fa-heart',
    description: 'Voorkeur voor herverdeling van welvaart (CHES: redistribution, 0=tegen, 10=voor)',
    scoreKey: 'redistribution', getBadge: redistributionBadge,
    lowLabel: 'Tegen herverdeling', highLabel: 'Sterk pro',
  },
  {
    id: 'onderwijs', label: 'Overheidsuitgaven', icon: 'fas fa-hand-holding-usd',
    description: 'Voorkeur voor overheidsuitgaven vs belastingverlaging (CHES: spendvtax, 0=meer uitgaven, 10=bezuinigen)',
    scoreKey: 'spendvtax', getBadge: spendingBadge,
    lowLabel: 'Veel overheidsgeld', highLabel: 'Bezuinigingsgezind',
  },
  {
    id: 'europa', label: 'Europese integratie', icon: 'fas fa-star',
    description: 'Houding tegenover Europese integratie (CHES: eu_position, 1=anti, 7=pro)',
    scoreKey: 'euPosition', getBadge: euBadge,
    lowLabel: 'Eurosceptisch', highLabel: 'Pro-Europa',
    min: 1, max: 7, maxDisplay: 7,
  },
]
