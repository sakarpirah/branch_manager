import { useEffect, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import StatCard from '../../components/ui/StatCard';
import { Loading, ErrorBox } from '../admin/AdminDashboard';
import { dashboardApi } from '../../services/endpoints';
import { formatCurrency, initials } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';

export default function ManagerDashboard() {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardApi.manager()
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  // recentSales are SaleResponse rows (employee/client running totals).
  const clientTotals = [...(data.recentSales || [])]
    .sort((a, b) => (b.totalSales || 0) - (a.totalSales || 0))
    .slice(0, 5);

  return (
    <>
      <PageHeader title="Dashboard" subtitle={`${data.branchName} • Branch Manager`} />

      <div className="mb-6 card border-l-4 border-brand p-5">
        <h2 className="text-lg font-bold text-slate-900">Welcome back, {user?.fullName}</h2>
        <p className="text-sm text-slate-500">{data.branchName} Branch Manager</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard label="Employee Count" value={data.employeeCount} sub="On your team" subTone="brand" />
        <StatCard label="Client Count" value={data.clientCount} sub="Assigned accounts" subTone="muted" />
        <StatCard label="Branch Revenue" value={formatCurrency(data.branchRevenue)} sub="Cumulative total" subTone="up" />
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-3">
        {/* Top performer */}
        <div className="card overflow-hidden">
          <div className="h-1.5 bg-gradient-to-r from-amber-400 to-brand" />
          <div className="p-6">
            <h3 className="mb-4 font-semibold text-slate-800">Branch Top Performer</h3>
            <div className="flex flex-col items-center">
              <div className="flex h-20 w-20 items-center justify-center rounded-full border-4 border-amber-400 text-xl font-bold text-slate-700">
                {initials(data.topEmployeeName) || '—'}
              </div>
              <p className="mt-3 font-bold text-slate-900">{data.topEmployeeName || 'No sales yet'}</p>
              <p className="text-sm text-slate-500">Senior Sales Representative</p>
            </div>
            <div className="mt-5 space-y-3 border-t border-slate-100 pt-4 text-sm">
              <Row label="Total Sales Revenue" value={<span className="font-bold text-emerald-600">{formatCurrency(data.topEmployeeSales)}</span>} />
              <Row label="Branch Revenue" value={<span className="font-semibold">{formatCurrency(data.branchRevenue)}</span>} />
            </div>
          </div>
        </div>

        {/* Top client running totals */}
        <div className="card p-6 lg:col-span-2">
          <div className="mb-4 flex items-center justify-between">
            <h3 className="font-semibold text-slate-800">Top Client Running Totals</h3>
            <span className="badge bg-slate-100 text-slate-500">YTD Contribution</span>
          </div>
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-400">
                <th className="pb-2">Client Company</th>
                <th className="pb-2">Assigned Advisor</th>
                <th className="pb-2 text-right">Revenue Contribution</th>
              </tr>
            </thead>
            <tbody>
              {clientTotals.length === 0 && (
                <tr><td colSpan={3} className="py-6 text-center text-slate-400">No sales recorded yet.</td></tr>
              )}
              {clientTotals.map((s, i) => (
                <tr key={i} className="border-t border-slate-50">
                  <td className="py-3 font-medium text-slate-800">{s.clientName}</td>
                  <td className="py-3 text-slate-500">{s.employeeName}</td>
                  <td className="py-3 text-right font-semibold">{formatCurrency(s.totalSales)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

function Row({ label, value }) {
  return (
    <div className="flex items-center justify-between">
      <span className="text-slate-500">{label}</span>
      {value}
    </div>
  );
}
