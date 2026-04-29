import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { shipmentsApi } from '@/services/api';
import type { CreateShipmentRequest, ShipmentStatus } from '@/types';

export const SHIPMENTS_KEY = 'shipments';

export function useShipments(params?: {
  status?: ShipmentStatus;
  shipperId?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: [SHIPMENTS_KEY, params],
    queryFn: () => shipmentsApi.list(params ?? {}),
    staleTime: 30_000,
  });
}

export function useShipment(id: string) {
  return useQuery({
    queryKey: [SHIPMENTS_KEY, id],
    queryFn: () => shipmentsApi.getById(id),
    enabled: !!id,
  });
}

export function useCreateShipment() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (data: CreateShipmentRequest) => shipmentsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [SHIPMENTS_KEY] });
    },
  });
}

export function useUpdateShipmentStatus() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status, changedBy }: { id: string; status: ShipmentStatus; changedBy?: string }) =>
      shipmentsApi.updateStatus(id, status, changedBy),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [SHIPMENTS_KEY] });
    },
  });
}
