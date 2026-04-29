import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { poolsApi } from '@/services/api';
import type { PoolingStrategy } from '@/types';

export const POOLS_KEY = 'pools';

export function usePools(params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: [POOLS_KEY, params],
    queryFn: () => poolsApi.list(params),
    staleTime: 20_000,
    refetchInterval: 60_000,
  });
}

export function usePool(id: string) {
  return useQuery({
    queryKey: [POOLS_KEY, id],
    queryFn: () => poolsApi.getById(id),
    enabled: !!id,
  });
}

export function useTriggerPoolingCycle() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (strategy: PoolingStrategy) => poolsApi.triggerCycle(strategy),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [POOLS_KEY] });
      queryClient.invalidateQueries({ queryKey: ['shipments'] });
    },
  });
}
