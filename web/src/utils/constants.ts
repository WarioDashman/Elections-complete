import type { TopicRow } from './formatters'
import {
  environmentBadge,
  immigrationBadge,
  lawOrderBadge,
  redistributionBadge,
  spendingBadge,
  euBadge,
} from './formatters'

// ── Election years ────────────────────────────────────────────────────────────

/** All available election years plus the "all years" option, for year-picker dropdowns. */
export const ELECTION_YEARS_WITH_ALL: (number | string)[] = ['all', 2023, 2021]

/** Just the numeric election years, for loading data across all years. */
export const ELECTION_YEARS: number[] = [2023, 2021]

// ── Forum ─────────────────────────────────────────────────────────────────────

export const FORUM_CATEGORIES: string[] = [
  'Uitslag', 'Coalitie', 'Formatie', 'Stemgedrag', 'Partijen', 'Overig',
]

export const REPORT_REASONS: string[] = [
  'Beledigend', 'Spam', 'Misinformatie', 'Haatzaaiend', 'Anders',
]

// ── Partijprogramma ───────────────────────────────────────────────────────────

/** Maximum number of parties that can be compared side by side. */
export const MAX_COMPARE_PARTIES = 4

/** Primary brand colour used for highlights and party cards without a CHES position. */
export const BRAND_COLOR = '#15365F'

// ── CHES position ─────────────────────────────────────────────────────────────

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

// ── CHES topic rows ───────────────────────────────────────────────────────────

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
