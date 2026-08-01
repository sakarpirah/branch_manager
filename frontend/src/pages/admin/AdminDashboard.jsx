import { useEffect, useState } from 'react';
import {
  LineChart, Line, BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Cell,
} from 'recharts';
import PageHeader from '../../components/layout/PageHeader';
import StatCard from '../../components/ui/StatCard';
import DataTable from '../../components/ui/DataTable';
import { dashboardApi, branchApi } from '../../services/endpoints';
import { formatCurrency, formatCompact, syntheticTrend } from '../../utils/format';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([dashboardApi.admin(), branchApi.list()])
      .then(([s, b]) => { setStats(s); setBranches(b); })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  const trend = syntheticTrend(stats?.totalSales || 0);
  const barData = branches.slice(0, 6).map((b) => ({
    name: `BR-${String(b.branchId).padStart(2, '0')}`,
    revenue: b.totalRevenue,
  }));

  const columns = [
    { key: 'branchId', header: 'ID', render: (r) => <span className="font-semibold text-slate-500">BR-{String(r.branchId).padStart(2, '0')}</span> },
    { key: 'branchName', header: 'Branch Name', sortable: true, className: 'font-medium text-slate-800' },
    { key: 'managerName', header: 'Manager', render: (r) => r.managerName || <span className="text-slate-400">Unassigned</span> },
    { key: 'employeeCount', header: 'Employees', align: 'right', sortable: true },
    { key: 'clientCount', header: 'Clients', align: 'right', sortable: true },
    { key: 'totalRevenue', header: 'Revenue', align: 'right', sortable: true, render: (r) => <span className="font-semibold">{formatCurrency(r.totalRevenue)}</span> },
  ];

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  return (
    <>
      <PageHeader title="Dashboard" subtitle="Company-wide performance overview" />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Total Branches" value={stats.totalBranches} sub="Enterprise network" subTone="up" />
        <StatCard label="Total Employees" value={stats.totalEmployees.toLocaleString()} sub="Active overall" subTone="muted" />
        <StatCard label="Total Clients" value={stats.totalClients.toLocaleString()} sub="Across regions" subTone="muted" />
        <StatCard label="Total Sales Revenue" value={formatCurrency(stats.totalSales)} sub="Cumulative" subTone="up" />
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <DataTable
            columns={columns}
            rows={branches.map((b) => ({ ...b, __key: b.branchId }))}
            searchKeys={['branchName', 'managerName']}
            searchPlaceholder="Quick filter..."
            pageSize={6}
          />
        </div>

        <div className="space-y-6">
          <div className="card p-5">
            <div className="mb-3 flex items-center justify-between">
              <h3 className="font-semibold text-slate-800">Company Revenue Trend</h3>
              <span className="text-xs font-semibold text-brand">12-Month View</span>
            </div>
            <ResponsiveContainer width="100%" height={160}>
              <LineChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#eef2f7" vertical={false} />
                <XAxis dataKey="label" tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <YAxis hide />
                <Tooltip formatter={(v) => formatCompact(v)} />
                <Line type="monotone" dataKey="value" stroke="#2563eb" strokeWidth={2.5} dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>

          <div className="card p-5">
            <h3 className="mb-3 font-semibold text-slate-800">Branch Revenue Comparison</h3>
            <ResponsiveContainer width="100%" height={180}>
              <BarChart data={barData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#eef2f7" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 10, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <YAxis hide />
                <Tooltip formatter={(v) => formatCompact(v)} />
                <Bar dataKey="revenue" radius={[4, 4, 0, 0]}>
                  {barData.map((_, i) => <Cell key={i} fill="#3b82f6" />)}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </>
  );
}

export function Loading() {
  return <div className="flex h-64 items-center justify-center text-slate-400">Loading…</div>;
}
export function ErrorBox({ message }) {
  return <div className="card p-6 text-red-600">{message}</div>;
}
