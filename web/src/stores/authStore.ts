import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { Role } from '../types';
import type { Account } from '../types';

export const useAuthStore = defineStore('auth', () => {
  const account = ref<Account | null>(null);

  const isLoggedIn = computed(() => !!account.value);
  const isAdmin = computed(() => account.value?.role === Role.ADMIN || account.value?.role === Role.DEV);

  function setAccount(newAccount: Account) {
    account.value = newAccount;
  }

  function clearAccount() {
    account.value = null;
  }

  return { account, isLoggedIn, isAdmin, setAccount, clearAccount };
});
