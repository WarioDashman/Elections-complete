<script setup lang="ts">
import { computed, ref, watch } from 'vue'

interface TimelineEvent {
  year: number
  title: string
  description: string
  type: 'founding' | 'election' | 'leadership' | 'coalition' | 'milestone' | 'split'
}

interface PartyTimeline {
  wikiTitle: string
  events: TimelineEvent[]
}

const TIMELINES: Record<string, PartyTimeline> = {
  'partij voor de vrijheid': {
    wikiTitle: 'Partij_voor_de_Vrijheid',
    events: [
      { year: 2006, type: 'founding',  title: 'Oprichting PVV', description: 'Geert Wilders richt de Partij voor de Vrijheid op na zijn vertrek uit de VVD. Bij de eerste deelname behaalt de partij meteen 9 zetels.' },
      { year: 2010, type: 'election',  title: '24 zetels – gedoogakkoord', description: 'De PVV behaalt 24 zetels en steunt het minderheidskabinet Rutte I via een gedoogakkoord.' },
      { year: 2012, type: 'coalition', title: 'Kabinetscrisis', description: 'De PVV trekt de steun aan het kabinet in na onenigheid over bezuinigingen. Vervroegde verkiezingen volgen.' },
      { year: 2017, type: 'election',  title: '20 zetels – grootste oppositiepartij', description: 'Met 20 zetels wordt de PVV de tweede partij van Nederland.' },
      { year: 2023, type: 'milestone', title: 'Historische overwinning: 37 zetels', description: 'Bij de vervroegde verkiezingen van november 2023 wint de PVV meer dan ooit: 37 zetels. Grootste partij van Nederland.' },
      { year: 2024, type: 'coalition', title: 'Formatie kabinet-Schoof', description: 'Na een lange formatie treedt het kabinet-Schoof aan, met de PVV als grootste coalitiepartner.' },
    ],
  },
  'groenlinks-pvda': {
    wikiTitle: 'GroenLinks-PvdA',
    events: [
      { year: 1946, type: 'founding',  title: 'PvdA opgericht', description: 'De Partij van de Arbeid wordt opgericht als fusie van SDAP, VDB en CDU.' },
      { year: 1989, type: 'founding',  title: 'GroenLinks opgericht', description: 'GroenLinks ontstaat uit een fusie van PSP, PPR, CPN en EVP.' },
      { year: 1994, type: 'coalition', title: 'Paars I: PvdA in het kabinet', description: 'PvdA vormt samen met VVD en D66 het eerste paarse kabinet onder Wim Kok.' },
      { year: 2017, type: 'election',  title: 'PvdA historisch laag: 9 zetels', description: 'Na deelname aan kabinet-Rutte II wordt de PvdA afgestraft: van 38 naar 9 zetels.' },
      { year: 2022, type: 'milestone', title: 'Samenwerking GroenLinks en PvdA', description: 'GroenLinks en PvdA besluiten samen de verkiezingen in te gaan met Frans Timmermans.' },
      { year: 2023, type: 'founding',  title: 'Fusie tot GL-PvdA: 25 zetels', description: 'GroenLinks en PvdA gaan officieel samen en behalen 25 zetels bij TK2023.' },
    ],
  },
  'volkspartij voor vrijheid en democratie': {
    wikiTitle: 'Volkspartij_voor_Vrijheid_en_Democratie',
    events: [
      { year: 1948, type: 'founding',  title: 'VVD opgericht', description: 'De Volkspartij voor Vrijheid en Democratie wordt opgericht als liberale partij.' },
      { year: 1994, type: 'coalition', title: 'Paars I met PvdA en D66', description: 'VVD treedt toe tot het eerste paarse kabinet.' },
      { year: 2010, type: 'milestone', title: 'Eerste VVD-premier: Mark Rutte', description: 'Mark Rutte wordt de eerste VVD-premier van Nederland.' },
      { year: 2021, type: 'election',  title: 'Grootste partij: 34 zetels', description: 'De VVD behaalt haar beste resultaat ooit: 34 zetels.' },
      { year: 2023, type: 'leadership', title: 'Nieuw lijsttrekker: Dilan Yeşilgöz', description: 'Na het vertrek van Rutte wordt Dilan Yeşilgöz lijsttrekker. VVD valt terug naar 24 zetels.' },
    ],
  },
  'nieuw sociaal contract': {
    wikiTitle: 'Nieuw_Sociaal_Contract',
    events: [
      { year: 2023, type: 'founding',  title: 'NSC opgericht door Pieter Omtzigt', description: 'Pieter Omtzigt richt Nieuw Sociaal Contract op na zijn vertrek uit het CDA.' },
      { year: 2023, type: 'election',  title: 'Debuut: 20 zetels', description: 'Bij TK2023 behaalt NSC direct 20 zetels — een van de grootste debuts in de Nederlandse politiek.' },
      { year: 2024, type: 'coalition', title: 'Toetreding kabinet-Schoof', description: 'NSC treedt toe tot het kabinet-Schoof als coalitiepartner.' },
    ],
  },
  'democraten 66': {
    wikiTitle: 'Democraten_66',
    events: [
      { year: 1966, type: 'founding',  title: 'D66 opgericht', description: 'Democraten 66 wordt opgericht met als doel het democratiseren van het politieke bestel.' },
      { year: 1994, type: 'coalition', title: 'Paars I: D66 medeoprichter', description: 'D66 is een van de drijvende krachten achter het eerste paarse kabinet.' },
      { year: 2021, type: 'election',  title: '24 zetels – historisch resultaat', description: 'Onder leiding van Sigrid Kaag behaalt D66 haar beste resultaat: 24 zetels.' },
      { year: 2023, type: 'election',  title: 'Terugval naar 9 zetels', description: 'Na deelname aan kabinet-Rutte IV verliest D66 zwaar.' },
    ],
  },
  'boerburgerbeweging': {
    wikiTitle: 'BoerBurgerBeweging',
    events: [
      { year: 2019, type: 'founding',  title: 'BBB opgericht', description: 'BoerBurgerBeweging wordt opgericht door Caroline van der Plas als reactie op het stikstofbeleid.' },
      { year: 2021, type: 'election',  title: 'Debuut: 1 zetel', description: 'BBB doet voor het eerst mee aan de Tweede Kamerverkiezingen en behaalt 1 zetel.' },
      { year: 2023, type: 'milestone', title: 'Provinciale doorbraak + 7 zetels TK', description: 'Na historische winst bij Provinciale Statenverkiezingen behaalt BBB ook 7 zetels in de Tweede Kamer.' },
      { year: 2024, type: 'coalition', title: 'Toetreding kabinet-Schoof', description: 'BBB treedt toe tot het kabinet-Schoof.' },
    ],
  },
  'christen-democratisch appèl': {
    wikiTitle: 'Christen-Democratisch_Appèl',
    events: [
      { year: 1980, type: 'founding',  title: 'CDA opgericht', description: 'Het CDA wordt opgericht als fusie van KVP, ARP en CHU.' },
      { year: 2002, type: 'milestone', title: 'Grote overwinning: 43 zetels', description: 'Onder Jan Peter Balkenende wint het CDA de verkiezingen na de moord op Fortuyn.' },
      { year: 2010, type: 'election',  title: 'Sterke terugval: 21 zetels', description: 'Het CDA verliest zwaar na vier kabinetten-Balkenende.' },
      { year: 2023, type: 'election',  title: 'Historisch laag: 5 zetels', description: 'Het CDA behaalt haar slechtste resultaat ooit.' },
    ],
  },
  'socialistische partij': {
    wikiTitle: 'Socialistische_Partij_(Nederland)',
    events: [
      { year: 1972, type: 'founding',  title: 'SP opgericht', description: 'De Socialistische Partij wordt opgericht als brede linkse volkspartij.' },
      { year: 1994, type: 'milestone', title: 'Eerste Kamerzetel', description: 'Na jaren van lokale politiek behaalt de SP haar eerste zetel in de Tweede Kamer.' },
      { year: 2006, type: 'election',  title: 'Grote doorbraak: 25 zetels', description: 'Onder Jan Marijnissen behaalt de SP haar beste resultaat: 25 zetels.' },
      { year: 2023, type: 'election',  title: '5 zetels', description: 'De SP zet de neerwaartse trend voort en behaalt 5 zetels.' },
    ],
  },
  'christenunie': {
    wikiTitle: 'ChristenUnie',
    events: [
      { year: 2000, type: 'founding',  title: 'ChristenUnie opgericht', description: 'ChristenUnie ontstaat uit een fusie van RPF en GPV.' },
      { year: 2007, type: 'coalition', title: 'Toetreding kabinet-Balkenende IV', description: 'ChristenUnie treedt toe tot het kabinet met CDA en PvdA.' },
      { year: 2023, type: 'election',  title: '3 zetels', description: 'ChristenUnie verliest twee zetels en behoudt 3 Kamerleden.' },
    ],
  },
  'partij voor de dieren': {
    wikiTitle: 'Partij_voor_de_Dieren',
    events: [
      { year: 2002, type: 'founding',  title: 'PvdD opgericht', description: 'De Partij voor de Dieren wordt opgericht als eerste dierenpartij ter wereld die in een nationaal parlement belandt.' },
      { year: 2006, type: 'milestone', title: 'Eerste Kamerzetel', description: 'Met 2 zetels betreedt de PvdD als eerste dierenrechtenpartij ter wereld een nationaal parlement.' },
      { year: 2023, type: 'election',  title: '3 zetels', description: 'De PvdD behaalt 3 zetels.' },
    ],
  },
  'denk': {
    wikiTitle: 'DENK_(politieke_partij)',
    events: [
      { year: 2015, type: 'founding',  title: 'DENK opgericht', description: 'DENK wordt opgericht door Tunahan Kuzu en Selçuk Öztürk na hun breuk met de PvdA.' },
      { year: 2017, type: 'election',  title: 'Debuut: 3 zetels', description: 'DENK behaalt bij haar eerste Kamerverkiezing direct 3 zetels.' },
      { year: 2023, type: 'election',  title: '3 zetels – stabiel resultaat', description: 'DENK handhaaft zich met 3 zetels.' },
    ],
  },
  'staatkundig gereformeerde partij': {
    wikiTitle: 'Staatkundig_Gereformeerde_Partij',
    events: [
      { year: 1918, type: 'founding',  title: 'SGP opgericht', description: 'De SGP wordt opgericht als orthodox-protestantse partij. Oudste nog bestaande partij van Nederland.' },
      { year: 2006, type: 'milestone', title: 'Vrouwen op kieslijst', description: 'Na rechtszaak wordt de SGP verplicht vrouwen op de kieslijst te plaatsen.' },
      { year: 2023, type: 'election',  title: '3 zetels', description: 'De SGP behaalt 3 zetels. Chris Stoffer wordt nieuwe fractievoorzitter.' },
    ],
  },
  'forum voor democratie': {
    wikiTitle: 'Forum_voor_Democratie',
    events: [
      { year: 2016, type: 'founding',  title: 'FvD opgericht', description: 'Forum voor Democratie wordt opgericht door Thierry Baudet als conservatief-nationalistische beweging.' },
      { year: 2019, type: 'milestone', title: 'Grootste partij bij Senaatsverkiezingen', description: 'FvD wordt verrassend de grootste bij de Provinciale Statenverkiezingen 2019.' },
      { year: 2021, type: 'split',     title: 'Interne crisis en afsplitsing JA21', description: 'Na interne ruzies over antisemitisme splitst JA21 zich af. FvD behaalt nog 8 zetels.' },
      { year: 2023, type: 'election',  title: '3 zetels', description: 'FvD verliest sterk en behoudt slechts 3 zetels.' },
    ],
  },
  'volt': {
    wikiTitle: 'Volt_Nederland',
    events: [
      { year: 2018, type: 'founding',  title: 'Volt Europa opgericht', description: 'Volt wordt opgericht als pan-Europese politieke beweging.' },
      { year: 2021, type: 'election',  title: 'Debuut: 3 zetels', description: 'Volt Nederland behaalt bij haar eerste Kamerverkiezing 3 zetels.' },
      { year: 2023, type: 'election',  title: '2 zetels', description: 'Volt verliest één zetel en behoudt 2 Kamerleden.' },
    ],
  },
  'ja21': {
    wikiTitle: 'JA21',
    events: [
      { year: 2020, type: 'split',     title: 'JA21 opgericht als afsplitsing FvD', description: 'JA21 wordt opgericht door oud-FvD-leden als conservatief-liberale partij.' },
      { year: 2021, type: 'election',  title: 'Debuut: 3 zetels', description: 'JA21 behaalt direct 3 zetels bij haar eerste Kamerverkiezing.' },
      { year: 2023, type: 'election',  title: '1 zetel', description: 'JA21 verliest zwaar en behoudt slechts 1 zetel.' },
    ],
  },
}

const TYPE_META = {
  founding:   { icon: 'fas fa-star',           color: 'bg-[#C3A456]',  text: 'text-[#15365F]', label: 'Oprichting' },
  election:   { icon: 'fas fa-check-to-slot',  color: 'bg-[#15365F]', text: 'text-white',      label: 'Verkiezing' },
  leadership: { icon: 'fas fa-user-tie',        color: 'bg-purple-500', text: 'text-white',      label: 'Leiderschap' },
  coalition:  { icon: 'fas fa-handshake',       color: 'bg-[#007B5F]', text: 'text-white',      label: 'Coalitie' },
  milestone:  { icon: 'fas fa-trophy',          color: 'bg-amber-400',  text: 'text-white',      label: 'Mijlpaal' },
  split:      { icon: 'fas fa-code-branch',     color: 'bg-red-400',   text: 'text-white',      label: 'Afsplitsing' },
}

const props = defineProps<{ partyName: string; partyColor?: string }>()

const isExpanded = ref(false)
const wikiExtract = ref<string | null>(null)
const wikiLoading = ref(false)

const normalizedName = computed(() => props.partyName.toLowerCase().trim())

const timeline = computed<PartyTimeline | null>(() => {
  const name = normalizedName.value

  // 1. Exact match
  if (TIMELINES[name]) return TIMELINES[name]

  // 2. One string contains the other
  const containsMatch = Object.keys(TIMELINES).find(
    (k) => name.includes(k) || k.includes(name),
  )
  if (containsMatch) return TIMELINES[containsMatch]

  // 3. Word overlap: share at least 2 significant words
  const nameWords = name.split(/\s+/).filter((w) => w.length > 2)
  const wordMatch = Object.keys(TIMELINES).find((k) => {
    const kWords = k.split(/\s+/).filter((w) => w.length > 2)
    return nameWords.filter((w) => kWords.includes(w)).length >= 2
  })
  if (wordMatch) return TIMELINES[wordMatch]

  return null
})

const visibleEvents = computed(() => {
  if (!timeline.value) return []
  return [...timeline.value.events].sort((a, b) => a.year - b.year)
})

async function fetchWikiExtract() {
  if (!timeline.value || wikiExtract.value || wikiLoading.value) return
  wikiLoading.value = true
  try {
    const url = `https://nl.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(timeline.value.wikiTitle)}`
    const res = await fetch(url)
    if (!res.ok) return
    const data = await res.json()
    if (data.extract) {
      const ex: string = data.extract
      wikiExtract.value = ex.length > 300 ? ex.slice(0, 300).trimEnd() + '…' : ex
    }
  } catch { /* non-critical */ }
  finally { wikiLoading.value = false }
}

watch(() => props.partyName, () => { wikiExtract.value = null })

function toggle() {
  isExpanded.value = !isExpanded.value
  if (isExpanded.value) fetchWikiExtract()
}
</script>

<template>
  <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">
    <!-- No data fallback -->
    <div v-if="!timeline" class="px-6 py-4 flex items-center gap-3 text-gray-400">
      <div class="w-8 h-8 rounded-xl bg-gray-100 flex items-center justify-center text-sm">
        <i class="fas fa-clock-rotate-left" />
      </div>
      <div>
        <h3 class="text-sm font-semibold text-gray-500">Partijgeschiedenis</h3>
        <p class="text-xs text-gray-400">Geen historische data beschikbaar voor deze partij.</p>
      </div>
    </div>

    <button
      v-else
      @click="toggle"
      class="w-full px-6 py-4 flex items-center justify-between gap-3 hover:bg-gray-50 transition-colors text-left"
    >
      <div class="flex items-center gap-3">
        <div
          class="w-8 h-8 rounded-xl flex items-center justify-center text-white text-sm"
          :style="{ backgroundColor: partyColor ?? '#15365F' }"
        >
          <i class="fas fa-clock-rotate-left" />
        </div>
        <div>
          <h3 class="text-sm font-bold text-gray-800">Partijgeschiedenis</h3>
          <p class="text-xs text-gray-400">
            {{ visibleEvents.length }} mijlpalen — van {{ visibleEvents[0]?.year }} tot {{ visibleEvents[visibleEvents.length - 1]?.year }}
          </p>
        </div>
      </div>
      <i class="fas fa-chevron-down text-gray-400 text-sm transition-transform duration-200" :class="isExpanded ? 'rotate-180' : ''" />
    </button>

    <Transition v-if="timeline"
      enter-active-class="transition-all duration-300 ease-out"
      enter-from-class="opacity-0 max-h-0"
      enter-to-class="opacity-100 max-h-[2000px]"
      leave-active-class="transition-all duration-200 ease-in"
      leave-from-class="opacity-100 max-h-[2000px]"
      leave-to-class="opacity-0 max-h-0"
    >
      <div v-if="isExpanded" class="overflow-hidden">
        <div v-if="wikiExtract || wikiLoading" class="mx-6 mb-2 px-4 py-3 bg-gray-50 rounded-xl border border-gray-100 text-sm text-gray-600 leading-relaxed">
          <div v-if="wikiLoading" class="flex items-center gap-2 text-gray-400 text-xs">
            <i class="fas fa-spinner fa-spin" /> Wikipedia laden…
          </div>
          <p v-else>{{ wikiExtract }}</p>
          <a
            v-if="timeline"
            :href="`https://nl.wikipedia.org/wiki/${timeline.wikiTitle}`"
            target="_blank"
            rel="noopener noreferrer"
            class="text-xs text-[#15365F] hover:underline mt-1 block"
          >
            Lees meer op Wikipedia →
          </a>
        </div>

        <div class="px-6 pb-6">
          <div class="relative">
            <div class="absolute left-[19px] top-4 bottom-4 w-px bg-gray-100" />
            <div class="flex flex-col gap-0">
              <div v-for="(event, i) in visibleEvents" :key="i" class="relative flex gap-4 items-start py-4">
                <div
                  class="shrink-0 w-10 h-10 rounded-full flex items-center justify-center text-xs z-10 shadow-sm"
                  :class="[TYPE_META[event.type].color, TYPE_META[event.type].text]"
                >
                  <i :class="TYPE_META[event.type].icon" />
                </div>
                <div class="flex-1 min-w-0 pt-1">
                  <div class="flex items-center gap-2 flex-wrap mb-1">
                    <span class="text-base font-bold text-[#15365F]">{{ event.year }}</span>
                    <span class="text-[10px] font-semibold px-2 py-0.5 rounded-full" :class="[TYPE_META[event.type].color, TYPE_META[event.type].text]">
                      {{ TYPE_META[event.type].label }}
                    </span>
                  </div>
                  <h4 class="text-sm font-semibold text-gray-800 mb-1">{{ event.title }}</h4>
                  <p class="text-sm text-gray-500 leading-relaxed">{{ event.description }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>
