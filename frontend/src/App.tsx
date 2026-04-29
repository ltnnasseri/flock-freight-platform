import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom';
import {
  LayoutDashboard, Package, Layers, Activity, Settings,
  TruckIcon, ChevronRight, Bell
} from 'lucide-react';
import { DashboardPage } from '@/pages/DashboardPage';
import { ShipmentsPage } from '@/pages/ShipmentsPage';
import { PoolsPage } from '@/pages/PoolsPage';

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 2, staleTime: 30_000 } },
});

const NAV_ITEMS = [
  { to: '/',          label: 'Dashboard',  Icon: LayoutDashboard, end: true },
  { to: '/shipments', label: 'Shipments',  Icon: Package },
  { to: '/pools',     label: 'Pools',      Icon: Layers },
];

function Sidebar() {
  return (
    <aside className="w-64 bg-slate-900 flex flex-col h-screen sticky top-0 shrink-0">
      {/* Logo */}
      <div className="px-6 py-5 border-b border-slate-700/60">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 bg-gradient-to-br from-blue-500 to-blue-600 rounded-xl flex items-center justify-center shadow-lg shadow-blue-900/40">
            <TruckIcon className="h-5 w-5 text-white" />
          </div>
          <div>
            <p className="text-white font-bold text-sm leading-tight tracking-wide">Flock Freight</p>
            <p className="text-slate-400 text-xs leading-tight">Operations Platform</p>
          </div>
        </div>
      </div>

      {/* Nav */}
      <nav className="flex-1 px-3 py-4 space-y-0.5 overflow-y-auto">
        <p className="text-slate-500 text-xs font-semibold uppercase tracking-widest px-3 mb-3">Main Menu</p>
        {NAV_ITEMS.map(({ to, label, Icon, end }) => (
          <NavLink
            key={to}
            to={to}
            end={end}
            className={({ isActive }) =>
              `group flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-all duration-150 ${
                isActive
                  ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/40'
                  : 'text-slate-400 hover:text-white hover:bg-slate-800'
              }`
            }
          >
            {({ isActive }) => (
              <>
                <Icon className={`h-4.5 w-4.5 shrink-0 ${isActive ? 'text-white' : 'text-slate-400 group-hover:text-slate-300'}`} />
                <span className="flex-1">{label}</span>
                {isActive && <ChevronRight className="h-3.5 w-3.5 text-blue-300" />}
              </>
            )}
          </NavLink>
        ))}

        <div className="pt-4 mt-4 border-t border-slate-700/60">
          <p className="text-slate-500 text-xs font-semibold uppercase tracking-widest px-3 mb-3">System</p>
          <button className="w-full group flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium text-slate-400 hover:text-white hover:bg-slate-800 transition-all duration-150">
            <Activity className="h-4.5 w-4.5 shrink-0 text-slate-400 group-hover:text-slate-300" />
            <span>Monitoring</span>
          </button>
          <button className="w-full group flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium text-slate-400 hover:text-white hover:bg-slate-800 transition-all duration-150">
            <Settings className="h-4.5 w-4.5 shrink-0 text-slate-400 group-hover:text-slate-300" />
            <span>Settings</span>
          </button>
        </div>
      </nav>

      {/* Footer */}
      <div className="px-4 py-4 border-t border-slate-700/60">
        <div className="flex items-center gap-3 px-2 py-2 rounded-lg bg-slate-800/60">
          <div className="w-8 h-8 rounded-full bg-gradient-to-br from-violet-500 to-purple-600 flex items-center justify-center text-white text-xs font-bold shrink-0">
            OP
          </div>
          <div className="flex-1 min-w-0">
            <p className="text-white text-xs font-semibold truncate">Operator</p>
            <p className="text-slate-400 text-xs truncate">ops@flockfreight.com</p>
          </div>
        </div>
        <p className="text-center text-slate-600 text-xs mt-3">v1.0.0 · STL Platform</p>
      </div>
    </aside>
  );
}

function TopBar({ title, subtitle }: { title: string; subtitle?: string }) {
  return (
    <header className="bg-white border-b border-gray-200 px-8 py-4 flex items-center justify-between">
      <div>
        <h1 className="text-xl font-bold text-gray-900">{title}</h1>
        {subtitle && <p className="text-sm text-gray-500 mt-0.5">{subtitle}</p>}
      </div>
      <div className="flex items-center gap-3">
        <button className="relative p-2 rounded-lg text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors">
          <Bell className="h-5 w-5" />
          <span className="absolute top-1.5 right-1.5 w-2 h-2 bg-blue-500 rounded-full" />
        </button>
        <div className="h-6 w-px bg-gray-200" />
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-full bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center text-white text-xs font-bold">
            OP
          </div>
          <span className="text-sm text-gray-700 font-medium">Operator</span>
        </div>
      </div>
    </header>
  );
}

const PAGE_META: Record<string, { title: string; subtitle: string }> = {
  '/':          { title: 'Dashboard',         subtitle: 'Overview of your shared truckload operations' },
  '/shipments': { title: 'Shipments',         subtitle: 'Manage and track all freight shipment requests' },
  '/pools':     { title: 'Shipment Pools',    subtitle: 'AI-powered pooling — combine 2–3 shipments into one truck' },
};

function Layout({ children }: { children: React.ReactNode }) {
  return (
    <div className="min-h-screen bg-gray-50 flex">
      <Sidebar />
      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
        <main className="flex-1 overflow-y-auto">
          <div className="max-w-7xl mx-auto px-8 py-8">
            {children}
          </div>
        </main>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Layout>
          <Routes>
            <Route path="/"          element={<DashboardPage />} />
            <Route path="/shipments" element={<ShipmentsPage />} />
            <Route path="/pools"     element={<PoolsPage />} />
          </Routes>
        </Layout>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
