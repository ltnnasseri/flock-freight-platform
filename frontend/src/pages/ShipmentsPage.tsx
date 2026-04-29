import { useState } from 'react';
import { Plus, X, Package, Filter } from 'lucide-react';
import { ShipmentList } from '@/components/shipment/ShipmentList';
import { ShipmentForm } from '@/components/shipment/ShipmentForm';
import type { ShipmentStatus } from '@/types';

const STATUS_FILTERS: Array<{ label: string; value: ShipmentStatus | undefined; color: string }> = [
  { label: 'All',        value: undefined,     color: 'bg-gray-100 text-gray-700 hover:bg-gray-200' },
  { label: 'Pending',    value: 'PENDING',     color: 'bg-amber-50 text-amber-700 border border-amber-200 hover:bg-amber-100' },
  { label: 'Pooling',    value: 'POOLING',     color: 'bg-blue-50 text-blue-700 border border-blue-200 hover:bg-blue-100' },
  { label: 'Pooled',     value: 'POOLED',      color: 'bg-indigo-50 text-indigo-700 border border-indigo-200 hover:bg-indigo-100' },
  { label: 'In Transit', value: 'IN_TRANSIT',  color: 'bg-cyan-50 text-cyan-700 border border-cyan-200 hover:bg-cyan-100' },
  { label: 'Delivered',  value: 'DELIVERED',   color: 'bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-100' },
  { label: 'Cancelled',  value: 'CANCELLED',   color: 'bg-red-50 text-red-700 border border-red-200 hover:bg-red-100' },
];

export function ShipmentsPage() {
  const [activeFilter, setActiveFilter] = useState<ShipmentStatus | undefined>(undefined);
  const [showForm, setShowForm] = useState(false);

  return (
    <div className="space-y-6">
      {/* Page header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Shipments</h1>
          <p className="text-sm text-gray-500 mt-1">Manage and track all freight shipment requests</p>
        </div>
        <button
          onClick={() => setShowForm(!showForm)}
          className={`flex items-center gap-2 text-sm font-semibold px-4 py-2.5 rounded-lg transition-all shadow-sm ${
            showForm
              ? 'bg-gray-100 text-gray-700 hover:bg-gray-200'
              : 'bg-blue-600 text-white hover:bg-blue-700 shadow-blue-200'
          }`}
        >
          {showForm ? (
            <><X className="h-4 w-4" /> Close Form</>
          ) : (
            <><Plus className="h-4 w-4" /> New Shipment</>
          )}
        </button>
      </div>

      {/* New shipment form */}
      {showForm && (
        <div className="rounded-xl border border-blue-200 bg-blue-50/30 p-1">
          <ShipmentForm onSuccess={() => setShowForm(false)} />
        </div>
      )}

      {/* Filter bar */}
      <div className="flex items-center gap-2 flex-wrap">
        <div className="flex items-center gap-1.5 text-xs text-gray-400 font-medium mr-1">
          <Filter className="h-3.5 w-3.5" /> Filter:
        </div>
        {STATUS_FILTERS.map((f) => (
          <button
            key={f.label}
            onClick={() => setActiveFilter(f.value)}
            className={`text-xs font-semibold px-3.5 py-1.5 rounded-full transition-all ${
              activeFilter === f.value
                ? 'bg-slate-800 text-white shadow-sm'
                : f.color
            }`}
          >
            {f.label}
          </button>
        ))}
      </div>

      {/* Shipments table */}
      <ShipmentList status={activeFilter} />
    </div>
  );
}
