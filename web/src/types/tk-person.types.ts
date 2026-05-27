export interface TkCommittee {
  naamNL: string
  afkorting: string | null
  functie: string | null
}

export interface TkNevenfunctie {
  functie: string | null
  werkgever: string | null
  vergoedingSoort: string | null
  van: string | null
  totEnMet: string | null
}

export interface TkPersonProfile {
  persoonId: string
  voornamen: string | null
  achternaam: string | null
  fractielabel: string | null
  committees: TkCommittee[]
  nevenfuncties: TkNevenfunctie[]
}
