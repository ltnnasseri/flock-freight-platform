import { useState } from 'react';
import { format } from 'date-fns';
import {
  Truck, Zap, RefreshCw, ChevronDown, ChevronRight,
  CheckCircle2, XCircle, Layers, AlertTriangle, BarChart3
} from 'lucide-react';
import { usePools, useTriggerPoolingCycle } from '@/hooks/usePools';
import { PoolStatusBadge, ShipmentStatusBadge } from '@/components/common/StatusBadge';
import { LoadingSpinner, TableSkeleton } from '@/components/common/LoadingSpinner';
import type { PoolResponse } from '@/types';

export function PoolDashboard() {
  const { data, isLoading, refetch } = usePools({ size: 50 });
  const { mutate: triggerCycle, isPending: isCycling, data: cycleResult, error: cycleError } = useTriggerPoolingCycle();
  const [expandedPool, setExpandedPool] = useState<string | null>(null);

  const pools = data?.content ?? [];

  return (
    <div className="space-y-6">
      {/* Action bar */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <button
            onClick={() => refetch()}
            className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900 border border-gray-200 bg-white hover:bg-gray-50 px-3.5 py-2 rounded-lg transition-colors shadow-sm"
          >
            <RefreshCw className="h-4 w-4" /> Refresh
          </button>
          <button
            onClick={() => triggerCycle('GEOGRAPHIC')}
            disabled={isCycling}
            className="flex items-center gap-2 text-sm font-semibold bg-blue-600 text-white hover:bg-blue-700 disabled:opacity-60 disabled:cursor-not-allowed px-4 py-2 rounded-lg transition-colors shadow-sm shadow-blue-200"
          >
            <Zap className="h-4 w-4" />
            {isCycling ? 'Running Cycle…' : 'Run Pooling Cycle'}
          </button>
        </div>
        <div className="text-sm text-gray-500">
          <span className="font-semibold text-gray-800">{data?.totalElements ?? 0}</span> pools total
        </div>
      </div>

      {/* Error banner */}
      {cycleError && (
        <div className="flex items-start gap-3 bg-red-50 border border-red-200 rounded-xl px-4 py-3.5 text-sm text-red-700">
          <AlertTriangle className="h-4 w-4 shrink-0 mt-0.5" />
          <div>
            <p className="font-semibold">Pooling cycle failed</p>
            <p className="text-red-600 mt-0.5">{(cycleError as Error).message}</p>
          </div>
        </div>
      )}

      {/* Cycle result banner */}
      {cycleResult && (
        <div className={`flex items-center gap-4 rounded-xl border px-5 py-4 text-sm ${
          cycleResult.poolsCreated > 0
            ? 'bg-emerald-50 border-emerald-200'
            : 'bg-blue-50 border-blue-200'
        }`}>
          {cycleResult.poolsCreated > 0
            ? <CheckCircle2 className="h-5 w-5 text-emerald-500 shrink-0" />
            : <BarChart3 className="h-5 w-5 text-blue-400 shrink-0" />}
          <div className="flex flex-wrap gap-x-6 gap-y-1">
            <Stat label="Pools Created" value={cycleResult.poolsCreated} highlight={cycleResult.poolsCreated > 0} />
            <Stat label="Shipments Pooled" value={cycleResult.shipmentsPooled} highlight={cycleResult.shipmentsPooled > 0} />
            <Stat label="Unmatched" value={cycleResult.shipmentsUnmatched} />
            {cycleResult.poolsCreated > 0 && (
              <Stat label="Avg Efficiency" value={`${(cycleResult.averageEfficiency * 100).toFixed(1)}%`} highlight />
            )}
          </div>
        </div>
      )}

      {/* Pools table */}
      <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-gray-50 border-b border-gray-200">
                <th className="w-10 px-4 py-3" />
                <Th>Pool Code</Th>
                <Th>Status</Th>
                <Th>Shipments</Th>
                <Th>Total Weight</Th>
                <Th>Efficiency</Th>
                <Th>Distance</Th>
                <Th>Carrier</Th>
                <Th>Created</Th>
                <Th>Actions</Th>
              </tr>
            </thead>
            <tbody>
              {isLoading && <TableSkeleton rows={4} cols={10} />}

              {!isLoading && pools.length === 0 && (
                <tr>
                  <td colSpan={10} className="px-4 py-16 text-center">
                    <div className="flex flex-col items-center gap-2 text-gray-400">
                      <Layers className="h-10 w-10 opacity-40" />
                      <p className="text-sm font-medium">No pools yet</p>
                      <p className="text-xs">Run a pooling cycle to match pending shipments.</p>
                    </div>
                  </td>
                </tr>
              )}

              {pools.map((pool, idx) => (
                <>
                  <tr
                    key={pool.id}
                    onClick={() => setExpandedPool(expandedPool === pool.id ? null : pool.id)}
                    className={`border-b border-gray-100 cursor-pointer transition-colors ${
                      expandedPool === pool.id
                        ? 'bg-blue-50'
                        : idx % 2 === 0
                          ? 'bg-white hover:bg-gray-50/60'
                          : 'bg-gray-50/40 hover:bg-gray-50'
                    }`}
                  >
                    <td className="px-4 py-3.5 w-10">
                      {expandedPool === pool.id
                        ? <ChevronDown className="h-4 w-4 text-blue-500" />
                        : <ChevronRight className="h-4 w-4 text-gray-400" />}
                    </td>
                    <Td>
                      <span className="font-mono text-xs font-bold text-gray-800 bg-gray-100 px-2 py-0.5 rounded">
                        {pool.poolCode}
                      </span>
                    </Td>
                    <Td><PoolStatusBadge status={pool.status} /></Td>
                    <Td>
                      <div className="flex items-center gap-1.5">
                        <div className="flex gap-0.5">
                          {Array.from({ length: 3 }).map((_, i) => (
                            <div
                              key={i}
                              className={`h-4 w-1.5 rounded-sm ${
                                i < pool.shipmentCount ? 'bg-blue-500' : 'bg-gray-200'
                              }`}
                            />
                          ))}
                        </div>
                        <span className="font-semibold text-gray-800">{pool.shipmentCount}</span>
                        <span className="text-gray-400">/ 3</span>
                      </div>
                    </Td>
                    <Td>
                      {pool.totalWeightLbs
                        ? <><span className="font-semibold text-gray-800">{pool.totalWeightLbs.toLocaleString()}</span><span className="text-gray-400 text-xs ml-1">lbs</span></>
                        : <span className="text-gray-300">—</span>}
                    </Td>
                    <Td>
                      {pool.efficiencyScore != null ? (
                        <div className="flex items-center gap-2">
                          <div className="flex-1 bg-gray-200 rounded-full h-1.5 w-16">
                            <div
                              className={`h-1.5 rounded-full ${
                                pool.efficiencyScore >= 0.7 ? 'bg-emerald-500'
                                : pool.efficiencyScore >= 0.4 ? 'bg-amber-400'
                                : 'bg-red-400'
                              }`}
                              style={{ width: `${Math.round(pool.efficiencyScore * 100)}%` }}
                            />
                          </div>
                          <span className="text-xs font-semibold text-gray-700">
                            {(pool.efficiencyScore * 100).toFixed(0)}%
                          </span>
                        </div>
                      ) : <span className="text-gray-300">—</span>}
                    </Td>
                    <Td>
                      {pool.routeDistanceMiles
                        ? <><span className="font-semibold text-gray-800">{Math.round(pool.routeDistanceMiles)}</span><span className="text-gray-400 text-xs ml-1">mi</span></>
                        : <span className="text-gray-300">—</span>}
                    </Td>
                    <Td>
                      {pool.carrierName
                        ? <span className="text-gray-700 font-medium">{pool.carrierName}</span>
                        : <span className="text-gray-300 text-xs italic">Unassigned</span>}
                    </Td>
                    <Td>
                      <span className="text-gray-500 text-xs">
                        {format(new Date(pool.createdAt), 'MMM d, h:mm a')}
                      </span>
                    </Td>
                    <Td>
                      <div className="flex gap-1.5" onClick={e => e.stopPropagation()}>
                        {pool.status === 'FORMING' && (
                          <ActionBtn variant="success" label="Confirm">
                            <CheckCircle2 className="h-3.5 w-3.5" />
                          </ActionBtn>
                        )}
                        {pool.status === 'FORMING' && (
                          <ActionBtn variant="danger" label="Dissolve">
                            <XCircle className="h-3.5 w-3.5" />
                          </ActionBtn>
                        )}
                      </div>
                    </Td>
                  </tr>

                  {/* Expanded shipments sub-table */}
                  {expandedPool === pool.id && pool.shipments.length > 0 && (
                    <tr key={`${pool.id}-expanded`} className="bg-blue-50/60">
                      <td colSpan={10} className="px-8 py-0">
                        <div className="border border-blue-200 rounded-lg overflow-hidden my-3">
                          <table className="w-full text-xs">
                            <thead>
                              <tr className="bg-blue-100/70 border-b border-blue-200">
                                <th className="px-3 py-2 text-left font-semibold text-blue-700 uppercase tracking-wider">Reference</th>
                                <th className="px-3 py-2 text-left font-semibold text-blue-700 uppercase tracking-wider">Route</th>
                                <th className="px-3 py-2 text-left font-semibold text-blue-700 uppercase tracking-wider">Weight</th>
                                <th className="px-3 py-2 text-left font-semibold text-blue-700 uppercase tracking-wider">Pickup</th>
                                <th className="px-3 py-2 text-left font-semibold text-blue-700 uppercase tracking-wider">Status</th>
                              </tr>
                            </thead>
                            <tbody>
                              {pool.shipments.map((s, i) => (
                                <tr key={s.id} className={`border-b border-blue-100 last:border-0 ${i % 2 === 0 ? 'bg-white/60' : 'bg-blue-50/40'}`}>
                                  <td className="px-3 py-2.5">
                                    <span className="font-mono font-semibold text-gray-700">{s.referenceNumber}</span>
                                  </td>
                                  <td className="px-3 py-2.5 text-gray-600">
                                    {s.origin.city}, {s.origin.state} → {s.destination.city}, {s.destination.state}
                                  </td>
                                  <td className="px-3 py-2.5 text-gray-700 font-semibold">
                                    {s.weightLbs.toLocaleString()} lbs
                                  </td>
                                  <td className="px-3 py-2.5 text-gray-500">
                                    {format(new Date(s.pickupWindowStart), 'MMM d, h:mm a')}
                                  </td>
                                  <td className="px-3 py-2.5">
                                    <ShipmentStatusBadge status={s.status} />
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      </td>
                    </tr>
                  )}
                </>
              ))}
            </tbody>
          </table>
        </div>

        {data && (
          <div className="px-4 py-3 border-t border-gray-100 bg-gray-50">
            <span className="text-xs text-gray-500">
              Showing <span className="font-semibold text-gray-700">{pools.length}</span> of{' '}
              <span className="font-semibold text-gray-700">{data.totalElements}</span> pools
            </span>
          </div>
        )}
      </div>
    </div>
  );
}

function Th({ children }: { children: React.ReactNode }) {
  return (
    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider whitespace-nowrap">
      {children}
    </th>
  );
}

function Td({ children }: { children: React.ReactNode }) {
  return <td className="px-4 py-3.5 align-middle">{children}</td>;
}

function ActionBtn({ children, variant, label }: { children: React.ReactNode; variant: 'success' | 'danger'; label: string }) {
  const styles = variant === 'success'
    ? 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100'
    : 'bg-red-50 text-red-600 border-red-200 hover:bg-red-100';
  return (
    <button className={`flex items-center gap-1 px-2 py-1 rounded border text-xs font-semibold transition-colors ${styles}`}>
      {children} {label}
    </button>
  );
}

function Stat({ label, value, highlight = false }: { label: string; value: string | number; highlight?: boolean }) {
  return (
    <div>
      <span className="text-gray-500 mr-1">{label}:</span>
      <span className={`font-bold ${highlight ? 'text-emerald-700' : 'text-gray-700'}`}>{value}</span>
    </div>
  );
}
