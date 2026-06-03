import api from './api'
import type { ChesParty } from '@/types'

let cache: ChesParty[] | null = null

/** Fetch all Dutch parties from the CHES 2024 endpoint (cached in memory). */
export async function getNlChesParties(): Promise<ChesParty[]> {
  if (cache) return cache
  const res = await api.get<ChesParty[]>('/ches/nl-parties')
  cache = res.data
  return cache
}

/**
 * Maps Dutch party names (as they come from our own election API) to their
 * CHES abbreviation. This mirrors the logic in manifestoService.ts but targets
 * the CHES party column, which uses the same standard Dutch abbreviations.
 */
const DUTCH_NAME_TO_CHES: Record<string, string> = {
  // ── TK2023 / TK2025 XML names ──────────────────────────────────────────────
  'vvd':                                                      'VVD',
  'pvv (partij voor de vrijheid)':                            'PVV',
  'groenlinks / partij van de arbeid (pvda)':                 'GL',
  'sp (socialistische partij)':                               'SP',
  'staatkundig gereformeerde partij (sgp)':                   'SGP',
  'cda':                                                      'CDA',
  'bbb':                                                      'BBB',
  'bij1':                                                     'BIJ1',
  'christenunie':                                             'CU',
  'denk':                                                     'DENK',
  'forum voor democratie':                                    'FvD',
  'nieuw sociaal contract':                                   'NSC',
  'nieuw sociaal contract (nsc)':                             'NSC',
  'partij voor de dieren':                                    'PvdD',
  'volt':                                                     'Volt',
  'd66':                                                      'D66',
  'ja21':                                                     'JA21',
  // ── TK2017 / TK2021 XML names (full official names with abbreviation suffix) ─
  'partij van de arbeid (p.v.d.a.)':                          'PvdA',
  'democraten 66 (d66)':                                      'D66',
  'groenlinks':                                               'GL',
  // ── Bare abbreviations (TK2017 used short names in vote files) ────────────
  'sp':                                                       'SP',
  'pvv':                                                      'PVV',
  'sgp':                                                      'SGP',
  'pvda':                                                     'PvdA',
  'cu':                                                       'CU',
  'pvdd':                                                     'PvdD',
  // ── Full Dutch names ────────────────────────────────────────────────────────
  'volkspartij voor vrijheid en democratie':                  'VVD',
  'partij voor de vrijheid':                                  'PVV',
  'groenlinks-pvda':                                          'GL',
  'partij van de arbeid':                                     'PvdA',
  'democraten 66':                                            'D66',
  'christen-democratisch appèl':                              'CDA',
  'christen-democratisch appel':                              'CDA',
  'socialistische partij':                                    'SP',
  'staatkundig gereformeerde partij':                         'SGP',
  'volt nederland':                                           'Volt',
  'boerburgerbeweging':                                       'BBB',
  'boer burger beweging':                                     'BBB',
}

/**
 * Finds the CHES entry for a Dutch party given its name from the election API.
 * Uses a three-step fallback: exact map → contains match → word overlap.
 */
export function findChesByDutchName(
  dutchName: string,
  parties: ChesParty[],
): ChesParty | null {
  const lower = dutchName.toLowerCase().trim()

  // 1. Exact name → abbreviation map
  const mapped = DUTCH_NAME_TO_CHES[lower]
  if (mapped) {
    const found = parties.find(
      (p) => p.partyAbbrev.toLowerCase() === mapped.toLowerCase(),
    )
    if (found) return found
  }

  // 2. One string contains the other (handles abbreviations like "VVD" in full name)
  const containsMatch = parties.find(
    (p) =>
      lower.includes(p.partyAbbrev.toLowerCase()) ||
      lower.includes(p.partyName.toLowerCase()) ||
      p.partyName.toLowerCase().includes(lower),
  )
  if (containsMatch) return containsMatch

  // 3. Word overlap ≥ 2 significant words — stop words excluded to prevent
  //    "Partij voor de Republiek" from matching PVV via shared filler words
  const STOP_WORDS = new Set(['partij', 'voor', 'van', 'den', 'der', 'van', 'het', 'een', 'met', 'uit'])
  const sig = (s: string) =>
    s.split(/\s+/).filter((w) => w.length > 2 && !STOP_WORDS.has(w))
  const nameWords = sig(lower)
  return (
    parties.find((p) => {
      const pWords = sig(p.partyName.toLowerCase())
      return nameWords.length > 0 && pWords.length > 0 &&
        nameWords.filter((w) => pWords.includes(w)).length >= 2
    }) ?? null
  )
}

/** Convert a CHES lrgen score (0–10) to a percentage for use in a left-right bar. */
export function lrgenToPercent(lrgen: number): number {
  return Math.round(Math.min(Math.max((lrgen / 10) * 100, 0), 100))
}
