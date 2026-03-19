import axios from 'axios';
import type { ApiResponse } from '@/types/api';

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  timeout: 30000,
});

export const unwrap = <T,>(response: { data: ApiResponse<T> }): T => response.data.data;
