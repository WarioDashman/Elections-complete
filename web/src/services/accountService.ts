import api from './api'
import type { Account } from '../types';

export async function login(email: string, password: string): Promise<Account> {
  const response = await api.post('/authentication/login', { email, password });
  return response.data as Account;
}

export async function register(name: string, email: string, password: string): Promise<Account> {
  const response = await api.post('/authentication/register', { name, email, password });
  return response.data as Account;
}

export async function logout(): Promise<void> {
  await api.post('/authentication/logout');
}
