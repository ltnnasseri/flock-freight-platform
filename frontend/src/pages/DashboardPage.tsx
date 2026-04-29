import {
  Package, Truck, Layers, TrendingUp, Clock, CheckCircle2,
  ArrowRight, Zap, BarChart3, Activity
} from 'lucide-react';
import { useShipments } from '@/hooks/useShipments';
import { usePools } from '@/hooks/usePools';
import { ShipmentStatusBadge } from '@/components/common/StatusBadge';

export function DashboardPage() {
  const { data: pendingData }    = useShipments({ status: 'PENDING',    size: 5 });
  const { data: inTransitData }  = useShipments({ status: 'IN_TRANSIT', size: 1 });
  const { data: deliveredData }  = useShipments({ status: 'DELIVERED',  size: 1 });
  const { data: poolingData }    = useShipments({ status: 'POOLING',    size: 1 });
  const { data: poolsData }      = usePools({ size: 5 });

  const stats = [
    {
      label: 'Pending Shipments',
      value: pendingData?.totalElements ?? '—',
      icon: Clock,
      iconBg: 'bg-amber-100',
      iconColor: 'text-amber-600',
      border: 'border-l-amber-400',
      sub: 'Awaiting pooling',
    },
    {
      label: 'Being Pooled',
      value: poolingData?.totalElements ?? '—',
      icon: Zap,
      iconBg: 'bg-blue-100',
      iconColor: 'text-blue-600',
      border: 'border-l-blue-400',
      sub: 'In active pools',
    },
    {
      label: 'In Transit',
      value: inTransitData?.totalElements ?? '—',
      icon: Truck,
      iconBg: 'bg-cyan-100',
      iconColor: 'text-cyan-600',
      border: 'border-l-cyan-400',
      sub: 'On the road',
    },
    {
      label: 'Active Pools',
      value: poolsData?.totalElements ?? '—',
      icon: Layers,
      iconBg: 'bg-indigo-100',
      iconColor: 'text-indigo-600',
      border: 'border-l-indigo-400',
      sub: 'Shared truckloads',
    },
    {
      label: 'Delivered',
      value: deliveredData?.totalElements ?? '—',
      icon: CheckCircle2,
      iconBg: 'bg-emerald-100',
      iconColor: 'text-emerald-600',
      border: 'border-l-emerald-400',
      sub: 'Completed today',
    },
    {
      label: 'Avg Efficiency',
      value: '—',
      icon: TrendingUp,
      iconBg: 'bg-violet-100',
      iconColor: 'text-violet-600',
      border: 'border-l-violet-400',
      sub: 'Weight utilization',
    },
  ];

  const recentShipments = pendingData?.content ?? [];
  const recentPools     = poolsData?.content ?? [];

  return (
    <div className="space-y-8">

      {/* Page header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-sm text-gray-500 mt-1">Shared Truckload Operations Overview</p>
      </div>

      {/* Stat cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        {stats.map((s) => (
          <div
            key={s.label}
            className={`bg-white rounded-xl border border-gray-200 border-l-4 ${s.border} p-4 shadow-sm hover:shadow-md transition-shadow`}
          >
            <div className="flex items-start justify-between">
              <div>
                <p className="text-xs font-semibold text-gray-400 uppercase tracking-wider">{s.label}</p>
                <p className="text-3xl font-bold text-gray-900 mt-1">{s.value}</p>
                <p className="text-xs text-gray-400 mt-1">{s.sub}</p>
              </div>
              <div className={`p-2.5 rounded-xl ${s.iconBg}`}>
                <s.icon className={`h-5 w-5 ${s.iconColor}`} />
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* How it works + recent data in two columns */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* How pooling works */}
        <div className="bg-gradient-to-br from-slate-900 to-slate-800 rounded-xl p-6 text-white">
          <div className="flex items-center gap-2 mb-4">
            <Activity className="h-5 w-5 text-blue-400" />
            <h2 className="font-bold text-base">How STL Pooling Works</h2>
          </div>
          <p className="text-slate-400 text-xs leading-relaxed mb-5">
            Our AI-powered engine combines 2–3 shipments from different shippers into a single
            shared truckload — reducing costs by up to 22% with truckload-level service.
          </p>
          <div className="space-y-3">
            {[
              { step: '01', title: 'Submit Freight',    desc: 'Shippers submit with pickup & delivery windows' },
              { step: '02', title: 'AI Matching',       desc: 'Algorithm groups by lane, weight & time' },
              { step: '03', title: 'Shared Truckload',  desc: 'Carrier picks up all pooled freight in one run' },
            ].map((item) => (
              <div key={item.step} className="flex gap-3 items-start">
                <span className="shrink-0 w-7 h-7 rounded-lg bg-blue-600/30 text-blue-400 text-xs font-bold flex items-center justify-center border border-blue-600/40">
                  {item.step}
                </span>
                <div>
                  <p className="text-white text-xs font-semibold">{item.title}</p>
                  <p className="text-slate-400 text-xs mt-0.5">{item.desc}</p>
                </div>
              </div>
            ))}
          </div>

          <div className="mt-5 pt-4 border-t border-slate-700 grid grid-cols-3 gap-2 text-center">
            {[
              { label: 'Cost Savings', val: '22%' },
              { label: 'Transit Time ↓', val: '70%' },
              { label: 'On-time Rate', val: '99%' },
            ].map(m => (
              <div key={m.label}>
                <p className="text-blue-400 text-lg font-black">{m.val}</p>
                <p className="text-slate-500 text-xs">{m.label}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Recent Pending Shipments table */}
        <div className="lg:col-span-2 bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
          <div className="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Package className="h-4 w-4 text-gray-400" />
              <h3 className="font-semibold text-gray-800 text-sm">Recent Pending Shipments</h3>
            </div>
            <a href="/shipments" className="text-xs text-blue-600 hover:underline flex items-center gap-1 font-medium">
              View all <ArrowRight className="h-3 w-3" />
            </a>
          </div>
          {recentShipments.length === 0 ? (
            <div className="py-12 text-center text-gray-400 text-sm">No pending shipments</div>
          ) : (
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-gray-50 border-b border-gray-100">
                  <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Reference</th>
                  <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Route</th>
                  <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Weight</th>
                  <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Status</th>
                </tr>
              </thead>
              <tbody>
                {recentShipments.map((s, i) => (
                  <tr key={s.id} className={`border-b border-gray-50 last:border-0 ${i % 2 === 0 ? 'bg-white' : 'bg-gray-50/40'}`}>
                    <td className="px-4 py-3">
                      <span className="font-mono text-xs font-semibold text-gray-700 bg-gray-100 px-1.5 py-0.5 rounded">{s.referenceNumber}</span>
                    </td>
                    <td className="px-4 py-3 text-xs text-gray-600">
                      {s.origin.city} → {s.destination.city}
                    </td>
                    <td className="px-4 py-3 text-xs font-semibold text-gray-700">
                      {s.weightLbs.toLocaleString()} lbs
                    </td>
                    <td className="px-4 py-3">
                      <ShipmentStatusBadge status={s.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* Recent Pools table */}
      <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
        <div className="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Layers className="h-4 w-4 text-gray-400" />
            <h3 className="font-semibold text-gray-800 text-sm">Recent Pools</h3>
          </div>
          <a href="/pools" className="text-xs text-blue-600 hover:underline flex items-center gap-1 font-medium">
            View all <ArrowRight className="h-3 w-3" />
          </a>
        </div>
        {recentPools.length === 0 ? (
          <div className="py-12 text-center text-gray-400 text-sm">
            <Layers className="h-8 w-8 mx-auto mb-2 opacity-30" />
            No pools yet — run a pooling cycle to match shipments
          </div>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-gray-50 border-b border-gray-100">
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Pool Code</th>
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Shipments</th>
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Total Weight</th>
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Efficiency</th>
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Carrier</th>
                <th className="px-4 py-2.5 text-left text-xs font-semibold text-gray-400 uppercase tracking-wider">Status</th>
              </tr>
            </thead>
            <tbody>
              {recentPools.map((p, i) => (
                <tr key={p.id} className={`border-b border-gray-50 last:border-0 ${i % 2 === 0 ? 'bg-white' : 'bg-gray-50/40'}`}>
                  <td className="px-4 py-3">
                    <span className="font-mono text-xs font-bold text-gray-700 bg-gray-100 px-2 py-0.5 rounded">{p.poolCode}</span>
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-1">
                      {Array.from({ length: 3 }).map((_, idx) => (
                        <div key={idx} className={`h-3 w-1 rounded-sm ${idx < p.shipmentCount ? 'bg-blue-500' : 'bg-gray-200'}`} />
                      ))}
                      <span className="ml-1 text-xs font-semibold text-gray-700">{p.shipmentCount}</span>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-xs font-semibold text-gray-700">
                    {p.totalWeightLbs ? `${p.totalWeightLbs.toLocaleString()} lbs` : '—'}
                  </td>
                  <td className="px-4 py-3">
                    {p.efficiencyScore != null ? (
                      <div className="flex items-center gap-2">
                        <div className="w-14 bg-gray-200 rounded-full h-1.5">
                          <div
                            className={`h-1.5 rounded-full ${p.efficiencyScore >= 0.7 ? 'bg-emerald-500' : p.efficiencyScore >= 0.4 ? 'bg-amber-400' : 'bg-red-400'}`}
                            style={{ width: `${Math.round(p.efficiencyScore * 100)}%` }}
                          />
                        </div>
                        <span className="text-xs font-semibold text-gray-600">{(p.efficiencyScore * 100).toFixed(0)}%</span>
                      </div>
                    ) : '—'}
                  </td>
                  <td className="px-4 py-3 text-xs text-gray-500">{p.carrierName ?? <span className="italic text-gray-300">Unassigned</span>}</td>
                  <td className="px-4 py-3">
                    <span className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-semibold
                      ${p.status === 'FORMING' ? 'bg-amber-50 text-amber-700' :
                        p.status === 'CONFIRMED' ? 'bg-blue-50 text-blue-700' :
                        p.status === 'COMPLETED' ? 'bg-emerald-50 text-emerald-700' :
                        'bg-gray-50 text-gray-500'}`}>
                      {p.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
