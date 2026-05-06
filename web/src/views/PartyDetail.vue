<script setup lang="ts">
import { computed, ref, watch } from 'vue'

import { getCandidatesByParty } from '@/services/candidateService'
import { getParty } from '@/services/partyService'
import CandidatesTable from '@/components/Election/CandidatesTable.vue'
import PartyLogo from '@/components/Election/PartyLogo.vue'

type Candidate = {
  id: number
  listPosition: number
  firstName?: string
  lastName?: string
  elected?: boolean
  ranking?: number
  nationalVotes?: number
  result2023?: number
  result2021?: number
}

type BackendParty = {
  id: string
  elected?: boolean
  candidates?: Candidate[]
}

type PartyProfile = {
  name: string
  logoUrl: string
  baseDetails: string
  history: string
  positions: string
  websiteUrl: string
}

const props = defineProps<{ id: string }>()
const electionId = 'TK2023'

const PARTY_ALIASES: Record<string, string> = {
  d66: 'D66',
  vvd: 'VVD',
  groenlinks: 'GroenLinks',
  groenlinkspvda: 'GroenLinksPvdA',
  cda: 'CDA',
  bbb: 'BBB',
  bij1: 'BIJ1',
  bvnl: 'BVNL',
  denk: 'DENK',
  fvd: 'FvD',
  ja21: 'JA21',
  lp: 'LP',
  nsc: 'NSC',
  piratenpartij: 'PiratenPartij',
  pvda: 'PVDA',
  pvdd: 'PvDD',
  pvv: 'PVV',
  sgp: 'SGP',
  sp: 'SP',
  volt: 'Volt',
  christenunie: 'ChristenUnie',
  '50plus': '50PLUS',
}

const PARTY_PROFILES: Record<string, PartyProfile> = {
  '50PLUS': {
    name: '50PLUS',
    logoUrl: '/50PLUS.png',
    baseDetails:
      '50PLUS is een partij die speciaal gericht is op de belangen van ouderen en senioren in Nederland.',
    history:
      '50PLUS werd opgericht in 2010 en zet zich in voor betere pensioenregelingen, betaalbare zorg en meer aandacht voor ouderenzorg.',
    positions:
      'Speerpunten zijn AOW-verhoging, betaalbare premies voor zorgverzekeringen, betere ouderenzorg en het behoud van seniorenvoorzieningen.',
    websiteUrl: 'https://50plus.nl',
  },
  BBB: {
    name: 'BBB',
    logoUrl: '/BBB.png',
    baseDetails:
      'Boer Burger Beweging vertegenwoordigt de belangen van boeren, ondernemers en plattelanders.',
    history:
      'BBB ontstond uit het stikstofprotest van boeren en kwam als nieuwe politieke kracht naar voren die zich verzet tegen centraal gestuurde regelgeving.',
    positions:
      'Speerpunten zijn meer vrijheid voor boeren en ondernemers, minder regeldruk, decentralisatie van beleid en waardering voor plattelandscultuur.',
    websiteUrl: 'https://boerburgerbeweging.nl',
  },
  BIJ1: {
    name: 'BIJ1',
    logoUrl: '/BIJ1.png',
    baseDetails:
      'BIJ1 is een radicaal-linkse partij die strijdt tegen ongelijkheid, racisme en kapitalisme.',
    history:
      'BIJ1 werd opgericht in 2016 en zet zich in voor een meer gelijke samenleving, emancipatie van gemarginaliseerde groepen en systemische verandering.',
    positions:
      'Speerpunten zijn klimaatjustice, antiracisme, LGBTQ+ rechten, betaalbare huisvesting en afschaffing van ongelijkheid.',
    websiteUrl: 'https://bij1.org',
  },
  BVNL: {
    name: 'BVNL',
    logoUrl: '/BVNL.png',
    baseDetails:
      'Belang Van Nederland is een nationalistische partij met focus op Nederlandse soevereiniteit en nationale belangen.',
    history:
      'BVNL werd opgericht in 2020 en presenteert zichzelf als alternatief tegen wat zij zien als verlies van Nederlandse identiteit en autonomie.',
    positions:
      'Speerpunten zijn Nederlandse onafhankelijkheid, verzet tegen migratie, traditionele waarden en kritiek op supranationale organisaties.',
    websiteUrl: 'https://belangvannederland.nl',
  },
  CDA: {
    name: 'CDA',
    logoUrl: '/CDA.png',
    baseDetails:
      'Het CDA is een christen-democratische partij die uitgaat van christelijke waarden en sociale markteconomie.',
    history:
      'Het CDA ontstond in 1977 uit een fusie en is een traditionele regeringspartij met sterke wortels in het christendom.',
    positions:
      'Speerpunten zijn behoud van christelijke waarden, sociale rechtvaardigheid, sterke samenleving en gematigde economisch beleid.',
    websiteUrl: 'https://cda.nl',
  },
  ChristenUnie: {
    name: 'ChristenUnie',
    logoUrl: '/ChristenUnie.png',
    baseDetails:
      'ChristenUnie is een gereformeerd-protestantse partij met nadruk op christelijke beginselen in het beleid.',
    history:
      'ChristenUnie ontstond in 2001 uit een fusie en vertegenwoordigt gereformeerde en evangelische kiezers met conservatieve waarden.',
    positions:
      'Speerpunten zijn behoud van christelijke zedenmaat, gezinsbescherming, minder commercialisering en respect voor het geweten.',
    websiteUrl: 'https://christenunie.nl',
  },
  D66: {
    name: 'D66',
    logoUrl: '/D66.png',
    baseDetails:
      'Democraten 66 is een progressieve partij die nadruk legt op onderwijs, democratische vernieuwing en gelijke kansen.',
    history:
      'D66 werd opgericht in 1966 en groeide uit tot een partij die zichzelf presenteert als sociaal-liberaal en hervormingsgericht.',
    positions:
      'Belangrijke speerpunten zijn onderwijs, klimaatbeleid, meer zeggenschap voor burgers en het versterken van de rechtsstaat.',
    websiteUrl: 'https://d66.nl',
  },
  DENK: {
    name: 'DENK',
    logoUrl: '/DENK.png',
    baseDetails:
      'DENK is een partij die zich inzet voor gelijke rechten en tegen discriminatie van migranten en hun nakomelingen.',
    history:
      'DENK werd opgericht in 2014 en ontstond uit onvrede over hoe migranten in Nederlandse media en politiek werden behandeld.',
    positions:
      'Speerpunten zijn gelijke behandeling van alle burgers, integratie met respect voor achtergrond, bestrijding van discriminatie en gelijk onderwijs.',
    websiteUrl: 'https://denk.nl',
  },
  FvD: {
    name: 'Forum voor Democratie',
    logoUrl: '/FvD.png',
    baseDetails:
      'Forum voor Democratie is een rechtspopulistische partij met nadruk op soevereiniteit, kritiek op de EU en migratie.',
    history:
      'FvD werd opgericht in 2016 en groeide snel uit tot een belangrijke politieke speler door kritiek op Europa en migratie.',
    positions:
      'Speerpunten zijn uitstapping uit de EU, immigratiestop, behoud van Nederlandse identiteit en direct democratische elementen.',
    websiteUrl: 'https://forumvoordemocratie.nl',
  },
  GroenLinks: {
    name: 'GroenLinks',
    logoUrl: '/Groenlinks.png',
    baseDetails: 'GroenLinks legt de nadruk op duurzaamheid, solidariteit en sociale gelijkheid.',
    history:
      'De partij ontstond in 1989 uit een fusie van meerdere linkse partijen en groeide uit tot een groene progressieve speler.',
    positions:
      'Belangrijke onderwerpen zijn klimaat, bestaanszekerheid, betaalbare woningen en eerlijke kansen voor iedereen.',
    websiteUrl: 'https://groenlinks.nl',
  },
  JA21: {
    name: 'JA21',
    logoUrl: '/JA21.png',
    baseDetails:
      'Juist Afstand 2021 is een conservatief-liberale partij die zich verzet tegen linkse progressivisme en bureaucratie.',
    history:
      'JA21 werd opgericht in 2020 en positioneert zich als tegengewicht tegen linkse dominantie en overregulering.',
    positions:
      'Speerpunten zijn meer zakelijkheid in beleid, minder regeldruk, handhaving van ordening en klassieke liberale waarden.',
    websiteUrl: 'https://ja21.nl',
  },
  LP: {
    name: 'Libertaire Partij',
    logoUrl: '/LP.png',
    baseDetails:
      'De Libertaire Partij strijdt voor maximale vrijheid van het individu en minimale overheidsinterventie.',
    history:
      'De Libertaire Partij vertegenwoordigt zuiver libertarische beginselen van individuele vrijheid en minimale staat.',
    positions:
      'Speerpunten zijn vrijheid van meningsuiting, drugsbeleid, afschaffing van onnodig regeldruk en decriminalisering van persoonlijke keuzes.',
    websiteUrl: 'https://libertairedaggers.nl',
  },
  NSC: {
    name: 'Nieuw Sociaal Contract',
    logoUrl: '/NSC.jpg',
    baseDetails:
      'NSC is een christelijk-conservatieve partij met aandacht voor normen en waarden, werkgelegenheid en voorkomen van armoede.',
    history:
      'NSC werd opgericht in 2023 door Pieter Omtzigt en presenteert zich als partij voor hardwerkende Nederlanders met aandacht voor gemeenschap.',
    positions:
      'Speerpunten zijn werkgelegenheid, minder laaggeschoolde immigratie, voorkomen van criminaliteit en sterke gemeenschapen.',
    websiteUrl: 'https://nieuwsociaalcontract.nl',
  },
  PiratenPartij: {
    name: 'Piratpartij',
    logoUrl: '/PiratenPartij.png',
    baseDetails:
      'De Piratpartij zet zich in voor internetvrijheid, privacy, open data en transparantie van overheid en bedrijven.',
    history:
      'De Piratpartij ontstond internationaal uit bezorgdheid over controle en kwam naar Nederland als vertegenwoordiger van digitale vrijheid.',
    positions:
      'Speerpunten zijn privacybescherming, vrij internet, open source, transparantie en maatregelen tegen surveillance.',
    websiteUrl: 'https://piratpartij.nl',
  },
  PVDA: {
    name: 'PvdA',
    logoUrl: '/PVDA.png',
    baseDetails:
      'De Partij van de Arbeid is een sociaal-democratische partij met focus op werkgelegenheid, sociale rechtvaardigheid en gelijkheid.',
    history:
      'De PvdA is een van de oudste politieke partijen in Nederland, opgericht in 1946, met sterke arbeidersbeweging-wortels.',
    positions:
      'Speerpunten zijn volledige werkgelegenheid, sterke sociale zekerheid, progressieve belastingen en democratische participatie.',
    websiteUrl: 'https://pvda.nl',
  },
  PvDD: {
    name: 'PvdD',
    logoUrl: '/PvDD.png',
    baseDetails:
      'De Partij voor de Dieren zet zich in voor dierenwelzijn, een duurzame voedselproductie en het belang van dieren in politiek.',
    history:
      'PvdD werd opgericht in 2002 als eerste partij volledig gericht op dierenwelzijn en duurzaamheid vanuit dierenperspectief.',
    positions:
      'Speerpunten zijn dierenleed voorkomen, circulaire economie, veganisme, natuur- en biodiversiteitsbescherming.',
    websiteUrl: 'https://partijvoordedieren.nl',
  },
  PVV: {
    name: 'PVV',
    logoUrl: '/PVV.png',
    baseDetails:
      'De Partij voor de Vrijheid is een rechtspopulistische partij met kritisch standpunt over immigratie en Islam.',
    history:
      'PVV werd opgericht in 2006 door Geert Wilders en groeide uit tot een van de grootste partijen in het Nederlandse parlement.',
    positions:
      'Speerpunten zijn immigratiebeperkingen, kritiek op Islam en multiculturalisme, Nederlandse identiteit en voordelen voor Nederlanders.',
    websiteUrl: 'https://www.pvv.nl',
  },
  SGP: {
    name: 'SGP',
    logoUrl: '/SGP.png',
    baseDetails:
      'De Staatkundig Gereformeerde Partij is een calvinistische partij met traditionele christelijke waarden en behoudende politiek.',
    history:
      'SGP werd opgericht in 1918 en is een van de oudste partijen in Nederland met sterke gereformeerde zuil-wortels.',
    positions:
      'Speerpunten zijn christelijke erfenis, gezinsbescherming, voorkomen van zedelijke afkalking en voorzichtige belastingpolitiek.',
    websiteUrl: 'https://sgp.nl',
  },
  SP: {
    name: 'SP',
    logoUrl: '/SP.webp',
    baseDetails:
      'De Socialistische Partij is een links-radicale partij met focus op klassestrijd, arbeidersrechten en tegen kapitalisme.',
    history:
      'SP werd opgericht in 1971 en groeide uit tot een belangrijke linkse oppositiepartij met aandacht voor arbeiders en lagere inkomens.',
    positions:
      'Speerpunten zijn sterke sociale zekerheid, werkgelegenheid, tegen werkgevernaardigheid, progressieve belastingen en anti-militarisme.',
    websiteUrl: 'https://sp.nl',
  },
  Volt: {
    name: 'Volt',
    logoUrl: '/Volt.png',
    baseDetails:
      'Volt is een pro-Europese partij die zich inzet voor Europese federatie, voorkomen van politieke fragmentatie en progressief beleid.',
    history:
      'Volt ontstond internationaal in 2017 als pro-Europese, pro-innovatie beweging en kwam naar Nederland als unificerende politieke kracht.',
    positions:
      'Speerpunten zijn Europese samenwerking, sterke EU-federatie, progressief beleid, digitale innovatie en klimaatactie.',
    websiteUrl: 'https://www.voltnederland.org',
  },
  VVD: {
    name: 'VVD',
    logoUrl: '/VVD.jpg',
    baseDetails:
      'De VVD profileert zich als liberale partij met nadruk op economie, ondernemerschap en veiligheid.',
    history:
      'De partij bestaat sinds 1948 en is jarenlang een belangrijke regeringspartij geweest binnen de Nederlandse politiek.',
    positions:
      'Speerpunten zijn belastingverlaging, meer ruimte voor bedrijven, strengere veiligheid en een beperkte overheid.',
    websiteUrl: 'https://www.vvd.nl',
  },
}

const party = ref<BackendParty | null>(null)
const candidates = ref<Candidate[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

const resolvedPartyId = computed(() => {
  const rawId = props.id?.trim() ?? ''
  return PARTY_ALIASES[rawId.toLowerCase()] ?? rawId
})

const profile = computed<PartyProfile>(() => {
  return (
    PARTY_PROFILES[resolvedPartyId.value] ?? {
      name: resolvedPartyId.value || 'Onbekende partij',
      logoUrl: '/favicon.ico',
      baseDetails: 'Er is nog geen partijomschrijving beschikbaar voor deze partij.',
      history: 'Voeg partijhistorie toe zodra deze gegevens beschikbaar zijn.',
      positions: 'Voeg partijstandpunten toe zodra deze gegevens beschikbaar zijn.',
      websiteUrl: 'https://www.kiesraad.nl',
    }
  )
})

const visibleCandidates = computed(() => {
  return [...candidates.value].sort((a, b) => {
    const aRanking = a.ranking ?? Number.MAX_SAFE_INTEGER
    const bRanking = b.ranking ?? Number.MAX_SAFE_INTEGER

    if (aRanking !== bRanking) {
      return aRanking - bRanking
    }

    return (a.listPosition ?? 0) - (b.listPosition ?? 0)
  })
})



async function loadParty() {
  loading.value = true
  error.value = null

  try {
    // Load 2023 data
    const [partyResponse, candidateResponse] = await Promise.all([
      getParty(electionId, resolvedPartyId.value),
      getCandidatesByParty(electionId, resolvedPartyId.value),
    ])

    party.value = partyResponse as BackendParty
    const candidates2023 = Array.isArray((partyResponse as BackendParty)?.candidates)
      ? ((partyResponse as BackendParty).candidates ?? [])
      : (candidateResponse as Candidate[])

    // Load 2021 data
    let candidates2021: Candidate[] = []
    try {
      const candidates2021Response = await getCandidatesByParty('TK2021', resolvedPartyId.value)
      candidates2021 = Array.isArray(candidates2021Response) ? candidates2021Response : []
    } catch (err2021) {
      console.warn('Could not load 2021 candidates:', err2021)
      // Continue with just 2023 data
    }

    // Merge 2023 and 2021 data by matching candidates
    const mergedCandidates = candidates2023.map((cand2023) => {
      const match2021 = candidates2021.find(
        (cand2021) =>
          (cand2021.firstName === cand2023.firstName && cand2021.lastName === cand2023.lastName) ||
          cand2021.listPosition === cand2023.listPosition,
      )

      return {
        ...cand2023,
        result2023: cand2023.nationalVotes,
        result2021: match2021?.nationalVotes,
      }
    })

    candidates.value = mergedCandidates
  } catch (err) {
    const errorMsg = err instanceof Error ? err.message : String(err)
    console.error('Failed to load party detail:', err)
    console.error('Error details:', errorMsg)
    console.error('Party ID being requested:', resolvedPartyId.value)
    console.error('Election ID:', electionId)
    error.value = `Kon partijdetails niet laden. Probeer het later nogmaals`
    party.value = null
    candidates.value = []
  } finally {
    loading.value = false
  }
}

watch(resolvedPartyId, loadParty, { immediate: true })

const electedText = computed(() => {
  if (party.value?.elected === undefined || party.value?.elected === null) {
    return 'Resultaat nog niet beschikbaar'
  }

  return party.value.elected ? 'Gekozen' : 'Niet gekozen'
})
</script>

<template>


  <main class="page">
    <section class="hero">
      <aside class="partyAside">
        <PartyLogo :name="profile.name" :logo-url="profile.logoUrl">
          <div class="partyNameSmall">{{ profile.name }}</div>
          <div class="status">{{ electedText }}</div>
        </PartyLogo>
      </aside>

      <section class="detailsCard">
        <h1 class="title">{{ profile.name }}</h1>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Basisinformatie</h2>
          <p>{{ profile.baseDetails }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Geschiedenis</h2>
          <p>{{ profile.history }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Standpunten</h2>
          <p>{{ profile.positions }}</p>
        </div>

        <div class="sectionBlock">
          <h2 class="sectionTitle">Website</h2>
          <a :href="profile.websiteUrl" target="_blank" rel="noreferrer">{{
            profile.websiteUrl
          }}</a>
        </div>
      </section>
    </section>

    <CandidatesTable :candidates="visibleCandidates" :loading="loading" :error="error" />
  </main>


</template>

<style scoped>
.page {
  padding: 32px 48px 48px;
  color: #111827;
}

.hero {
  display: grid;
  grid-template-columns: minmax(220px, 320px) 1fr;
  gap: 32px;
  align-items: start;
}

.partyCard,
.detailsCard,
.candidatesCard {
  border: 1px solid #c7cbd1;
  background: #f6f7f9;
  color: #111827;
}

.partyCard {
  padding: 18px;
}

.logoWrap {
  aspect-ratio: 1 / 1;
  min-height: 140px;
  display: grid;
  place-items: center;
  background: #fff;
}

.logo {
  max-width: 72%;
  max-height: 72%;
  object-fit: contain;
}

.partyNameSmall {
  margin-top: 12px;
  text-align: center;
  font-weight: 700;
}

.status {
  margin-top: 4px;
  text-align: center;
  color: #4b5563;
  font-size: 0.95rem;
}

.detailsCard {
  padding: 22px 24px;
}

.title {
  margin: 0 0 18px;
  font-size: 40px;
  font-weight: 600;
}

.sectionBlock + .sectionBlock {
  margin-top: 18px;
}

.sectionTitle {
  margin: 0 0 6px;
  font-size: 18px;
}

.sectionBlock p,
.sectionBlock a {
  font-size: 16px;
  line-height: 1.5;
}

.candidatesCard {
  margin-top: 32px;
  padding: 20px 24px 24px;
}

.headerRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.h2 {
  margin: 0;
  font-size: 22px;
}

.hint {
  color: #6b7280;
  font-size: 0.95rem;
}

.errorBox {
  margin: 0 0 14px;
  padding: 10px 12px;
  border-left: 4px solid #f59e0b;
  background: #fff7ed;
  color: #9a3412;
}

.table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  text-align: left;
  padding: 12px 10px;
  border-bottom: 1px solid #dde1e7;
}

.votesCell {
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.candidateName {
  font-weight: 600;
}

.candidateMeta {
  margin-top: 2px;
  color: #6b7280;
  font-size: 0.9rem;
}

.note {
  margin: 14px 0 0;
  color: #6b7280;
  font-size: 0.95rem;
}

.empty {
  color: #5b6472;
}

@media (max-width: 900px) {
  .page {
    padding: 24px 16px 40px;
  }

  .hero {
    grid-template-columns: 1fr;
  }

  .title {
    font-size: 32px;
  }
}
</style>
