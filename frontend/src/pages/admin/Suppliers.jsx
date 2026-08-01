import { useEffect, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import Badge from '../../components/ui/Badge';
import { Loading, ErrorBox } from './AdminDashboard';
import { supplierApi, branchApi } from '../../services/endpoints';
import { useAuth } from '../../context/AuthContext';

const EMPTY = { branchId: '', supplierName: '', supplyType: '' };

export default function Suppliers() {
  const { role } = useAuth();
  const isAdmin = role === 'ADMIN';

  const [suppliers, setSuppliers] = useState([]);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);

  function load() {
    setLoading(true);
    Promise.all([supplierApi.list(), branchApi.list().catch(() => [])])
      .then(([s, b]) => { setSuppliers(s); setBranches(b); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }
  useEffect(load, []);

  function openCreate() { setForm(EMPTY); setOpen(true); }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await supplierApi.create({
        branchId: form.branchId === '' ? null : Number(form.branchId),
        supplierName: form.supplierName,
        supplyType: form.supplyType,
      });
      setOpen(false);
      load();
    } catch (err) { alert(err.message); } finally { setSaving(false); }
  }

  async function remove(s) {
    if (!confirm(`Delete supplier "${s.supplierName}"?`)) return;
    try { await supplierApi.remove(s.branchId, s.supplierName); load(); } catch (err) { alert(err.message); }
  }

  const columns = [
    { key: 'rowId', header: 'Supplier ID', render: (r, i) => <span className="font-semibold text-slate-500">SUP-{String(r.__idx + 81).padStart(3, '0')}</span> },
    { key: 'branchName', header: 'Branch Name' },
    { key: 'supplierName', header: 'Supplier Name', sortable: true, className: 'font-medium text-slate-800' },
    { key: 'supplyType', header: 'Supply Type' },
    { key: 'status', header: 'Status', render: () => <Badge tone="green">Active</Badge> },
    {
      key: 'actions', header: 'Actions', align: 'right',
      render: (r) => (
        <div className="flex justify-end gap-1">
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
        title="Supplier Management"
        subtitle="Create, view and manage logistics and procurement vendors"
        action={<button onClick={openCreate} className="btn-primary">+ Add New Supplier</button>}
      />

      <DataTable
        columns={columns}
        rows={suppliers.map((s, i) => ({ ...s, __idx: i, __key: `${s.branchId}-${s.supplierName}` }))}
        searchKeys={['supplierName', 'branchName', 'supplyType']}
        searchPlaceholder="Search supplier name, ID..."
      />

      <Modal
        open={open}
        onClose={() => setOpen(false)}
        title="Add New Supplier"
        subtitle="Create a new global procurement partner record"
        footer={
          <>
            <button className="btn-ghost" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={save} disabled={saving}>Save Supplier</button>
          </>
        }
      >
        <form onSubmit={save} className="space-y-4">
          <div>
            <label className="label">Branch ID</label>
            <select className="input" value={form.branchId} onChange={(e) => setForm((f) => ({ ...f, branchId: e.target.value }))} disabled={!isAdmin} required>
              <option value="">Select branch…</option>
              {branches.map((b) => <option key={b.branchId} value={b.branchId}>BR-{String(b.branchId).padStart(2, '0')} · {b.branchName}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Supplier Name</label>
            <input className="input" value={form.supplierName} onChange={(e) => setForm((f) => ({ ...f, supplierName: e.target.value }))} placeholder="Acme Office Supplies" required />
          </div>
          <div>
            <label className="label">Supply Type</label>
            <input className="input" value={form.supplyType} onChange={(e) => setForm((f) => ({ ...f, supplyType: e.target.value }))} placeholder="Office Equipment & Stationery" required />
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
