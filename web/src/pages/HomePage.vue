<script setup lang="ts">
import Elections from '../components/Elections.vue';
import Parties from '../components/Parties.vue';
import Candidates from '../components/Candidates.vue';
import ConstituencyVotes from '../components/ConstituencyVotes.vue';
import MunicipalityVotes from '../components/MunicipalityVotes.vue';
import Votes from '../components/Votes.vue';
import VotingGuide from '../components/VotingGuide.vue';
import NavBarComponent from '../components/NavBarComponent.vue';
import FooterComponent from '../components/FooterComponent.vue';
import Map from '../components/MapComponent.vue';

</script>

<template>
<Map/>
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
