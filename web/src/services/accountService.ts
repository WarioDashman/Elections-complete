import axios from 'axios';
import type { Account } from '../types';

const api = axios.create({
  baseURL: 'http://localhost:8081',
  headers: { 'Content-Type': 'application/json' },
});

export const TOKEN_KEY = 'jwt_token';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function saveToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

export function isLoggedIn(): boolean {
  return !!getToken();
}

export async function login(email: string, password: string): Promise<Account> {
  const response = await api.post('/authentication/login', { email, password });
  const token = response.headers['authorization']?.replace('Bearer ', '') ?? '';
  saveToken(token);
  return response.data as Account;
}

export async function register(name: string, email: string, password: string): Promise<Account> {
  const response = await api.post('/authentication/register', { name, email, password });
  const token = response.headers['authorization']?.replace('Bearer ', '') ?? '';
  saveToken(token);
  return response.data as Account;
}
