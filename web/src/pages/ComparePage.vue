<script setup lang="ts">

import FooterComponent from '../components/FooterComponent.vue';
import { ref, onMounted } from "vue";
import { getAllParties } from "@/services/partyService";
import { getCandidatesByParty } from "@/services/candidateService";
import { getAllConstituencies } from "@/services/constituencyService";
import { getAllMunicipalities } from "@/services/municipalityService";
import type { Candidate, Party, Constituency, Municipality } from '@/types';

const parties = ref<Party[]>([]);

onMounted(async () => {
  try {
    const data = await getAllParties("TK2023");
    parties.value = data;
  } catch (err) {
    console.error("Failed to load parties:", err);
  }
});

const candidates = ref<Candidate[]>([]);

onMounted(async () => {
  try {
    const data = await getCandidatesByParty("TK2023", "VVD");
    candidates.value = data;
  } catch (err) {
    console.error("Failed to load candidates:", err);
  }
});

const constituencies = ref<Constituency[]>([]);

onMounted(async () => {
  try {
    const data = await getAllConstituencies();
    constituencies.value = data;
  } catch (err) {
    console.error("Failed to load constituencies:", err);
  }
});

const municipalities = ref<Municipality[]>([]);

onMounted(async () => {
  try {
    const data = await getAllMunicipalities();
    municipalities.value = data;
  } catch (err) {
    console.error("Failed to load municipality data:", err);
  }
});


const selectedYear = ref("empty");
const selectedDataset = ref("empty");

const selectedCandidateIdA = ref(null);
const selectedCandidateIdB = ref(null);

const selectedConstituencyIdA = ref(null);
const selectedConstituencyIdB = ref(null);

const selectedMunicipalityIdA = ref(null);
const selectedMunicipalityIdB = ref(null);


const selectedPartyIdA = ref(null);
const selectedPartyIdB = ref(null);
</script>

<template>
  <body>
  <header>Vergelijk Resultaten</header>
    <div class ="Selectboxes">
        <select v-model="selectedYear">
        <option value="" disabled selected>Kies het jaar</option>
        <option value="2025">2025</option>
        <option value="2023">2023</option>
        <option value="2021">2021</option>
        </select>

        <select v-model="selectedDataset">
        <option value="" disabled selected>Wat wil je vergelijken?</option>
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
            <option value="" disabled selected>Kies een partij</option>
                <Parties/>
            </select>
        </div>

        <div class="datasets" v-if="selectedDataset === 'parties'">
            <select v-model="selectedPartyIdB" id="selectbox">
                <option value="" disabled selected>Kies een partij</option>
                <Parties/>
            </select>
        </div>
    </div>

    <div class="candidatesets">
        <div class="datasets" v-if="selectedDataset === 'candidates'">
            <select v-model="selectedCandidateIdA" id="selectbox">
            <option value="" disabled selected>Kies een kandidaat</option>
                <Candidates/>
            </select>
        </div>

        <div class="datasets" v-if="selectedDataset === 'candidates'">
            <select v-model="selectedCandidateIdB" id="selectbox">
                <option value="" disabled selected>Kies een kandidaat</option>
                <Candidates/>
            </select>
        </div>
    </div>

    <div class="constituencysets">
        <div class="datasets" v-if="selectedDataset === 'constituencies'">
            <select v-model="selectedConstituencyIdA" id="selectbox">
            <option value="" disabled selected>Kies een kieskring</option>
                <Constituencies/>
            </select>
        </div>

        <div class="datasets" v-if="selectedDataset === 'constituencies'">
            <select v-model="selectedConstituencyIdB" id="selectbox">
                <option value="" disabled selected>Kies een kieskring</option>
                <Constituencies/>
            </select>
        </div>
    </div>

    <div class="municipalitysets">
        <div class="datasets" v-if="selectedDataset === 'municipalities'">
            <select v-model="selectedMunicipalityIdA" id="selectbox">
            <option value="" disabled selected>Kies een gemeente</option>
                <Municipalities/>
            </select>
        </div>

        <div class="datasets" v-if="selectedDataset === 'municipalities'">
            <select v-model="selectedMunicipalityIdB" id="selectbox">
                <option value="" disabled selected>Kies een gemeente</option>
                <Municipalities/>
            </select>
        </div>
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
      <td style="font-weight: bold;">{{ party.id }}</td>
      <td>
        <div v-for="candidate in candidates" :key="candidate.id">
          {{ candidate.firstName }}, {{ candidate.lastName }} - {{ candidate.nationalVotes.toLocaleString() }} stemmen
        </div>
      </td>
      <td>
        <div v-for="constituency in constituencies" :key="constituency.id">
          {{ constituency.name }} - {{ constituency.totalCounted}} stemmen
        </div>
      </td>
      <td>
        <div v-for="municipality in municipalities" :key="municipality.id">
          {{ municipality.name }} - {{ municipality.totalCounted}} stemmen
        </div>
      </td>
    </tr>
      </tbody>
    </table>
  </div>

  <FooterComponent />
  </body>
</template>

<style scoped>
header {
  display: flex;
  justify-content: center;
  font-size: 2rem;
  font-weight: bold;
  line-height: 1.5;
  color: #000;
}

body {
    background-color: var(--color-gray-100);
}

.Selectboxes {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin: 20px 0 50px 0;
}

.Resultbox {
  display: flex;
  justify-content: center;
  gap: 50px;
  margin: 50px 0 50px 0;
}

.row-parties, .row-candidates {
  border: 1px solid #ccc;
}

table {
  border-collapse: collapse;
  width: 80%;
}

.table th {
  background-color: #000;
}

select {
  border-radius: 10px;
  padding: 5px;
  background-color: #000;
}

option {
  color: #fff;
}

.candidatesets, .partysets, .constituencysets, .municipalitysets {
  display: flex;
  justify-content: center;
  gap: 20px;

}
</style>
