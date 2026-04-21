<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()

type Party = {
  id: string
  name: string
  logoUrl: string
}

defineProps<{
  party: Party
}>()

function goToParty(id: string) {
  router.push({ name: 'PartyDetail', params: { id } })
}
</script>

<template>
  <button class="card" type="button">
    <div class="logoWrap">
      <img class="logo" :src="party.logoUrl" :alt="party.name" />
    </div>
    <div class="name">{{ party.name }}</div>
  </button>
</template>

<style scoped></style>
