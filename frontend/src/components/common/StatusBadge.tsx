import type { PoolStatus, ShipmentStatus } from '@/types';

const SHIPMENT_STYLES: Record<ShipmentStatus, { dot: string; bg: string; text: string; label: string }> = {
  PENDING:     { dot: 'bg-amber-400',   bg: 'bg-amber-50',   text: 'text-amber-700',  label: 'Pending' },
  POOLING:     { dot: 'bg-blue-400',    bg: 'bg-blue-50',    text: 'text-blue-700',   label: 'Pooling' },
  POOLED:      { dot: 'bg-indigo-400',  bg: 'bg-indigo-50',  text: 'text-indigo-700', label: 'Pooled' },
  ASSIGNED:    { dot: 'bg-violet-400',  bg: 'bg-violet-50',  text: 'text-violet-700', label: 'Assigned' },
  PICKED_UP:   { dot: 'bg-orange-400',  bg: 'bg-orange-50',  text: 'text-orange-700', label: 'Picked Up' },
  IN_TRANSIT:  { dot: 'bg-cyan-400',    bg: 'bg-cyan-50',    text: 'text-cyan-700',   label: 'In Transit' },
  DELIVERED:   { dot: 'bg-emerald-400', bg: 'bg-emerald-50', text: 'text-emerald-700',label: 'Delivered' },
  CANCELLED:   { dot: 'bg-red-400',     bg: 'bg-red-50',     text: 'text-red-700',    label: 'Cancelled' },
};

const POOL_STYLES: Record<PoolStatus, { dot: string; bg: string; text: string; label: string }> = {
  FORMING:    { dot: 'bg-amber-400',   bg: 'bg-amber-50',   text: 'text-amber-700',   label: 'Forming' },
  CONFIRMED:  { dot: 'bg-blue-400',    bg: 'bg-blue-50',    text: 'text-blue-700',    label: 'Confirmed' },
  ASSIGNED:   { dot: 'bg-violet-400',  bg: 'bg-violet-50',  text: 'text-violet-700',  label: 'Assigned' },
  IN_TRANSIT: { dot: 'bg-cyan-400',    bg: 'bg-cyan-50',    text: 'text-cyan-700',    label: 'In Transit' },
  COMPLETED:  { dot: 'bg-emerald-400', bg: 'bg-emerald-50', text: 'text-emerald-700', label: 'Completed' },
  DISSOLVED:  { dot: 'bg-gray-300',    bg: 'bg-gray-50',    text: 'text-gray-500',    label: 'Dissolved' },
};

export function ShipmentStatusBadge({ status }: { status: ShipmentStatus }) {
  const s = SHIPMENT_STYLES[status];
  return (
    <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold ${s.bg} ${s.text} ring-1 ring-inset ring-current/10`}>
      <span className={`w-1.5 h-1.5 rounded-full ${s.dot}`} />
      {s.label}
    </span>
  );
}

export function PoolStatusBadge({ status }: { status: PoolStatus }) {
  const s = POOL_STYLES[status];
  return (
    <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold ${s.bg} ${s.text} ring-1 ring-inset ring-current/10`}>
      <span className={`w-1.5 h-1.5 rounded-full ${s.dot}`} />
      {s.label}
    </span>
  );
}
