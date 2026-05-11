<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import LoadingComponent from '@/components/LoadingComponent.vue'

// ── Data ─────────────────────────────────────────────────────────────────────

interface PartyInfo {
  id: string
  name: string
  shortName: string
  color: string
  leader: string
  seats: number
  wikiTitle: string
}

interface TopicStance {
  partyId: string
  summary: string
  position: 'left' | 'centre-left' | 'centre' | 'centre-right' | 'right' | 'neutral'
}

interface Topic {
  id: string
  label: string
  icon: string
  stances: Record<string, TopicStance>
}

const PARTIES: PartyInfo[] = [
  { id: 'pvv',    name: 'Partij voor de Vrijheid',          shortName: 'PVV',      color: '#003082', leader: 'G. Wilders',    seats: 37, wikiTitle: 'Partij_voor_de_Vrijheid' },
  { id: 'glpvda', name: 'GroenLinks-PvdA',                  shortName: 'GL-PvdA',  color: '#73A424', leader: 'F. Timmermans', seats: 25, wikiTitle: 'GroenLinks-PvdA' },
  { id: 'vvd',    name: 'Volkspartij voor Vrijheid en Democratie', shortName: 'VVD', color: '#FF7000', leader: 'D. Yeşilgöz',  seats: 24, wikiTitle: 'Volkspartij_voor_Vrijheid_en_Democratie' },
  { id: 'nsc',    name: 'Nieuw Sociaal Contract',            shortName: 'NSC',      color: '#1A365D', leader: 'P. Omtzigt',    seats: 20, wikiTitle: 'Nieuw_Sociaal_Contract' },
  { id: 'd66',    name: 'Democraten 66',                     shortName: 'D66',      color: '#01A550', leader: 'R. Jetten',     seats: 9,  wikiTitle: 'Democraten_66' },
  { id: 'bbb',    name: 'BoerBurgerBeweging',                shortName: 'BBB',      color: '#97C038', leader: 'C. van der Plas', seats: 7, wikiTitle: 'BoerBurgerBeweging' },
  { id: 'cda',    name: 'Christen-Democratisch Appèl',       shortName: 'CDA',      color: '#007B5F', leader: 'H. Nijboer',    seats: 5,  wikiTitle: 'Christen-Democratisch_Appèl' },
  { id: 'sp',     name: 'Socialistische Partij',             shortName: 'SP',       color: '#EE0000', leader: 'J. Leijten',    seats: 5,  wikiTitle: 'Socialistische_Partij_(Nederland)' },
  { id: 'cu',     name: 'ChristenUnie',                      shortName: 'CU',       color: '#00A3E0', leader: 'M. Bikker',     seats: 3,  wikiTitle: 'ChristenUnie' },
  { id: 'pvdd',   name: 'Partij voor de Dieren',             shortName: 'PvdD',     seats: 3, color: '#006E2E', leader: 'M. Ouwehand', wikiTitle: 'Partij_voor_de_Dieren' },
  { id: 'denk',   name: 'DENK',                              shortName: 'DENK',     color: '#38A3A5', leader: 'F. Azarkan',    seats: 3,  wikiTitle: 'DENK_(politieke_partij)' },
  { id: 'sgp',    name: 'Staatkundig Gereformeerde Partij',  shortName: 'SGP',      color: '#E17000', leader: 'C. van der Staaij', seats: 3, wikiTitle: 'Staatkundig_Gereformeerde_Partij' },
  { id: 'fvd',    name: 'Forum voor Democratie',             shortName: 'FvD',      color: '#8B0000', leader: 'T. Baudet',     seats: 3,  wikiTitle: 'Forum_voor_Democratie' },
  { id: 'volt',   name: 'Volt',                              shortName: 'Volt',     color: '#502379', leader: 'L. Dassen',     seats: 2,  wikiTitle: 'Volt_Nederland' },
  { id: 'ja21',   name: 'JA21',                              shortName: 'JA21',     color: '#001A6B', leader: 'E. van Dijk',   seats: 1,  wikiTitle: 'JA21' },
]

const TOPICS: Topic[] = [
  {
    id: 'wonen',
    label: 'Wonen',
    icon: 'fas fa-house',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'right',        summary: 'Meer woningbouw, prioriteit voor Nederlanders op de woningmarkt. Minder asielzoekers = meer woningen beschikbaar.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Zware inzet op sociale huurwoningen. Strengere regulering van de huursector. 100.000 woningen per jaar bouwen.' },
      vvd:    { partyId: 'vvd',    position: 'centre-right', summary: 'Marktwerking stimuleren, procedures versnellen. Eigen woningbezit bevorderen via lagere overdrachtsbelasting.' },
      nsc:    { partyId: 'nsc',    position: 'centre',       summary: 'Versnelde woningbouw, middeninkomens helpen op de woningmarkt. Aanpak van scheefwonen.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Woningcorporaties meer ruimte geven. Flex- en tijdelijke contracten terugdringen. Bouwen in gemengde wijken.' },
      bbb:    { partyId: 'bbb',    position: 'centre-right', summary: 'Bouwen op het platteland en in dorpen vergemakkelijken. Minder regeldruk voor kleine aannemers.' },
      cda:    { partyId: 'cda',    position: 'centre',       summary: 'Betaalbare koopwoningen voor starters. Beleid gericht op gezinnen. Corporaties moeten meer bouwen.' },
      sp:     { partyId: 'sp',     position: 'left',         summary: 'Woningmarkt onttrekken aan de markt. Huren maximeren, meer sociale huurwoningen, aanpak speculanten.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Sociale huurwoningen voor gezinnen. Wonen als basisrecht verankeren. Tijdelijke huurcontracten beperken.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Bouwen zonder natuur te beschadigen. Leegstand benutten. Speculatie aanpakken met hogere belastingen.' },
      denk:   { partyId: 'denk',   position: 'centre-left',  summary: 'Meer betaalbare huurwoningen in steden. Discriminatie op de woningmarkt hard aanpakken.' },
      sgp:    { partyId: 'sgp',    position: 'centre-right', summary: 'Gezinswoningen prioriteit. Meer grond vrijgeven voor woningbouw. Regelgeving verminderen.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Asielstop om druk op woningmarkt te verminderen. Meer bouwen in de vrije sector.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Europese aanpak van de wooncrisis. Woningcorporaties versterken. Huurregulering uitbreiden.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Vrije markt moet meer ruimte krijgen. Bouwprocedures verkorten. Asielinstroom verminderen.' },
    },
  },
  {
    id: 'klimaat',
    label: 'Klimaat',
    icon: 'fas fa-leaf',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'right',        summary: 'Klimaatwet afschaffen. Geen windmolens op land. Fossiele energie behouden voor energieonafhankelijkheid.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Klimaatneutraal in 2040. Harde CO₂-normen, kolencentrales sluiten, massale investering in duurzame energie.' },
      vvd:    { partyId: 'vvd',    position: 'centre-right', summary: 'Klimaatdoelen halen via technologische innovatie. Kernenergie als optie. Niet ten koste van concurrentiekracht.' },
      nsc:    { partyId: 'nsc',    position: 'centre',       summary: 'Klimaatbeleid eerlijk verdelen. Burgers niet opzadelen met rekening. Kernenergie onderzoeken.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Voorloper op klimaatgebied. Snelle uitfasering van aardgas. Sterk geloof in hernieuwbare energie.' },
      bbb:    { partyId: 'bbb',    position: 'right',        summary: 'Klimaatbeleid mag boeren niet kapotmaken. Kritisch op stikstofnormen. Geen windmolens in agrarisch gebied.' },
      cda:    { partyId: 'cda',    position: 'centre',       summary: 'Klimaatdoelen bereiken via kernenergie en innovatie. Geen abrupte maatregelen voor burgers en boeren.' },
      sp:     { partyId: 'sp',     position: 'centre-left',  summary: 'Vervuiler betaalt. Verduurzaming sociale huurwoningen. Klimaatrechtvaardigheid centraal.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Christelijk rentmeesterschap: goed omgaan met de aarde. Energietransitie eerlijk en sociaal.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Meest radicale klimaatpartij. Vee halveren, vliegverbod, fossiele subsidies direct stoppen.' },
      denk:   { partyId: 'denk',   position: 'centre-left',  summary: 'Klimaatrechtvaardigheid: rijke landen dragen de kosten. Klimaatbeleid mag armen niet treffen.' },
      sgp:    { partyId: 'sgp',    position: 'centre-right', summary: 'Goed rentmeesterschap van de schepping. Realistisch klimaatbeleid, geen overhaaste transitie.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Klimaatverandering is niet bewezen. Energiebeleid terugdraaien. Geen EU klimaatwetgeving.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Ambitieuze Europese klimaataanpak. Emissiehandel versterken. Klimaatneutraal Europa in 2040.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Klimaatbeleid op pauze. Energieprijzen omlaag. Geen windturbines op land, kernenergie in plaats daarvan.' },
    },
  },
  {
    id: 'migratie',
    label: 'Migratie',
    icon: 'fas fa-plane-arrival',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'right',        summary: 'Asielstop, grenzen dicht, massa-immigratie stoppen. Islamitische scholen sluiten. Deportaties versnellen.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Humaan asielbeleid. Vluchtelingen opvangen conform internationale verdragen. Integratie bevorderen.' },
      vvd:    { partyId: 'vvd',    position: 'centre-right', summary: 'Strenge selectie arbeidsmigranten. Asielinstroom beperken. Snellere procedures, snellere uitzettingen.' },
      nsc:    { partyId: 'nsc',    position: 'centre-right', summary: 'Asielketen hervormen, opvang controleerbaar houden. Migratie koppelen aan absorptievermogen samenleving.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Europa-brede aanpak van migratie. Humane opvang, inzetten op legale migratieroutes. Integratie.' },
      bbb:    { partyId: 'bbb',    position: 'centre-right', summary: 'Minder asielinstroom. Arbeidsmigratie koppelen aan behoefte. Opvang dichtbij eigen regio.' },
      cda:    { partyId: 'cda',    position: 'centre-right', summary: 'Beheersbare, ordelijke migratie. Snellere asielopvang en -procedures. Integratie als eis.' },
      sp:     { partyId: 'sp',     position: 'centre-left',  summary: 'Geen uitbuiting van arbeidsmigranten. Humaan asielbeleid. Aanpak oorzaken van vluchtelingenstromen.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Vluchtelingen beschermen is morele plicht. Asielprocedures verbeteren, integratie versterken.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Vluchtelingenconventie respecteren. Mensenrechten boven politieke belangen stellen.' },
      denk:   { partyId: 'denk',   position: 'left',         summary: 'Vluchtelingen welkom, racistische profilering stoppen. Discriminatie bij naturalisatie aanpakken.' },
      sgp:    { partyId: 'sgp',    position: 'right',        summary: 'Asielinstroom fors beperken. Christelijke vluchtelingen bijzondere aandacht geven. Grensbewaking.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Complete asielstop, Schengen opzeggen. Remigratiebeleid invoeren. Geen islamitische immigratie.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Solidariteit met vluchtelingen in EU-verband. Legale migratieroutes openen. Migratiebeleid Europees.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Asielinstroom drastisch beperken. Snelle terugkeer, grenzen controleren. Arbeidsmigratie streng selecteren.' },
    },
  },
  {
    id: 'economie',
    label: 'Economie',
    icon: 'fas fa-chart-line',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'centre',       summary: 'Lagere accijns en energiebelasting. AOW omhoog. Geen bezuinigingen op zorg en sociale zekerheid.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Vermogensbelasting verhogen, multinationals harder aanpakken. Minimumloon fors omhoog. Kortere werkweek.' },
      vvd:    { partyId: 'vvd',    position: 'right',        summary: 'Laag belasting op ondernemen. Flexmarkt behouden. Overheidsuitgaven in toom houden. Innovatie stimuleren.' },
      nsc:    { partyId: 'nsc',    position: 'centre',       summary: 'Eerlijk belastingstelsel hervormen. Middeninkomens verlichten. Overheid transparanter en betrouwbaarder.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Groene economie en innovatie. Belasting verschuiven van arbeid naar vermogen en vervuiling.' },
      bbb:    { partyId: 'bbb',    position: 'centre-right', summary: 'Minder regeldruk voor ondernemers en boeren. Lagere energiebelasting. Eerlijk speelveld voor mkb.' },
      cda:    { partyId: 'cda',    position: 'centre-right', summary: 'Ondernemersklimaat versterken. Familiebedrijven ontzien. Gezonde overheidsfinanciën handhaven.' },
      sp:     { partyId: 'sp',     position: 'left',         summary: 'Nationaliseer nutsbedrijven. Hoge vermogens extra belasten. Topinkomens aftoppen.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Brede welvaart: niet alleen bbp maar ook geluk en samenleven. Deeltijdwerken stimuleren.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Economie in dienst van de natuur. Winstmaximalisatie inperken. Dierenwelzijn meewegen.' },
      denk:   { partyId: 'denk',   position: 'centre-left',  summary: 'Belastingontwijking hard aanpakken. Gelijke kansen op arbeidsmarkt. Minimumloon verhogen.' },
      sgp:    { partyId: 'sgp',    position: 'centre-right', summary: 'Gezonde overheidsfinanciën. Ondernemersvrijheid. Zondagsrust wettelijk verankeren.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Nexit overwegen voor economische vrijheid. EU-regelgeving terugdraaien. Lagere belastingen.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Europese belastingunie. Tech-giganten aanpakken. Europese kapitaalmarktunie versterken.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Lage belastingen, minder overheid. Vrijhandel. Klimaatkosten afwenden van bedrijven.' },
    },
  },
  {
    id: 'onderwijs',
    label: 'Onderwijs',
    icon: 'fas fa-graduation-cap',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'centre',       summary: 'Lerarentekort aanpakken, salarissen omhoog. Islamonderwijs aanpakken. Minder ideologie in klassen.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Kosteloos onderwijs versterken. Lerarentekort oplossen via betere beloning. Kansengelijkheid vergroten.' },
      vvd:    { partyId: 'vvd',    position: 'centre-right', summary: 'Excellentie bevorderen. Doorstroom mbo-hbo-wo verbeteren. Taal en rekenen centraal stellen.' },
      nsc:    { partyId: 'nsc',    position: 'centre',       summary: 'Lerarentekort als topprioriteit. Leraren meer zeggenschap. Basis versterken: lezen, rekenen, burgerschap.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Gelijke kansen in onderwijs. Vroeg schakelonderwijs. Hoger onderwijs toegankelijk houden.' },
      bbb:    { partyId: 'bbb',    position: 'centre-right', summary: 'Regionale schoolcapaciteit behouden. Mbo waarderen als volwaardig onderwijs. Praktijkleren bevorderen.' },
      cda:    { partyId: 'cda',    position: 'centre',       summary: 'Bijzonder onderwijs beschermen. Leraren beter betalen. Normen en waarden in scholen versterken.' },
      sp:     { partyId: 'sp',     position: 'left',         summary: 'Gratis schoolboeken. Kleinere klassen. Leraren salaris omhoog. Twee-talig onderwijs voor iedereen.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Bijzonder onderwijs beschermen. Christelijke waarden in curriculum. Goed leraarschap belonen.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Natuur- en milieueducatie centraal. Gratis kinderopvang. Geen commercialisering van onderwijs.' },
      denk:   { partyId: 'denk',   position: 'centre-left',  summary: 'Gelijke kansen voor alle kinderen. Discriminatie in onderwijs aanpakken. Meertalig onderwijs.' },
      sgp:    { partyId: 'sgp',    position: 'centre-right', summary: 'Bijzonder onderwijs stevig beschermen. Christelijke opvoeding als recht. Klassieke burgerschapsvorming.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Klassiek onderwijs, geen ideologie. Schoolkeuzevrijheid. Ouders meer zeggenschap.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Europees uitwisselingsprogramma uitbreiden. Taalonderwijs verbeteren. Digitale vaardigheden prioriteit.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Prestatienorm terug, minder sociale promotie. Schoolkeuzevrijheid. Academische vrijheid beschermen.' },
    },
  },
  {
    id: 'zorg',
    label: 'Gezondheidszorg',
    icon: 'fas fa-heart-pulse',
    stances: {
      pvv:    { partyId: 'pvv',    position: 'centre',       summary: 'Eigen risico afschaffen. Meer geld naar zorg. Zorgverleners beter belonen.' },
      glpvda: { partyId: 'glpvda', position: 'left',         summary: 'Eigen risico afschaffen. Marktwerking in zorg terugdringen. GGZ wachtlijsten aanpakken.' },
      vvd:    { partyId: 'vvd',    position: 'centre-right', summary: 'Zorgstelsel efficiënter maken. Innovatie in zorg stimuleren. Eigen verantwoordelijkheid benadrukken.' },
      nsc:    { partyId: 'nsc',    position: 'centre',       summary: 'Eigen risico verlagen. Zorgfraude aanpakken. Huisartsenzorg versterken als basis van het stelsel.' },
      d66:    { partyId: 'd66',    position: 'centre-left',  summary: 'Recht op zelfbeschikking. Euthanasiewet verruimen. Mentale gezondheid op gelijke voet met lichamelijke.' },
      bbb:    { partyId: 'bbb',    position: 'centre',       summary: 'Zorg op het platteland behouden. Kleine ziekenhuizen beschermen. Huisartsenpraktijken in dorpen steunen.' },
      cda:    { partyId: 'cda',    position: 'centre',       summary: 'Solidair zorgstelsel bewaken. Mantelzorgers meer ondersteunen. GGZ wachtlijsten aanpakken.' },
      sp:     { partyId: 'sp',     position: 'left',         summary: 'Zorg van de markt afhalen. Winst in zorg verbieden. Eigen risico afschaffen. Meer personeel, beter betaald.' },
      cu:     { partyId: 'cu',     position: 'centre',       summary: 'Zorg als roeping, niet als markt. Palliatieve zorg versterken. Euthanasiewet niet verruimen.' },
      pvdd:   { partyId: 'pvdd',   position: 'left',         summary: 'Gezondheid verbinden aan voedselsysteem. Antibioticagebruik bij dieren sterk verminderen.' },
      denk:   { partyId: 'denk',   position: 'centre-left',  summary: 'Gezondheidsverschillen tussen bevolkingsgroepen aanpakken. Toegankelijke zorg voor iedereen.' },
      sgp:    { partyId: 'sgp',    position: 'centre-right', summary: 'Zorgethiek: geen euthanasie verruimen. Mantelzorg fiscaal ondersteunen. Kleine ziekenhuizen behouden.' },
      fvd:    { partyId: 'fvd',    position: 'right',        summary: 'Geen verplichte vaccinaties. Covid-beleid evalueren. Zorgstelsel dereguleren.' },
      volt:   { partyId: 'volt',   position: 'centre-left',  summary: 'Europese gezondheidsunie. Medicijntekorten aanpakken. Grensoverschrijdende zorg verbeteren.' },
      ja21:   { partyId: 'ja21',   position: 'right',        summary: 'Zorgstelsel efficiënter. Eigen risico behouden. Meer marktwerking in zorg toelaten.' },
    },
  },
]

const positionLabels: Record<string, { label: string; bg: string; text: string }> = {
  left:          { label: 'Links',           bg: 'bg-red-100',    text: 'text-red-700' },
  'centre-left': { label: 'Centrum-links',   bg: 'bg-orange-100', text: 'text-orange-700' },
  centre:        { label: 'Centrum',         bg: 'bg-gray-100',   text: 'text-gray-600' },
  'centre-right':{ label: 'Centrum-rechts',  bg: 'bg-blue-100',   text: 'text-blue-700' },
  right:         { label: 'Rechts',          bg: 'bg-indigo-100', text: 'text-indigo-700' },
  neutral:       { label: 'Neutraal',        bg: 'bg-gray-100',   text: 'text-gray-500' },
}

// ── State ─────────────────────────────────────────────────────────────────────

const selectedIds = ref<string[]>(['pvv', 'glpvda', 'vvd', 'nsc'])
const MAX_PARTIES = 4
const wikiExtracts = ref<Record<string, string>>({})
const loadingWiki = ref<Record<string, boolean>>({})

// ── Computed ──────────────────────────────────────────────────────────────────

const selectedParties = computed(() =>
  PARTIES.filter((p) => selectedIds.value.includes(p.id)),
)

// ── Wiki API ──────────────────────────────────────────────────────────────────

async function fetchWikiExtract(party: PartyInfo) {
  if (wikiExtracts.value[party.id] || loadingWiki.value[party.id]) return
  loadingWiki.value = { ...loadingWiki.value, [party.id]: true }
  try {
    const url = `https://nl.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(party.wikiTitle)}`
    const res = await fetch(url)
    if (!res.ok) return
    const data = await res.json()
    if (data.extract) {
      const extract: string = data.extract
      wikiExtracts.value = {
        ...wikiExtracts.value,
        [party.id]: extract.length > 220 ? extract.slice(0, 220).trimEnd() + '…' : extract,
      }
    }
  } catch {
    // non-critical
  } finally {
    const next = { ...loadingWiki.value }
    delete next[party.id]
    loadingWiki.value = next
  }
}

watch(
  selectedParties,
  (parties) => { parties.forEach(fetchWikiExtract) },
  { immediate: true },
)

// ── Methods ───────────────────────────────────────────────────────────────────

function toggleParty(id: string) {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter((x) => x !== id)
  } else if (selectedIds.value.length < MAX_PARTIES) {
    selectedIds.value = [...selectedIds.value, id]
  }
}
</script>

<template>
  <!-- Header -->
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold m-0">Partijprogramma Vergelijker</h1>
      <p class="text-white/60 mt-2 text-base m-0">
        Vergelijk de standpunten van maximaal {{ MAX_PARTIES }} partijen op zes thema's.
      </p>
    </div>
  </div>

  <!-- Party picker -->
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-4">
    <div class="max-w-6xl mx-auto">
      <p class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">
        Selecteer partijen ({{ selectedIds.length }}/{{ MAX_PARTIES }})
      </p>
      <div class="flex flex-wrap gap-2">
        <button
          v-for="party in PARTIES"
          :key="party.id"
          @click="toggleParty(party.id)"
          class="flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold border-2 transition-all"
          :class="selectedIds.includes(party.id)
            ? 'text-white border-transparent'
            : 'bg-white text-gray-500 border-gray-200 hover:border-gray-400'"
          :style="selectedIds.includes(party.id) ? { backgroundColor: party.color, borderColor: party.color } : {}"
          :disabled="!selectedIds.includes(party.id) && selectedIds.length >= MAX_PARTIES"
        >
          <i class="fas fa-check text-[10px]" :class="selectedIds.includes(party.id) ? 'opacity-100' : 'opacity-0'" />
          {{ party.shortName }}
          <span class="opacity-70">({{ party.seats }})</span>
        </button>
      </div>
    </div>
  </div>

  <div v-if="selectedIds.length === 0" class="flex items-center justify-center py-24 text-gray-400 text-sm">
    Selecteer minimaal één partij om te vergelijken.
  </div>

  <div v-else class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-8">

    <!-- Party header cards -->
    <div class="grid gap-4" :style="{ gridTemplateColumns: `repeat(${selectedParties.length}, minmax(0, 1fr))` }">
      <div
        v-for="party in selectedParties"
        :key="party.id"
        class="rounded-2xl p-5 text-white flex flex-col gap-2"
        :style="{ backgroundColor: party.color }"
      >
        <div class="flex items-start justify-between gap-2">
          <div>
            <p class="text-xs font-semibold opacity-70 uppercase tracking-wider">{{ party.seats }} zetels</p>
            <h2 class="text-lg font-bold leading-tight">{{ party.shortName }}</h2>
            <p class="text-xs opacity-70">{{ party.leader }}</p>
          </div>
          <button
            @click="toggleParty(party.id)"
            class="w-6 h-6 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center text-xs transition-colors shrink-0"
            title="Verwijder partij"
          >
            <i class="fas fa-times" />
          </button>
        </div>
        <div class="mt-1 min-h-[60px]">
          <LoadingComponent v-if="loadingWiki[party.id]" size="sm" message="" />
          <p v-else-if="wikiExtracts[party.id]" class="text-xs opacity-80 leading-relaxed">
            {{ wikiExtracts[party.id] }}
          </p>
          <p v-else class="text-xs opacity-50 italic">Geen Wikipedia-samenvatting beschikbaar.</p>
        </div>
        <a
          :href="`https://nl.wikipedia.org/wiki/${party.wikiTitle}`"
          target="_blank"
          rel="noopener noreferrer"
          class="text-xs underline opacity-60 hover:opacity-100 mt-auto"
        >
          Lees meer op Wikipedia →
        </a>
      </div>
    </div>

    <!-- Comparison table per topic -->
    <div
      v-for="topic in TOPICS"
      :key="topic.id"
      class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden"
    >
      <div class="px-6 py-4 border-b border-gray-100 flex items-center gap-3">
        <div class="w-9 h-9 rounded-xl bg-[#15365F]/10 flex items-center justify-center">
          <i :class="[topic.icon, 'text-[#15365F] text-sm']" />
        </div>
        <h3 class="text-sm font-bold text-gray-800 uppercase tracking-wider">{{ topic.label }}</h3>
      </div>

      <div class="grid divide-x divide-gray-100" :style="{ gridTemplateColumns: `repeat(${selectedParties.length}, minmax(0, 1fr))` }">
        <div
          v-for="party in selectedParties"
          :key="party.id"
          class="p-5 flex flex-col gap-3"
        >
          <span
            v-if="topic.stances[party.id]"
            class="self-start text-[10px] font-bold px-2 py-0.5 rounded-full"
            :class="[positionLabels[topic.stances[party.id].position]?.bg, positionLabels[topic.stances[party.id].position]?.text]"
          >
            {{ positionLabels[topic.stances[party.id].position]?.label }}
          </span>
          <p v-if="topic.stances[party.id]" class="text-sm text-gray-700 leading-relaxed">
            {{ topic.stances[party.id].summary }}
          </p>
          <p v-else class="text-sm text-gray-400 italic">Geen standpunt beschikbaar.</p>
          <div class="h-0.5 w-8 rounded-full mt-auto" :style="{ backgroundColor: party.color }" />
        </div>
      </div>
    </div>

    <p class="text-xs text-gray-400 text-center pb-4">
      Standpunten gebaseerd op partijprogramma's TK2023. Wikipedia-samenvattingen worden live opgehaald via de Wikipedia REST API.
    </p>
  </div>
</template>
