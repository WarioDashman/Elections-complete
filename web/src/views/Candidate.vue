<script setup lang="ts">
import Candidates from '@/components/Election/Candidates.vue'

const props = defineProps<{
  electionId: string
  partyId: string
}>()
</script>

<template>
  <Candidates :election-id="props.electionId" :party-id="props.partyId" />
</template>

<style scoped></style>
