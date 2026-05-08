<script setup lang="ts">
import { ref, onMounted } from "vue";
import { getAllParties } from "@/services/partyService";
import { getAllCandidates } from "@/services/candidateService";
import { getAllConstituencies } from "@/services/constituencyService";
import { getAllMunicipalities } from "@/services/municipalityService";
import type { Candidate, Party, Constituency, Municipality } from '@/types';

const parties = ref<Party[]>([]);
const candidates = ref<Candidate[]>([]);
const constituencies = ref<Constituency[]>([]);
const municipalities = ref<Municipality[]>([]);

const selectedYear = ref("");
const selectedDataset = ref("");

const selectedCandidateIdA = ref<number | null>(null);
const selectedCandidateIdB = ref<number | null>(null);
const selectedConstituencyIdA = ref<number | null>(null);
const selectedConstituencyIdB = ref<number | null>(null);
const selectedMunicipalityIdA = ref<number | null>(null);
const selectedMunicipalityIdB = ref<number | null>(null);
const selectedPartyIdA = ref<number | null>(null);
const selectedPartyIdB = ref<number | null>(null);

onMounted(async () => {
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
  }
});
</script>

<template>
  <body>
  <header>Vergelijk Resultaten</header>
    <div class ="Selectboxes">
        <select v-model="selectedYear">
        <option value="" disabled>Kies het jaar</option>
        <option value="2025">2025</option>
        <option value="2023">2023</option>
        <option value="2021">2021</option>
        </select>

        <select v-model="selectedDataset">
        <option value="" disabled >Wat wil je vergelijken?</option>
        <option value="parties">Partijen</option>
        <option value="candidates">Kandidaten</option>
        <option value="constituencies">Kieskringen</option>
        <option value="municipalities">Gemeenten</option>
        <option value="pollingStations">Stembureau's</option>
        </select>
    </div>

    <div class="partysets">
        <div class="datasets" v-if="selectedDataset === 'parties'">
            <select v-model="selectedPartyIdA" id="selectbox">
                <option :value="null" disabled>Kies een partij</option>
                <option v-for="p in parties" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
        </div>
        <div class="datasets" v-if="selectedDataset === 'parties'">
            <select v-model="selectedPartyIdB" id="selectbox">
                <option :value="null" disabled>Kies een partij</option>
                <option v-for="p in parties" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
        </div>
    </div>

    <div class="candidatesets">
        <div class="datasets" v-if="selectedDataset === 'candidates'">
            <select v-model="selectedCandidateIdA" id="selectbox">
                <option :value="null" disabled>Kies een kandidaat</option>
                <option v-for="c in candidates" :key="c.id" :value="c.id">{{ c.firstName }} {{ c.lastName }}</option>
            </select>
        </div>
        <div class="datasets" v-if="selectedDataset === 'candidates'">
            <select v-model="selectedCandidateIdB" id="selectbox">
                <option :value="null" disabled>Kies een kandidaat</option>
                <option v-for="c in candidates" :key="c.id" :value="c.id">{{ c.firstName }} {{ c.lastName }}</option>
            </select>
        </div>
    </div>

    <div class="constituencysets">
        <div class="datasets" v-if="selectedDataset === 'constituencies'">
            <select v-model="selectedConstituencyIdA" id="selectbox">
                <option :value="null" disabled>Kies een kieskring</option>
                <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
        </div>
        <div class="datasets" v-if="selectedDataset === 'constituencies'">
            <select v-model="selectedConstituencyIdB" id="selectbox">
                <option :value="null" disabled>Kies een kieskring</option>
                <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
        </div>
    </div>

    <div class="municipalitysets">
        <div class="datasets" v-if="selectedDataset === 'municipalities'">
            <select v-model="selectedMunicipalityIdA" id="selectbox">
                <option :value="null" disabled>Kies een gemeente</option>
                <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
            </select>
        </div>
        <div class="datasets" v-if="selectedDataset === 'municipalities'">
            <select v-model="selectedMunicipalityIdB" id="selectbox">
                <option :value="null" disabled>Kies een gemeente</option>
                <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
            </select>
        </div>

        <Chart
        :dataset="selectedDataset"
        :idA="selectedPartyIdA || selectedCandidateIdA || selectedConstituencyIdA || selectedMunicipalityIdA"
        :idB="selectedPartyIdB || selectedCandidateIdB || selectedConstituencyIdB || selectedMunicipalityIdB"
        :candidates="candidates"
        :constituencies="constituencies"
        :municipalities="municipalities"
        />
    </div>


  <div class="Resultbox">
    <table class="table">
      <thead>
      <tr>
        <th>Partijen</th>
        <th>Kandidaten</th>
        <th>Kieskringen</th>
        <th>Gemeenten</th>
      </tr>
      </thead>
      <tbody>
        <tr v-for="party in parties" :key="party.id">
            <td>{{ party.name }}</td>
            <td>
                <div v-for="candidate in candidates" :key="candidate.id">
                {{ candidate.firstName }}, {{ candidate.lastName }} - {{ candidate.nationalVotes.toLocaleString() }} stemmen
                </div>
            </td>
            <td>
                <div v-for="constituency in constituencies" :key="constituency.id">
                {{ constituency.name }} - {{ constituency.totalCounted }} stemmen
                </div>
            </td>
            <td>
                <div v-for="municipality in municipalities" :key="municipality.id">
                {{ municipality.name }} - {{ municipality.totalCounted }} stemmen
                </div>
            </td>
        </tr>
      </tbody>
    </table>
  </div>

  </body>
</template>

<style scoped>
/* Page */
body {
  background: #f5f7fa;
  font-family: Arial, sans-serif;
  margin: 0;
}

/* Header */
header {
  text-align: center;
  font-size: 2.2rem;
  font-weight: 700;
  margin-top: 30px;
  color: #1a1a1a;
}

/* Top selectors */
.Selectboxes {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin: 30px 0;
}

select {
  padding: 10px 14px;
  border-radius: 12px;
  border: 1px solid #ddd;
  color: #000;
  background-color: #fff;
  font-size: 14px;
  transition: all 0.2s ease;
  cursor: pointer;
}

select option {
  color: #000;
}

select:hover {
  border-color: #999;
}

select:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 2px rgba(0,123,255,0.2);
}

/* Dataset selection rows */
.candidatesets, .partysets, .constituencysets, .municipalitysets {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
}

/* Result box */
.Resultbox {
  display: flex;
  justify-content: center;
  margin: 40px 0;
}

/* Table */
table {
  border-collapse: collapse;
  width: 85%;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0,0,0,0.08);
}

.table th {
  background: #1a1a1a;
  color: #fff;
  padding: 14px;
  font-size: 14px;
  text-transform: uppercase;
}

.table td {
  padding: 12px;
  border-bottom: 1px solid #eee;
  vertical-align: top;
  font-size: 14px;
}

.table tbody tr:hover {
  background-color: #f9f9f9;
}

.table td:first-child {
  font-weight: bold;
  color:#000;
}

.table td div {
  margin-bottom: 6px;
  color: #333;
}
</style>
