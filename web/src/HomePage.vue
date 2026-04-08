<script setup lang="ts">
import Elections from './components/Elections.vue';
import Parties from './components/Parties.vue';
import Candidates from './components/Candidates.vue';
import ConstituencyVotes from './components/ConstituencyVotes.vue';
import MunicipalityVotes from './components/MunicipalityVotes.vue';
import Votes from './components/Votes.vue';
import VotingGuide from './components/VotingGuide.vue';
import NavBarComponent from './components/NavBarComponent.vue';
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
  <router-view />
</template>

<style scoped>
header {
  line-height: 1.5;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: calc(var(--section-gap) / 2);
  }

  .logo {
    margin: 0 2rem 0 0;
  }

  header .wrapper {
    display: flex;
    place-items: flex-start;
    flex-wrap: wrap;
  }
}
</style>
