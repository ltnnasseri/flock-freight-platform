import { format } from 'date-fns';
import { ArrowUpDown, Package, MapPin, AlertTriangle, Thermometer } from 'lucide-react';
import { useShipments } from '@/hooks/useShipments';
import { ShipmentStatusBadge } from '@/components/common/StatusBadge';
import { LoadingSpinner, TableSkeleton } from '@/components/common/LoadingSpinner';
import type { ShipmentStatus } from '@/types';

interface Props {
  status?: ShipmentStatus;
  shipperId?: string;
}

export function ShipmentList({ status, shipperId }: Props) {
  const { data, isLoading, isError } = useShipments({ status, shipperId, size: 50 });
  const shipments = data?.content ?? [];

  return (
    <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
      {/* Table header */}
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="bg-gray-50 border-b border-gray-200">
              <Th>
                <span className="flex items-center gap-1.5">
                  Reference <ArrowUpDown className="h-3 w-3 text-gray-400" />
                </span>
              </Th>
              <Th>Shipper</Th>
              <Th>Origin → Destination</Th>
              <Th>
                <span className="flex items-center gap-1.5">
                  Weight <ArrowUpDown className="h-3 w-3 text-gray-400" />
                </span>
              </Th>
              <Th>Pickup Window</Th>
              <Th>Delivery Window</Th>
              <Th>Pool</Th>
              <Th>Status</Th>
              <Th>Flags</Th>
            </tr>
          </thead>
          <tbody>
            {isLoading && <TableSkeleton rows={6} cols={9} />}

            {isError && (
              <tr>
                <td colSpan={9} className="px-4 py-12 text-center">
                  <div className="flex flex-col items-center gap-2 text-red-500">
                    <AlertTriangle className="h-8 w-8 opacity-70" />
                    <p className="text-sm font-medium">Failed to load shipments</p>
                  </div>
                </td>
              </tr>
            )}

            {!isLoading && !isError && shipments.length === 0 && (
              <tr>
                <td colSpan={9} className="px-4 py-16 text-center">
                  <div className="flex flex-col items-center gap-2 text-gray-400">
                    <Package className="h-10 w-10 opacity-40" />
                    <p className="text-sm font-medium">No shipments found</p>
                    <p className="text-xs">Create a new shipment to get started.</p>
                  </div>
                </td>
              </tr>
            )}

            {shipments.map((s, idx) => (
              <tr
                key={s.id}
                className={`border-b border-gray-100 hover:bg-blue-50/40 transition-colors ${
                  idx % 2 === 0 ? 'bg-white' : 'bg-gray-50/40'
                }`}
              >
                <Td>
                  <span className="font-mono text-xs font-semibold text-gray-800 bg-gray-100 px-2 py-0.5 rounded">
                    {s.referenceNumber}
                  </span>
                </Td>
                <Td>
                  <span className="text-gray-700 font-medium">{s.shipperName}</span>
                </Td>
                <Td>
                  <div className="flex items-center gap-1.5 text-gray-600">
                    <MapPin className="h-3.5 w-3.5 text-gray-400 shrink-0" />
                    <span className="font-medium">{s.origin.city}, {s.origin.state}</span>
                    <span className="text-gray-300 mx-0.5">→</span>
                    <span className="font-medium">{s.destination.city}, {s.destination.state}</span>
                  </div>
                  <div className="text-xs text-gray-400 mt-0.5 pl-5">
                    {s.origin.zip} → {s.destination.zip}
                  </div>
                </Td>
                <Td>
                  <span className="font-semibold text-gray-800">
                    {s.weightLbs.toLocaleString()}
                  </span>
                  <span className="text-gray-400 text-xs ml-1">lbs</span>
                  {s.palletCount && (
                    <div className="text-xs text-gray-400">{s.palletCount} pallets</div>
                  )}
                </Td>
                <Td>
                  <div className="text-gray-700">{format(new Date(s.pickupWindowStart), 'MMM d, h:mm a')}</div>
                  <div className="text-xs text-gray-400">– {format(new Date(s.pickupWindowEnd), 'h:mm a')}</div>
                </Td>
                <Td>
                  <div className="text-gray-700">{format(new Date(s.deliveryWindowStart), 'MMM d, h:mm a')}</div>
                  <div className="text-xs text-gray-400">– {format(new Date(s.deliveryWindowEnd), 'h:mm a')}</div>
                </Td>
                <Td>
                  {s.poolCode ? (
                    <span className="font-mono text-xs bg-indigo-50 text-indigo-700 border border-indigo-200 px-2 py-0.5 rounded">
                      {s.poolCode}
                    </span>
                  ) : (
                    <span className="text-gray-300 text-xs">—</span>
                  )}
                </Td>
                <Td>
                  <ShipmentStatusBadge status={s.status} />
                </Td>
                <Td>
                  <div className="flex gap-1.5">
                    {s.hazmat && (
                      <span title="Hazmat" className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded text-xs font-semibold bg-red-50 text-red-600 border border-red-200">
                        <AlertTriangle className="h-3 w-3" /> HAZ
                      </span>
                    )}
                    {s.temperatureControlled && (
                      <span title="Temperature Controlled" className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded text-xs font-semibold bg-blue-50 text-blue-600 border border-blue-200">
                        <Thermometer className="h-3 w-3" /> TEMP
                      </span>
                    )}
                    {!s.hazmat && !s.temperatureControlled && <span className="text-gray-300 text-xs">—</span>}
                  </div>
                </Td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Footer */}
      {data && (
        <div className="px-4 py-3 border-t border-gray-100 bg-gray-50 flex items-center justify-between">
          <span className="text-xs text-gray-500">
            Showing <span className="font-semibold text-gray-700">{shipments.length}</span> of{' '}
            <span className="font-semibold text-gray-700">{data.totalElements}</span> shipments
          </span>
          {!data.last && (
            <span className="text-xs text-blue-600 font-medium cursor-pointer hover:underline">
              Load more
            </span>
          )}
        </div>
      )}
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
  return <td className="px-4 py-3.5 align-top">{children}</td>;
}
