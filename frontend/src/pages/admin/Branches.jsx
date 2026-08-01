import { useEffect, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import Badge from '../../components/ui/Badge';
import { Loading, ErrorBox } from './AdminDashboard';
import { branchApi, employeeApi } from '../../services/endpoints';
import { formatCurrency } from '../../utils/format';

export default function Branches() {
  const [branches, setBranches] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [editOpen, setEditOpen] = useState(false);
  const [assignOpen, setAssignOpen] = useState(false);
  const [active, setActive] = useState(null); // branch being edited/assigned
  const [form, setForm] = useState({ branchName: '' });
  const [assignForm, setAssignForm] = useState({ managerEmpId: '', startDate: '' });
  const [saving, setSaving] = useState(false);

  function load() {
    setLoading(true);
    Promise.all([branchApi.list(), employeeApi.list().catch(() => [])])
      .then(([b, e]) => { setBranches(b); setEmployees(e); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }
  useEffect(load, []);

  function openCreate() {
    setActive(null);
    setForm({ branchName: '' });
    setEditOpen(true);
  }
  function openEdit(branch) {
    setActive(branch);
    setForm({ branchName: branch.branchName });
    setEditOpen(true);
  }
  function openAssign(branch) {
    setActive(branch);
    setAssignForm({
      managerEmpId: branch.managerId || '',
      startDate: branch.managerStartDate || new Date().toISOString().slice(0, 10),
    });
    setAssignOpen(true);
  }

  async function saveBranch(e) {
    e.preventDefault();
    setSaving(true);
    try {
      if (active) await branchApi.update(active.branchId, form);
      else await branchApi.create(form);
      setEditOpen(false);
      load();
    } catch (err) {
      alert(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function saveAssign(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await branchApi.assignManager(active.branchId, {
        managerEmpId: Number(assignForm.managerEmpId),
        startDate: assignForm.startDate,
      });
      setAssignOpen(false);
      load();
    } catch (err) {
      alert(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function remove(branch) {
    if (!confirm(`Delete branch "${branch.branchName}"?`)) return;
    try {
      await branchApi.remove(branch.branchId);
      load();
    } catch (err) {
      alert(err.message);
    }
  }

  const columns = [
    { key: 'branchId', header: 'Branch ID', render: (r) => <span className="font-semibold text-slate-500">BR-{String(r.branchId).padStart(2, '0')}</span> },
    { key: 'branchName', header: 'Branch Name', sortable: true, className: 'font-medium text-slate-800' },
    { key: 'managerName', header: 'Manager', render: (r) => r.managerName || <span className="text-slate-400">Unassigned</span> },
    { key: 'employeeCount', header: 'Employees', align: 'right', sortable: true },
    { key: 'totalRevenue', header: 'Revenue', align: 'right', sortable: true, render: (r) => formatCurrency(r.totalRevenue) },
    { key: 'status', header: 'Status', render: () => <Badge tone="green">Active</Badge> },
    {
      key: 'actions', header: 'Actions', align: 'right',
      render: (r) => (
        <div className="flex justify-end gap-1">
          <button onClick={() => openAssign(r)} className="rounded-md border border-slate-200 px-2 py-1 text-xs font-medium text-slate-600 hover:bg-slate-50">Assign</button>
          <IconBtn title="Edit" onClick={() => openEdit(r)} icon={<path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />} />
          <IconBtn title="Delete" tone="red" onClick={() => remove(r)} icon={<><path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6" /></>} />
        </div>
      ),
    },
  ];

  if (loading) return <Loading />;
  if (error) return <ErrorBox message={error} />;

  return (
    <>
      <PageHeader
        title="Branch Management"
        subtitle="Create, view and manage enterprise branch locations"
        action={<button onClick={openCreate} className="btn-primary">+ Add New Branch</button>}
      />

      <DataTable
        columns={columns}
        rows={branches.map((b) => ({ ...b, __key: b.branchId }))}
        searchKeys={['branchName', 'managerName']}
        searchPlaceholder="Search branch name, ID..."
      />

      {/* Add / Edit Branch */}
      <Modal
        open={editOpen}
        onClose={() => setEditOpen(false)}
        title={active ? 'Edit Branch' : 'Add New Branch'}
        subtitle="Manage enterprise branch location"
        footer={
          <>
            <button className="btn-ghost" onClick={() => setEditOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={saveBranch} disabled={saving}>Save Branch</button>
          </>
        }
      >
        <form onSubmit={saveBranch}>
          <label className="label">Branch Name</label>
          <input className="input" value={form.branchName} onChange={(e) => setForm({ branchName: e.target.value })} placeholder="Downtown HQ" required />
        </form>
      </Modal>

      {/* Assign Manager */}
      <Modal
        open={assignOpen}
        onClose={() => setAssignOpen(false)}
        title="Assign Manager"
        subtitle={active ? `Assign a designated lead to ${active.branchName}` : ''}
        footer={
          <>
            <button className="btn-ghost" onClick={() => setAssignOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={saveAssign} disabled={saving}>Save Assignment</button>
          </>
        }
      >
        <form onSubmit={saveAssign} className="space-y-4">
          <div>
            <label className="label">Manager Employee ID</label>
            <select className="input" value={assignForm.managerEmpId} onChange={(e) => setAssignForm((f) => ({ ...f, managerEmpId: e.target.value }))} required>
              <option value="">Select employee…</option>
              {employees.map((emp) => (
                <option key={emp.empId} value={emp.empId}>
                  EMP-{String(emp.empId).padStart(4, '0')} · {emp.firstName} {emp.lastName}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="label">Start Date</label>
            <input type="date" className="input" value={assignForm.startDate} onChange={(e) => setAssignForm((f) => ({ ...f, startDate: e.target.value }))} required />
          </div>
        </form>
      </Modal>
    </>
  );
}

function IconBtn({ icon, onClick, title, tone }) {
  return (
    <button
      title={title}
      onClick={onClick}
      className={`rounded-md p-1.5 hover:bg-slate-100 ${tone === 'red' ? 'text-red-500' : 'text-slate-500'}`}
    >
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">{icon}</svg>
    </button>
  );
}
