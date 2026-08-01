import { useEffect, useMemo, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import { Loading, ErrorBox } from '../admin/AdminDashboard';
import { dashboardApi } from '../../services/endpoints';
import { formatCurrency } from '../../utils/format';

export default function MyClients() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');

  useEffect(() => {
    dashboardApi.employee()
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  const clients = useMemo(() => {
    const rows = data?.recentSales || [];
    if (!query) return rows;
    const q = query.toLowerCase();
    return rows.filter((r) => r.clientName?.toLowerCase().includes(q));
  }, [data, query]);

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  return (
    <>
      <PageHeader
        title="My Assigned Clients"
        subtitle="Portfolio allocation and generated revenue oversight"
        action={
          <input
            className="input w-64"
            placeholder="Filter by client name..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        }
      />

      {clients.length === 0 ? (
        <div className="card p-10 text-center text-slate-400">No assigned clients found.</div>
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
          {clients.map((c, i) => (
            <div key={i} className="card p-5">
              <p className="font-bold text-slate-900">{c.clientName}</p>
              <p className="text-xs text-slate-400">{data.branchName} Branch</p>
              <div className="my-4 border-t border-slate-100" />
              <p className="text-xs font-semibold uppercase tracking-wide text-slate-400">
                Total Revenue (By Me)
              </p>
              <p className="mt-1 text-2xl font-bold text-brand">
                {formatCurrency(c.totalSales)}
              </p>
              <button className="mt-3 text-sm font-semibold text-brand hover:underline">
                View Details
              </button>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
