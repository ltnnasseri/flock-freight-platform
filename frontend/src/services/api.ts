import axios, { AxiosError } from 'axios';
import type {
  CreateShipmentRequest,
  PagedResponse,
  PoolingCycleResult,
  PoolingStrategy,
  PoolResponse,
  ShipmentResponse,
  ShipmentStatus,
} from '@/types';

const BASE_URL = import.meta.env.VITE_API_URL ?? '/api/v1';

export const apiClient = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15_000,
});

// Request interceptor: attach auth token when available
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('auth_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Response interceptor: normalise error shape
apiClient.interceptors.response.use(
  (res) => res,
  (error: AxiosError) => {
    const detail = (error.response?.data as { detail?: string })?.detail;
    return Promise.reject(new Error(detail ?? error.message));
  }
);

// -------------------------------------------------------
// Shipments API
// -------------------------------------------------------

export const shipmentsApi = {
  create: (data: CreateShipmentRequest) =>
    apiClient.post<ShipmentResponse>('/shipments', data).then((r) => r.data),

  getById: (id: string) =>
    apiClient.get<ShipmentResponse>(`/shipments/${id}`).then((r) => r.data),

  getByReference: (ref: string) =>
    apiClient.get<ShipmentResponse>(`/shipments/reference/${ref}`).then((r) => r.data),

  list: (params: { status?: ShipmentStatus; shipperId?: string; page?: number; size?: number }) =>
    apiClient
      .get<PagedResponse<ShipmentResponse>>('/shipments', { params })
      .then((r) => r.data),

  updateStatus: (id: string, status: ShipmentStatus, changedBy?: string) =>
    apiClient
      .patch<ShipmentResponse>(`/shipments/${id}/status`, null, {
        params: { status, changedBy },
      })
      .then((r) => r.data),

  cancel: (id: string, reason?: string) =>
    apiClient.delete(`/shipments/${id}`, { params: { reason } }),
};

// -------------------------------------------------------
// Pools API
// -------------------------------------------------------

export const poolsApi = {
  getById: (id: string) =>
    apiClient.get<PoolResponse>(`/pools/${id}`).then((r) => r.data),

  list: (params?: { page?: number; size?: number }) =>
    apiClient.get<PagedResponse<PoolResponse>>('/pools', { params }).then((r) => r.data),

  triggerCycle: (strategy: PoolingStrategy = 'GEOGRAPHIC') =>
    apiClient
      .post<PoolingCycleResult>('/pools/cycle', null, { params: { strategy } })
      .then((r) => r.data),

  confirm: (id: string) =>
    apiClient.post<PoolResponse>(`/pools/${id}/confirm`).then((r) => r.data),

  dissolve: (id: string) =>
    apiClient.post<PoolResponse>(`/pools/${id}/dissolve`).then((r) => r.data),
};
