import { Layers, Info } from 'lucide-react';
import { PoolDashboard } from '@/components/pool/PoolDashboard';

export function PoolsPage() {
  return (
    <div className="space-y-6">
      {/* Page header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Shipment Pools</h1>
          <p className="text-sm text-gray-500 mt-1">
            AI-powered pooling — combine 2–3 shipments from different shippers into one shared truckload
          </p>
        </div>
      </div>

      {/* Info banner */}
      <div className="flex items-start gap-3 bg-indigo-50 border border-indigo-200 rounded-xl px-4 py-3.5 text-sm text-indigo-800">
        <Info className="h-4 w-4 shrink-0 mt-0.5 text-indigo-400" />
        <div>
          <span className="font-semibold">How it works: </span>
          Click <span className="font-bold">Run Pooling Cycle</span> to match all pending shipments.
          The algorithm groups shipments by lane (ZIP prefix), pickup window overlap, and weight capacity.
          Click any row to expand and see the shipments inside the pool.
        </div>
      </div>

      <PoolDashboard />
    </div>
  );
}
