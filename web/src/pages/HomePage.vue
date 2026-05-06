<script setup lang="ts">
import ElectionsList from '../components/ElectionsList.vue';
import PartiesList from '../components/PartiesList.vue';
import CandidatesList from '../components/CandidatesList.vue';
import ConstituencyVotes from '../components/ConstituencyVotes.vue';
import MunicipalityVotes from '../components/MunicipalityVotes.vue';
import VotesList from '../components/VotesList.vue';
import VotingGuide from '../components/VotingGuide.vue';
</script>

<template>
  <h1>Election Results</h1>
  <br>
  <ElectionsList />
  <PartiesList />
  <CandidatesList />
  <ConstituencyVotes />
  <MunicipalityVotes />
  <VotesList />
  <VotingGuide />
</template>

<style scoped>
header {
  line-height: 1.5;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

</style>
