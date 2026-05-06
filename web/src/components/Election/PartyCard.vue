<script setup lang="ts">
import PartyLogo from '@/components/Election/PartyLogo.vue'
type Party = {
  id: string
  name: string
  logoUrl: string
}

const props = defineProps<{
  party: Party
}>()


</script>

<template>
  <RouterLink class="link" :to="{ name: 'PartyDetail', params: { id: props.party.id } }">
    <PartyLogo :name="party.name" :logo-url="party.logoUrl" />
  </RouterLink>
</template>

<style scoped>
.card {
  display: grid;
  gap: 6px;
  padding: 10px;
  border: 1px solid #c7cbd1;
  background: #f6f7f9;
  text-decoration: none;
  color: inherit;
}

.card:link,
.card:visited {
  color: #111827; /* keep same color after navigation state */
}

.logoWrap {
  min-height: 100px;
  min-width: 50px;
  display: grid;
  place-items: center;
  background: #fff;
}

.logo {
  max-width: 70%;
  max-height: 70%;
  object-fit: contain;
}

.name {
  margin-top: 4px;
  text-align: center;
  font-weight: 600;
  font-size: 0.95rem;
  line-height: 1.2;
}
</style>
