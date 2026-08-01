import { useEffect, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import Badge from '../../components/ui/Badge';
import { Loading, ErrorBox } from './AdminDashboard';
import { clientApi, employeeApi } from '../../services/endpoints';
import { formatCurrency } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';

const EMPTY = { clientName: '', employeeEmpId: '' };

export default function Clients() {
  const { role } = useAuth();
  const isAdmin = role === 'ADMIN';
  const isManager = role === 'MANAGER';

  const [clients, setClients] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [open, setOpen] = useState(false);
  const [active, setActive] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);

  function load() {
    setLoading(true);
    const requests = [clientApi.list()];
    if (isManager) requests.push(employeeApi.list());
    Promise.all(requests)
      .then(([c, emps]) => {
        setClients(c);
        if (isManager) setEmployees(emps ?? []);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }
  useEffect(load, [isManager]);

  function openCreate() { setActive(null); setForm(EMPTY); setOpen(true); }
  function openEdit(c) {
    setActive(c);
    setForm({ clientName: c.clientName, employeeEmpId: '' });
    setOpen(true);
  }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    try {
      if (active) {
        await clientApi.update(active.clientId, { clientName: form.clientName });
      } else {
        await clientApi.create({
          clientName: form.clientName,
          employeeEmpId: Number(form.employeeEmpId),
        });
      }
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
    ...(isManager ? [{
      key: 'actions', header: 'Actions', align: 'right',
      render: (r) => (
        <div className="flex justify-end gap-1">
          <IconBtn title="Edit" onClick={() => openEdit(r)} icon={<path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />} />
          <IconBtn title="Delete" tone="red" onClick={() => remove(r)} icon={<path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6" />} />
        </div>
      ),
    }] : []),
  ];

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  return (
    <>
      <PageHeader
        title="Client Management"
        subtitle={isAdmin
          ? 'View enterprise B2B and institutional client accounts'
          : 'Create clients and assign them to employees in your branch'}
        action={isManager ? <button onClick={openCreate} className="btn-primary">+ Add New Client</button> : null}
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
        title={active ? 'Edit Client' : 'Add New Client'}
        subtitle={active ? 'Update client name' : 'Create a client and assign to an employee'}
        footer={
          <>
            <button className="btn-ghost" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={save} disabled={saving}>
              {active ? 'Save Changes' : 'Create Client'}
            </button>
          </>
        }
      >
        <form onSubmit={save} className="space-y-4">
          <div>
            <label className="label">Client Name</label>
            <input className="input" value={form.clientName} onChange={(e) => setForm((f) => ({ ...f, clientName: e.target.value }))} placeholder="Horizon FinTech" required />
          </div>
          {!active && (
            <div>
              <label className="label">Assign to Employee</label>
              <select className="input" value={form.employeeEmpId} onChange={(e) => setForm((f) => ({ ...f, employeeEmpId: e.target.value }))} required>
                <option value="">Select employee…</option>
                {employees.map((emp) => (
                  <option key={emp.empId} value={emp.empId}>
                    EMP-{String(emp.empId).padStart(4, '0')} · {emp.firstName} {emp.lastName}
                  </option>
                ))}
              </select>
            </div>
          )}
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
