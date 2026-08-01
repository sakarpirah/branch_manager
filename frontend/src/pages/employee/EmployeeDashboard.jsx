import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import PageHeader from '../../components/layout/PageHeader';
import Badge from '../../components/ui/Badge';
import { Loading, ErrorBox } from '../admin/AdminDashboard';
import { dashboardApi } from '../../services/endpoints';
import { formatCurrency, initials } from '../../utils/format';

export default function EmployeeDashboard() {
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardApi.employee()
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  const clientSales = [...(data.recentSales || [])].sort(
    (a, b) => (b.totalSales || 0) - (a.totalSales || 0)
  );

  return (
    <>
      <PageHeader title="Dashboard" subtitle="Track and log your client sales performance" />

      {/* Profile card */}
      <div className="card mb-6 flex flex-wrap items-center gap-4 p-5">
        <div className="flex h-14 w-14 items-center justify-center rounded-full bg-slate-800 text-lg font-bold text-white">
          {initials(data.fullName)}
        </div>
        <div className="flex-1">
          <p className="text-lg font-bold text-slate-900">{data.fullName}</p>
          <p className="text-sm text-slate-500">
            Employee ID: #{data.empId} &nbsp;|&nbsp; Branch: <b>{data.branchName}</b>
            {data.supervisorName && <> &nbsp;|&nbsp; Supervisor: {data.supervisorName}</>}
          </p>
        </div>
        <Badge tone="green">Active Service</Badge>
      </div>

      {/* Running total */}
      <div className="card mb-6 p-6">
        <p className="text-sm font-semibold text-brand">My Total Sales (Running Total)</p>
        <p className="mt-1 text-4xl font-bold tracking-tight text-slate-900">
          {formatCurrency(data.personalSalesTotal)}
        </p>
      </div>

      {/* Client totals */}
      <div className="card p-6">
        <h3 className="mb-4 font-semibold text-slate-800">My Client Sales Totals</h3>
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-400">
              <th className="pb-2">Client Company</th>
              <th className="pb-2 text-right">Total Generated</th>
            </tr>
          </thead>
          <tbody>
            {clientSales.length === 0 && (
              <tr><td colSpan={2} className="py-6 text-center text-slate-400">No sales logged yet.</td></tr>
            )}
            {clientSales.map((s, i) => (
              <tr key={i} className="border-t border-slate-50">
                <td className="py-3 font-medium text-slate-800">{s.clientName}</td>
                <td className="py-3 text-right font-semibold text-brand">{formatCurrency(s.totalSales)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Floating action button */}
      <button
        onClick={() => navigate('/employee/log-sale')}
        className="fixed bottom-8 right-8 flex items-center gap-2 rounded-full bg-brand px-6 py-3.5 font-semibold text-white shadow-lg transition hover:bg-brand-dark"
      >
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 5v14M5 12h14" /></svg>
        Log New Sale
      </button>
    </>
  );
}
