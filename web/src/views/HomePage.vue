<script setup lang="ts">
import Elections from '../components/Election/Elections.vue';
import Parties from '../components/Election/Parties.vue';
import Candidates from '../components/Election/Candidates.vue';
import ConstituencyVotes from '../components/Election/ConstituencyVotes.vue';
import MunicipalityVotes from '../components/Election/MunicipalityVotes.vue';
import Votes from '../components/Election/Votes.vue';
import VotingGuide from '../components/Election/VotingGuide.vue';
import NavBarComponent from '../components/Layout/NavBarComponent.vue';
import FooterComponent from '../components/Layout/FooterComponent.vue';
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
