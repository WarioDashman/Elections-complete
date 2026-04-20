<script setup lang="ts">
import Elections from '../components/Elections.vue';
import Parties from '../components/PartiesComponent.vue';
import Candidates from '../components/CandidatesComponent.vue';
import ConstituencyVotes from '../components/ConstituencyVotes.vue';
import MunicipalityVotes from '../components/MunicipalityVotes.vue';
import Votes from '../components/Votes.vue';
import VotingGuide from '../components/VotingGuide.vue';
import NavBarComponent from '../components/NavBarComponent.vue';
import FooterComponent from '../components/FooterComponent.vue';
</script>

<template>
  <NavBarComponent />
  <h1>Election Results</h1>
  <br>
  <Elections />
  <Parties />
  <Candidates />
  <ConstituencyVotes />
  <MunicipalityVotes />
  <Votes />
  <VotingGuide />
  <FooterComponent />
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
