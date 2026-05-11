<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{ partyName: string; partyColor?: string }>()

const isExpanded = ref(false)
const loading = ref(false)
const fetchError = ref<string | null>(null)

const foundingYear = ref<number | null>(null)
const leader = ref<string | null>(null)
const historyText = ref<string | null>(null)
const wikiPageTitle = ref<string | null>(null)
const wikidataEntityId = ref<string | null>(null)
const dataLoaded = ref(false)

watch(() => props.partyName, () => {
  isExpanded.value = false
  loading.value = false
  fetchError.value = null
  foundingYear.value = null
  leader.value = null
  historyText.value = null
  wikiPageTitle.value = null
  wikidataEntityId.value = null
  dataLoaded.value = false
})

async function fetchWikidataFacts(entityId: string) {
  const res = await fetch(
    `https://www.wikidata.org/w/api.php?action=wbgetentities&ids=${entityId}&props=claims&languages=nl&format=json&origin=*`
  )
  const data = await res.json()
  const claims = data.entities?.[entityId]?.claims ?? {}

  // P571 = inception (founding date)
  const inceptionTime: string = claims['P571']?.[0]?.mainsnak?.datavalue?.value?.time ?? ''
  const yearMatch = inceptionTime.match(/\+(\d{4})/)
  if (yearMatch) foundingYear.value = parseInt(yearMatch[1])

  // P488 = chairperson (party chair); fall back to P3320 (board member)
  const chairId: string | undefined =
    claims['P488']?.[0]?.mainsnak?.datavalue?.value?.id ??
    claims['P3320']?.[0]?.mainsnak?.datavalue?.value?.id

  if (chairId) {
    try {
      const cRes = await fetch(
        `https://www.wikidata.org/w/api.php?action=wbgetentities&ids=${chairId}&props=labels&languages=nl,en&format=json&origin=*`
      )
      const cData = await cRes.json()
      const labels = cData.entities?.[chairId]?.labels
      leader.value = labels?.nl?.value ?? labels?.en?.value ?? null
    } catch { /* non-critical */ }
  }
}

async function fetchData() {
  if (dataLoaded.value || loading.value) return
  loading.value = true
  fetchError.value = null

  try {
    // 1. Search Wikipedia for the party page
    const searchRes = await fetch(
      `https://nl.wikipedia.org/w/api.php?action=query&list=search&srsearch=${encodeURIComponent(props.partyName)}&srnamespace=0&srlimit=3&format=json&origin=*`
    )
    const searchData = await searchRes.json()
    const hit = searchData.query?.search?.[0]
    if (!hit) { fetchError.value = 'Geen Wikipedia-pagina gevonden.'; return }

    const pageTitle: string = hit.title
    wikiPageTitle.value = pageTitle

    // 2. Fetch pageprops (for Wikidata ID) + sections in parallel
    const [ppRes, secRes] = await Promise.all([
      fetch(`https://nl.wikipedia.org/w/api.php?action=query&titles=${encodeURIComponent(pageTitle)}&prop=pageprops&format=json&origin=*`),
      fetch(`https://nl.wikipedia.org/w/api.php?action=parse&page=${encodeURIComponent(pageTitle)}&prop=sections&format=json&origin=*`),
    ])
    const [ppData, secData] = await Promise.all([ppRes.json(), secRes.json()])

    // Extract wikibase_item
    const pages = ppData.query?.pages ?? {}
    const pid = Object.keys(pages)[0]
    const wdId: string | undefined = pages[pid]?.pageprops?.wikibase_item
    if (wdId) wikidataEntityId.value = wdId

    // Find a "Geschiedenis" or "Oprichting" section
    const sections: Array<{ index: string; line: string }> = secData.parse?.sections ?? []
    const histSec = sections.find(s => /geschiedenis|oprichting|achtergrond/i.test(s.line))

    // 3. Fetch section text + Wikidata facts in parallel
    const [histData] = await Promise.all([
      histSec
        ? fetch(`https://nl.wikipedia.org/w/api.php?action=parse&page=${encodeURIComponent(pageTitle)}&prop=text&section=${histSec.index}&format=json&origin=*`).then(r => r.json())
        : fetch(`https://nl.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(pageTitle)}`).then(r => r.json()),
      wdId ? fetchWikidataFacts(wdId) : Promise.resolve(),
    ])

    // Extract plain text from HTML or summary
    if (histSec && histData?.parse?.text?.['*']) {
      const div = document.createElement('div')
      div.innerHTML = histData.parse.text['*']
      div.querySelectorAll('sup, table, .reference, .noprint, style, script').forEach(el => el.remove())
      const raw = (div.textContent ?? '').replace(/\s+/g, ' ').trim()
      historyText.value = raw.length > 1200 ? raw.slice(0, 1200).trimEnd() + '…' : raw
    } else if (!histSec && histData?.extract) {
      const ex: string = histData.extract
      historyText.value = ex.length > 600 ? ex.slice(0, 600).trimEnd() + '…' : ex
    }

    dataLoaded.value = true
  } catch {
    fetchError.value = 'Kon partijgeschiedenis niet laden.'
  } finally {
    loading.value = false
  }
}

function toggle() {
  isExpanded.value = !isExpanded.value
  if (isExpanded.value) fetchData()
}
</script>

<template>
  <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">

    <!-- Expand/collapse header -->
    <button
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
            <template v-if="foundingYear">Opgericht in {{ foundingYear }}</template>
            <template v-else>Historische achtergrond</template>
            <template v-if="leader"> · {{ leader }}</template>
          </p>
        </div>
      </div>
      <i
        class="fas fa-chevron-down text-gray-400 text-sm transition-transform duration-200"
        :class="{ 'rotate-180': isExpanded }"
      />
    </button>

    <!-- Collapsible body -->
    <Transition
      enter-active-class="transition-all duration-300 ease-out"
      enter-from-class="opacity-0 max-h-0"
      enter-to-class="opacity-100 max-h-[2000px]"
      leave-active-class="transition-all duration-200 ease-in"
      leave-from-class="opacity-100 max-h-[2000px]"
      leave-to-class="opacity-0 max-h-0"
    >
      <div v-if="isExpanded" class="overflow-hidden">

        <!-- Loading spinner -->
        <div v-if="loading" class="px-6 pb-6 flex items-center gap-2 text-gray-400 text-sm">
          <i class="fas fa-spinner fa-spin" /> Gegevens laden van Wikipedia &amp; Wikidata…
        </div>

        <!-- Error state -->
        <div v-else-if="fetchError" class="px-6 pb-5 text-sm text-red-500">
          {{ fetchError }}
        </div>

        <!-- Data loaded -->
        <div v-else class="px-6 pb-6 flex flex-col gap-4">

          <!-- Wikidata facts pills -->
          <div v-if="foundingYear || leader" class="flex flex-wrap gap-2">
            <div
              v-if="foundingYear"
              class="flex items-center gap-2 px-3 py-1.5 bg-[#15365F]/5 rounded-lg text-sm"
            >
              <i class="fas fa-star text-[#C3A456] text-xs" />
              <span class="font-semibold text-[#15365F]">Opgericht:</span>
              <span class="text-gray-700">{{ foundingYear }}</span>
            </div>
            <div
              v-if="leader"
              class="flex items-center gap-2 px-3 py-1.5 bg-[#15365F]/5 rounded-lg text-sm"
            >
              <i class="fas fa-user-tie text-[#C3A456] text-xs" />
              <span class="font-semibold text-[#15365F]">Voorzitter:</span>
              <span class="text-gray-700">{{ leader }}</span>
            </div>
          </div>

          <!-- History paragraph -->
          <div
            v-if="historyText"
            class="text-sm text-gray-600 leading-relaxed bg-gray-50 rounded-xl px-4 py-3 border border-gray-100"
          >
            {{ historyText }}
          </div>
          <div v-else class="text-sm text-gray-400 italic">
            Geen historische tekst beschikbaar.
          </div>

          <!-- Source links -->
          <div class="flex flex-wrap gap-4 pt-1">
            <a
              v-if="wikiPageTitle"
              :href="`https://nl.wikipedia.org/wiki/${encodeURIComponent(wikiPageTitle)}`"
              target="_blank"
              rel="noopener noreferrer"
              class="inline-flex items-center gap-1.5 text-xs text-[#15365F] hover:underline no-underline"
            >
              <i class="fas fa-arrow-up-right-from-square text-[10px]" />
              Lees meer op Wikipedia
            </a>
            <a
              v-if="wikidataEntityId"
              :href="`https://www.wikidata.org/wiki/${wikidataEntityId}`"
              target="_blank"
              rel="noopener noreferrer"
              class="inline-flex items-center gap-1.5 text-xs text-[#15365F] hover:underline no-underline"
            >
              <i class="fas fa-arrow-up-right-from-square text-[10px]" />
              Bekijk op Wikidata
            </a>
          </div>

        </div>
      </div>
    </Transition>
  </div>
</template>
