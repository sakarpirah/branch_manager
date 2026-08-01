import { useEffect, useState } from 'react';
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Cell,
} from 'recharts';
import PageHeader from '../../components/layout/PageHeader';
import { Loading, ErrorBox } from '../admin/AdminDashboard';
import { reportApi } from '../../services/endpoints';
import { formatCurrency, formatCompact } from '../../utils/format';

export default function Reports() {
  const [tab, setTab] = useState('employee');
  const [byEmployee, setByEmployee] = useState([]);
  const [byClient, setByClient] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([reportApi.salesByEmployee(), reportApi.salesByClient()])
      .then(([e, c]) => { setByEmployee(e); setByClient(c); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  const empChart = byEmployee.map((e) => ({ name: e.employeeName, value: Number(e.totalSales) }));
  const clientChart = byClient.map((c) => ({ name: c.clientName, value: Number(c.totalSales) }));

  return (
    <>
      <PageHeader title="Reports" subtitle="Analyze branch sales performance" />

      <div className="mb-6 inline-flex rounded-lg bg-slate-100 p-1">
        <Tab active={tab === 'employee'} onClick={() => setTab('employee')}>Sales by Employee</Tab>
        <Tab active={tab === 'client'} onClick={() => setTab('client')}>Sales by Client</Tab>
      </div>

      {tab === 'employee' ? (
        <div className="space-y-6">
          <ChartCard title="Employee Sales Performance" data={empChart} />
          <TableCard
            title="Employee Performance Details"
            head={['Employee Name', 'Total Sales']}
            rows={byEmployee.map((e) => [e.employeeName, formatCurrency(e.totalSales)])}
          />
        </div>
      ) : (
        <div className="space-y-6">
          <ChartCard title="Sales Contribution by Client" data={clientChart} />
          <TableCard
            title="Client Contribution Details"
            head={['Client Company', 'Total Generated']}
            rows={byClient.map((c) => [c.clientName, formatCurrency(c.totalSales)])}
          />
        </div>
      )}
    </>
  );
}

function Tab({ active, children, onClick }) {
  return (
    <button
      onClick={onClick}
      className={`rounded-md px-4 py-1.5 text-sm font-semibold transition ${active ? 'bg-brand text-white shadow' : 'text-slate-600'}`}
    >
      {children}
    </button>
  );
}

function ChartCard({ title, data }) {
  return (
    <div className="card p-6">
      <h3 className="mb-4 font-semibold text-slate-800">{title}</h3>
      <ResponsiveContainer width="100%" height={280}>
        <BarChart data={data}>
          <CartesianGrid strokeDasharray="3 3" stroke="#eef2f7" vertical={false} />
          <XAxis dataKey="name" tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
          <YAxis tickFormatter={formatCompact} tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
          <Tooltip formatter={(v) => formatCurrency(v)} />
          <Bar dataKey="value" radius={[4, 4, 0, 0]}>
            {data.map((_, i) => <Cell key={i} fill="#3b82f6" />)}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

function TableCard({ title, head, rows }) {
  return (
    <div className="card p-6">
      <h3 className="mb-4 font-semibold text-slate-800">{title}</h3>
      <table className="w-full text-sm">
        <thead>
          <tr className="text-left text-xs uppercase text-slate-400">
            {head.map((h, i) => <th key={i} className={`pb-2 ${i > 0 ? 'text-right' : ''}`}>{h}</th>)}
          </tr>
        </thead>
        <tbody>
          {rows.length === 0 && <tr><td colSpan={head.length} className="py-6 text-center text-slate-400">No data.</td></tr>}
          {rows.map((r, i) => (
            <tr key={i} className="border-t border-slate-50">
              {r.map((cell, j) => <td key={j} className={`py-3 ${j > 0 ? 'text-right font-semibold' : 'font-medium text-slate-800'}`}>{cell}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
