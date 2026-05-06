<template>
  <section>
    <h2>Kandidaten</h2>

    <div v-if="loading">Laden…</div>
    <p v-else-if="error" style="color: red;">{{ error }}</p>

    <table v-else-if="candidates.length > 0">
      <thead>
        <tr>
          <th>Positie</th>
          <th>Naam</th>
          <th>Partij</th>
          <th>Stemmen 2023</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="candidate in candidates" :key="candidate.id">
          <td>{{ candidate.listPosition }}</td>
          <td>{{ candidate.firstName }} {{ candidate.lastName }}</td>
          <td>{{ candidate.partyName ?? '—' }}</td>
          <td>{{ candidate.nationalVotes?.toLocaleString('nl-NL') ?? '—' }}</td>
        </tr>
      </tbody>
    </table>

    <p v-else>Geen kandidaten gevonden.</p>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Candidate } from '@/types'
import { getCandidatesByParty } from '@/services/candidateService'

const props = defineProps<{
  electionId: string
  partyId: string
}>()

const candidates = ref<Candidate[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

onMounted(async () => {
  loading.value = true
  try {
    candidates.value = await getCandidatesByParty(props.electionId, props.partyId)
  } catch (err) {
    error.value = 'Kon kandidaten niet laden.'
    console.error(err)
  } finally {
    loading.value = false
  }
})
</script>
