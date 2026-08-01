import { useEffect, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import Badge from '../../components/ui/Badge';
import { Loading, ErrorBox } from './AdminDashboard';
import { clientApi, branchApi } from '../../services/endpoints';
import { formatCurrency } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';

const EMPTY = { clientName: '', branchId: '', contactEmail: '' };

export default function Clients() {
  const { role } = useAuth();
  const isAdmin = role === 'ADMIN';

  const [clients, setClients] = useState([]);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [open, setOpen] = useState(false);
  const [active, setActive] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);

  function load() {
    setLoading(true);
    Promise.all([clientApi.list(), branchApi.list().catch(() => [])])
      .then(([c, b]) => { setClients(c); setBranches(b); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }
  useEffect(load, []);

  function openCreate() { setActive(null); setForm(EMPTY); setOpen(true); }
  function openEdit(c) {
    setActive(c);
    setForm({ clientName: c.clientName, branchId: c.branchId ?? '', contactEmail: c.contactEmail ?? '' });
    setOpen(true);
  }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        clientName: form.clientName,
        branchId: form.branchId === '' ? null : Number(form.branchId),
      };
      if (active) await clientApi.update(active.clientId, payload);
      else await clientApi.create(payload);
      setOpen(false);
      load();
    } catch (err) { alert(err.message); } finally { setSaving(false); }
  }

  async function remove(c) {
    if (!confirm(`Delete client "${c.clientName}"?`)) return;
    try { await clientApi.remove(c.clientId); load(); } catch (err) { alert(err.message); }
  }

  const columns = [
    { key: 'clientId', header: 'Client ID', render: (r) => <span className="font-semibold text-slate-500">CL-{String(r.clientId).padStart(3, '0')}</span> },
    { key: 'clientName', header: 'Client Name', sortable: true, className: 'font-medium text-slate-800' },
    { key: 'branchName', header: 'Branch Name' },
    { key: 'totalRevenue', header: 'Total Revenue', align: 'right', sortable: true, render: (r) => <span className="font-semibold">{formatCurrency(r.totalRevenue)}</span> },
    { key: 'status', header: 'Status', render: () => <Badge tone="green">Active</Badge> },
    {
      key: 'actions', header: 'Actions', align: 'right',
      render: (r) => (
        <div className="flex justify-end gap-1">
          <IconBtn title="Edit" onClick={() => openEdit(r)} icon={<path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />} />
          <IconBtn title="Delete" tone="red" onClick={() => remove(r)} icon={<path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6" />} />
        </div>
      ),
    },
  ];

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  return (
    <>
      <PageHeader
        title="Client Management"
        subtitle="Administer enterprise B2B and institutional client accounts"
        action={<button onClick={openCreate} className="btn-primary">+ Add New Client</button>}
      />

      <DataTable
        columns={columns}
        rows={clients.map((c) => ({ ...c, __key: c.clientId }))}
        searchKeys={['clientName', 'branchName']}
        searchPlaceholder="Search client, branch..."
        pageSize={10}
      />

      <Modal
        open={open}
        onClose={() => setOpen(false)}
        title="Add / Edit Client"
        subtitle="Manage general contract client information"
        footer={
          <>
            <button className="btn-ghost" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={save} disabled={saving}>Save Client</button>
          </>
        }
      >
        <form onSubmit={save} className="space-y-4">
          <div>
            <label className="label">Client Name</label>
            <input className="input" value={form.clientName} onChange={(e) => setForm((f) => ({ ...f, clientName: e.target.value }))} placeholder="Horizon FinTech" required />
          </div>
          <div>
            <label className="label">Branch ID</label>
            <select className="input" value={form.branchId} onChange={(e) => setForm((f) => ({ ...f, branchId: e.target.value }))} disabled={!isAdmin}>
              <option value="">Select branch…</option>
              {branches.map((b) => <option key={b.branchId} value={b.branchId}>BR-{String(b.branchId).padStart(2, '0')} · {b.branchName}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Contact Email (Optional)</label>
            <input type="email" className="input" value={form.contactEmail} onChange={(e) => setForm((f) => ({ ...f, contactEmail: e.target.value }))} placeholder="contact@horizon.com" />
          </div>
        </form>
      </Modal>
    </>
  );
}

function IconBtn({ icon, onClick, title, tone }) {
  return (
    <button title={title} onClick={onClick} className={`rounded-md p-1.5 hover:bg-slate-100 ${tone === 'red' ? 'text-red-500' : 'text-slate-500'}`}>
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">{icon}</svg>
    </button>
  );
}
