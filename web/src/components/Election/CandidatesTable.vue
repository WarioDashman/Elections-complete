<script setup lang="ts">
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

defineProps<{
  candidates: Candidate[]
  loading: boolean
  error: string | null
}>()

function fullName(candidate: Candidate) {
  return (
    [candidate.firstName, candidate.lastName].filter(Boolean).join(' ').trim() ||
    `Kandidaat ${candidate.listPosition}`
  )
}

function formatVotes(votes?: number) {
  return typeof votes === 'number' ? votes.toLocaleString('nl-NL') : '—'
}
</script>

<template>
  <section class="candidatesCard">
    <div class="headerRow">
      <h2 class="h2">Kandidatenlijst</h2>
      <span v-if="loading" class="hint">Laden…</span>
    </div>

    <p v-if="error" class="errorBox">{{ error }}</p>

    <table class="table">
      <thead>
        <tr>
          <th>Positie</th>
          <th>Naam</th>
          <th>Resultaat 2023</th>
          <th>Resultaat 2021</th>
        </tr>
      </thead>

      <tbody>
        <tr v-for="candidate in candidates" :key="candidate.id">
          <td>{{ candidate.listPosition }}</td>
          <td>
            <div class="candidateName">{{ fullName(candidate) }}</div>
            <div class="candidateMeta" v-if="candidate.ranking">Rang: {{ candidate.ranking }}</div>
          </td>
          <td class="votesCell">
            {{ formatVotes(candidate.result2023 ?? candidate.nationalVotes) }}
          </td>
          <td class="votesCell">{{ formatVotes(candidate.result2021) }}</td>
        </tr>

        <tr v-if="!loading && candidates.length === 0">
          <td colspan="4" class="empty">Geen kandidaten gevonden voor deze partij.</td>
        </tr>
      </tbody>
    </table>

    <p class="note">
      De kandidaten worden gesorteerd op basis van de resultaten uit 2023. Beide jaren (2021 en
      2023) tonen de totale nationale stemmen per kandidaat.
    </p>
  </section>
</template>

<style scoped>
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
</style>
