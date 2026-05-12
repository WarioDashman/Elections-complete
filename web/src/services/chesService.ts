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
  // Exact XML names (RegisteredName from Kiesraad EML files)
  'vvd':                                                      'VVD',
  'pvv (partij voor de vrijheid)':                            'PVV',
  'groenlinks / partij van de arbeid (pvda)':                 'GL',
  'sp (socialistische partij)':                               'SP',
  'staatkundig gereformeerde partij (sgp)':                   'SGP',
  'cda':                                                      'CDA',
  'bbb':                                                      'BBB',
  'bij1':                                                     'BIJ1',
  // Full Dutch names (as may appear in other data sources)
  'volkspartij voor vrijheid en democratie':                  'VVD',
  'partij voor de vrijheid':                                  'PVV',
  // CHES 2024 has GL and PvdA as separate entries; GL-PvdA maps to GL (GroenLinks)
  'groenlinks-pvda':                                          'GL',
  'groenlinks':                                               'GL',
  'partij van de arbeid':                                     'PvdA',
  'democraten 66':                                            'D66',
  'd66':                                                      'D66',
  'christen-democratisch appèl':                              'CDA',
  'christen-democratisch appel':                              'CDA',
  'socialistische partij':                                    'SP',
  'christenunie':                                             'CU',
  'partij voor de dieren':                                    'PvdD',
  'staatkundig gereformeerde partij':                         'SGP',
  'forum voor democratie':                                    'FvD',
  'denk':                                                     'DENK',
  'volt nederland':                                           'Volt',
  'volt':                                                     'Volt',
  'ja21':                                                     'JA21',
  'boerburgerbeweging':                                       'BBB',
  'boer burger beweging':                                     'BBB',
  'nieuw sociaal contract':                                   'NSC',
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

  // 3. Word overlap ≥ 2 significant words
  const nameWords = lower.split(/\s+/).filter((w) => w.length > 2)
  return (
    parties.find((p) => {
      const pWords = p.partyName.toLowerCase().split(/\s+/).filter((w) => w.length > 2)
      return nameWords.filter((w) => pWords.includes(w)).length >= 2
    }) ?? null
  )
}

/** Convert a CHES lrgen score (0–10) to a percentage for use in a left-right bar. */
export function lrgenToPercent(lrgen: number): number {
  return Math.round(Math.min(Math.max((lrgen / 10) * 100, 0), 100))
}
