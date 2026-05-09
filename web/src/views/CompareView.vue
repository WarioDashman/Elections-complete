<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from "vue";
import { getAllParties } from "@/services/partyService";
import { getAllCandidates } from "@/services/candidateService";
import { getAllConstituencies } from "@/services/constituencyService";
import { getAllMunicipalities } from "@/services/municipalityService";
import ChartComponent from "@/components/ChartComponent.vue";
import type { Candidate, Party, Constituency, Municipality } from '@/types';

const parties = ref<Party[]>([]);
const candidates = ref<Candidate[]>([]);
const constituencies = ref<Constituency[]>([]);
const municipalities = ref<Municipality[]>([]);
const loading = ref(false);

const selectedYear = ref("2023");
const selectedDataset = ref("");

const selectedCandidateIdA = ref<number | null>(null);
const selectedCandidateIdB = ref<number | null>(null);
const selectedConstituencyIdA = ref<number | null>(null);
const selectedConstituencyIdB = ref<number | null>(null);
const selectedMunicipalityIdA = ref<number | null>(null);
const selectedMunicipalityIdB = ref<number | null>(null);
const selectedPartyIdA = ref<number | null>(null);
const selectedPartyIdB = ref<number | null>(null);

const idA = computed(() =>
  selectedPartyIdA.value ?? selectedCandidateIdA.value ?? selectedConstituencyIdA.value ?? selectedMunicipalityIdA.value
);
const idB = computed(() =>
  selectedPartyIdB.value ?? selectedCandidateIdB.value ?? selectedConstituencyIdB.value ?? selectedMunicipalityIdB.value
);

const bothSelected = computed(() => idA.value !== null && idB.value !== null);

const yearOpen = ref(false);
const datasetOpen = ref(false);

const YEARS = ['2025', '2023', '2021'];

const DATASETS: { value: string; label: string }[] = [
  { value: 'parties', label: 'Partijen' },
  { value: 'candidates', label: 'Kandidaten' },
  { value: 'constituencies', label: 'Kieskringen' },
  { value: 'municipalities', label: 'Gemeenten' },
];

const datasetLabel = computed(
  () => DATASETS.find(d => d.value === selectedDataset.value)?.label ?? ''
);

function closeDropdowns() {
  yearOpen.value = false;
  datasetOpen.value = false;
}

onMounted(async () => {
  window.addEventListener('click', closeDropdowns);
  loading.value = true;
  try {
    const [partiesData, candidatesData, constituenciesData, municipalitiesData] = await Promise.all([
      getAllParties("TK2023"),
      getAllCandidates("TK2023"),
      getAllConstituencies(),
      getAllMunicipalities(),
    ]);
    parties.value = partiesData;
    candidates.value = candidatesData;
    constituencies.value = constituenciesData;
    municipalities.value = municipalitiesData;
  } catch (err) {
    console.error("Failed to load compare data:", err);
  } finally {
    loading.value = false;
  }
});

onUnmounted(() => window.removeEventListener('click', closeDropdowns));
</script>

<template>
  <!-- Hero -->
  <div class="bg-[#15365F] text-white px-6 py-14">
    <div class="max-w-6xl mx-auto flex items-center justify-between gap-6">
      <div>
        <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-3">Tweede Kamer</p>
        <h1 class="text-4xl font-bold leading-tight">Vergelijk Resultaten</h1>
        <p class="text-blue-200 text-sm mt-3 max-w-lg leading-relaxed">
          Selecteer twee partijen, kandidaten, kieskringen of gemeenten en vergelijk de verkiezingsresultaten naast elkaar.
        </p>
      </div>

      <div class="flex items-center gap-6 shrink-0">
        <div class="text-center">
          <p class="text-3xl font-bold">{{ loading ? '—' : parties.length }}</p>
          <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Partijen</p>
        </div>
        <div class="w-px h-10 bg-blue-700"></div>
        <div class="text-center">
          <p class="text-3xl font-bold">{{ selectedYear }}</p>
          <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Seizoen</p>
        </div>
      </div>
    </div>
  </div>

  <!-- Controls bar -->
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex flex-wrap items-center gap-3">

      <!-- Year dropdown -->
      <div class="relative" @click.stop>
        <button
          class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600
                 hover:border-[#15365F] hover:text-[#15365F] transition-colors bg-white cursor-pointer"
          :class="yearOpen ? 'border-[#15365F] text-[#15365F]' : ''"
          @click="yearOpen = !yearOpen; datasetOpen = false"
        >
          <i class="fas fa-calendar-alt text-xs"></i>
          <span>{{ selectedYear }}</span>
          <i
            class="fas fa-chevron-down text-xs text-gray-400 transition-transform duration-200"
            :class="yearOpen ? 'rotate-180' : ''"
          ></i>
        </button>

        <div
          v-if="yearOpen"
          class="absolute top-full left-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[90px] z-20"
        >
          <button
            v-for="year in YEARS"
            :key="year"
            class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
            :class="year === selectedYear
              ? 'font-semibold text-[#15365F] bg-[#15365F]/5'
              : 'text-gray-500 hover:bg-gray-50'"
            @click="selectedYear = year; yearOpen = false"
          >
            {{ year }}
            <i v-if="year === selectedYear" class="fas fa-check text-xs text-[#C3A456]"></i>
          </button>
        </div>
      </div>

      <!-- Dataset dropdown -->
      <div class="relative" @click.stop>
        <button
          class="flex items-center gap-2 px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-600
                 hover:border-[#15365F] hover:text-[#15365F] transition-colors bg-white cursor-pointer"
          :class="selectedDataset ? 'border-[#15365F] text-[#15365F] font-medium' : ''"
          @click="datasetOpen = !datasetOpen; yearOpen = false"
        >
          <i class="fas fa-sliders text-xs"></i>
          <span>{{ datasetLabel || 'Wat wil je vergelijken?' }}</span>
          <i
            class="fas fa-chevron-down text-xs transition-transform duration-200"
            :class="[datasetOpen ? 'rotate-180' : '', selectedDataset ? 'text-[#C3A456]' : 'text-gray-400']"
          ></i>
        </button>

        <div
          v-if="datasetOpen"
          class="absolute top-full left-0 mt-1.5 bg-white border border-gray-100 rounded-xl shadow-lg py-1 min-w-[180px] z-20"
        >
          <button
            v-for="ds in DATASETS"
            :key="ds.value"
            class="flex items-center justify-between w-full px-4 py-2 text-sm transition-colors cursor-pointer"
            :class="ds.value === selectedDataset
              ? 'font-semibold text-[#15365F] bg-[#15365F]/5'
              : 'text-gray-500 hover:bg-gray-50'"
            @click="selectedDataset = ds.value; datasetOpen = false"
          >
            {{ ds.label }}
            <i v-if="ds.value === selectedDataset" class="fas fa-check text-xs text-[#C3A456]"></i>
          </button>
        </div>
      </div>

    </div>
  </div>

  <!-- Loading -->
  <div v-if="loading" class="flex items-center justify-center py-24 text-[#6b7280]">
    <span class="text-lg">Gegevens laden…</span>
  </div>

  <template v-else>
    <!-- Empty state -->
    <div
      v-if="!selectedDataset"
      class="flex flex-col items-center justify-center py-28 text-center px-6"
    >
      <div class="text-5xl mb-5">⚖️</div>
      <h2 class="text-xl font-semibold text-[#15365F] mb-2">Kies wat je wilt vergelijken</h2>
      <p class="text-[#6b7280] text-sm max-w-xs">Selecteer een categorie hierboven om twee resultaten naast elkaar te zetten.</p>
    </div>

    <!-- Comparison layout -->
    <div v-else class="max-w-6xl mx-auto px-6 py-10">

      <!-- Side-by-side selectors -->
      <div class="grid grid-cols-1 md:grid-cols-[1fr_auto_1fr] gap-6 items-start mb-10">

        <!-- Side A -->
        <div class="bg-white border border-[#e5e7eb] rounded-xl p-6 shadow-sm">
          <p class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] mb-4">Optie A</p>

          <select
            v-if="selectedDataset === 'parties'"
            v-model="selectedPartyIdA"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een partij</option>
            <option v-for="p in parties" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'candidates'"
            v-model="selectedCandidateIdA"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een kandidaat</option>
            <option v-for="c in candidates" :key="c.id" :value="c.id">{{ c.firstName }} {{ c.lastName }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'constituencies'"
            v-model="selectedConstituencyIdA"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een kieskring</option>
            <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'municipalities'"
            v-model="selectedMunicipalityIdA"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een gemeente</option>
            <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
          </select>

          <div v-if="idA !== null" class="mt-4 flex items-center gap-2">
            <span class="w-2.5 h-2.5 rounded-full bg-[#15365F] shrink-0"></span>
            <span class="text-xs text-[#6b7280]">Geselecteerd</span>
          </div>
        </div>

        <!-- VS divider -->
        <div class="flex items-center justify-center md:pt-10">
          <span class="text-2xl font-black text-[#15365F] bg-[#F0F4F8] rounded-full w-12 h-12 flex items-center justify-center border border-[#dde1e7]">
            VS
          </span>
        </div>

        <!-- Side B -->
        <div class="bg-white border border-[#e5e7eb] rounded-xl p-6 shadow-sm">
          <p class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] mb-4">Optie B</p>

          <select
            v-if="selectedDataset === 'parties'"
            v-model="selectedPartyIdB"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een partij</option>
            <option v-for="p in parties" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'candidates'"
            v-model="selectedCandidateIdB"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een kandidaat</option>
            <option v-for="c in candidates" :key="c.id" :value="c.id">{{ c.firstName }} {{ c.lastName }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'constituencies'"
            v-model="selectedConstituencyIdB"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een kieskring</option>
            <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>

          <select
            v-else-if="selectedDataset === 'municipalities'"
            v-model="selectedMunicipalityIdB"
            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827]
                   focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
          >
            <option :value="null" disabled>Kies een gemeente</option>
            <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
          </select>

          <div v-if="idB !== null" class="mt-4 flex items-center gap-2">
            <span class="w-2.5 h-2.5 rounded-full bg-[#C3A456] shrink-0"></span>
            <span class="text-xs text-[#6b7280]">Geselecteerd</span>
          </div>
        </div>
      </div>

      <!-- Prompt to select both -->
      <div
        v-if="!bothSelected"
        class="flex flex-col items-center justify-center py-16 text-center border border-dashed border-[#d1d5db] rounded-xl bg-[#f9fafb]"
      >
        <p class="text-[#6b7280] text-sm">Selecteer twee opties hierboven om de vergelijking te zien.</p>
      </div>

      <!-- Chart + result -->
      <div v-else class="flex flex-col items-center gap-8">
        <div class="bg-white border border-[#e5e7eb] rounded-xl p-8 shadow-sm w-full max-w-lg">
          <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-6 text-center">
            Vergelijking — {{ datasetLabel }}
          </h2>
          <ChartComponent
            :dataset="selectedDataset"
            :id-a="idA"
            :id-b="idB"
            :parties="parties"
            :candidates="candidates"
            :constituencies="constituencies"
            :municipalities="municipalities"
          />
        </div>
      </div>

    </div>
  </template>
</template>
