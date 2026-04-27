import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { Role } from '../types';
import type { Account } from '../types';

const ACCOUNT_KEY = 'auth_account';

export const useAuthStore = defineStore('auth', () => {
  const account = ref<Account | null>(
    JSON.parse(localStorage.getItem(ACCOUNT_KEY) ?? 'null')
  );

  const isLoggedIn = computed(() => !!account.value);
  const isAdmin = computed(() => account.value?.role === Role.ADMIN);

  function setAccount(newAccount: Account) {
    account.value = newAccount;
    localStorage.setItem(ACCOUNT_KEY, JSON.stringify(newAccount));
  }

  function clearAccount() {
    account.value = null;
    localStorage.removeItem(ACCOUNT_KEY);
  }

  return { account, isLoggedIn, isAdmin, setAccount, clearAccount };
});
