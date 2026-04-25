import axios from 'axios';
import type { Account } from '../types';

const api = axios.create({
  baseURL: 'http://localhost:8081',
  headers: { 'Content-Type': 'application/json' },
  withCredentials: true, // sends the HttpOnly jwt_token cookie on every request
});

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
