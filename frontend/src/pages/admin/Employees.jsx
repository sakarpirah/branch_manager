import { useEffect, useMemo, useState } from 'react';
import PageHeader from '../../components/layout/PageHeader';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import { Loading, ErrorBox } from './AdminDashboard';
import { employeeApi, branchApi, authApi } from '../../services/endpoints';
import { useAuth } from '../../context/AuthContext';

const EMPTY = { firstName: '', lastName: '', birthDay: '', sex: 'M', salary: '', superId: '', branchId: '' };

export default function Employees() {
  const { role } = useAuth();
  const isAdmin = role === 'ADMIN';

  const [employees, setEmployees] = useState([]);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [branchFilter, setBranchFilter] = useState('ALL');

  const [formOpen, setFormOpen] = useState(false);
  const [accessOpen, setAccessOpen] = useState(false);
  const [active, setActive] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [access, setAccess] = useState({ empId: '', password: '', role: 'EMPLOYEE' });
  const [saving, setSaving] = useState(false);

  function load() {
    setLoading(true);
    Promise.all([employeeApi.list(), branchApi.list().catch(() => [])])
      .then(([e, b]) => { setEmployees(e); setBranches(b); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }
  useEffect(load, []);

  const filtered = useMemo(
    () => (branchFilter === 'ALL' ? employees : employees.filter((e) => e.branchId === Number(branchFilter))),
    [employees, branchFilter]
  );

  function openCreate() { setActive(null); setForm(EMPTY); setFormOpen(true); }
  function openEdit(emp) {
    setActive(emp);
    setForm({
      firstName: emp.firstName, lastName: emp.lastName,
      birthDay: emp.birthDay || '', sex: emp.sex || 'M',
      salary: emp.salary ?? '', superId: emp.superId ?? '', branchId: emp.branchId ?? '',
    });
    setFormOpen(true);
  }

  async function saveEmployee(e) {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        firstName: form.firstName,
        lastName: form.lastName,
        birthDay: form.birthDay || null,
        sex: form.sex,
        salary: form.salary === '' ? null : Number(form.salary),
        superId: form.superId === '' ? null : Number(form.superId),
        branchId: form.branchId === '' ? null : Number(form.branchId),
      };
      if (active) await employeeApi.update(active.empId, payload);
      else await employeeApi.create(payload);
      setFormOpen(false);
      load();
    } catch (err) { alert(err.message); } finally { setSaving(false); }
  }

  async function remove(emp) {
    if (!confirm(`Delete ${emp.firstName} ${emp.lastName}?`)) return;
    try { await employeeApi.remove(emp.empId); load(); } catch (err) { alert(err.message); }
  }

  async function grantAccess(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await authApi.register({
        empId: Number(access.empId),
        password: access.password,
        role: access.role,
      });
      setAccessOpen(false);
      alert('System access created successfully.');
    } catch (err) { alert(err.message); } finally { setSaving(false); }
  }

  function generateRandomPw() {
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$';
    let pw = '';
    for (let i = 0; i < 14; i++) pw += chars[Math.floor(Math.random() * chars.length)];
    setAccess((a) => ({ ...a, password: pw }));
  }

  const columns = [
    { key: 'empId', header: 'ID', render: (r) => <span className="font-semibold text-slate-500">EMP-{String(r.empId).padStart(4, '0')}</span> },
    { key: 'firstName', header: 'First Name', sortable: true },
    { key: 'lastName', header: 'Last Name', sortable: true },
    { key: 'branchName', header: 'Branch' },
    { key: 'supervisorName', header: 'Supervisor', render: (r) => r.supervisorName || <span className="text-slate-400">—</span> },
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
        title="Employee Management"
        subtitle="Administer personnel profiles, system access, and salary bands"
        action={
          <>
            {isAdmin && (
              <button onClick={() => { setAccess({ empId: '', password: '', role: 'EMPLOYEE' }); setAccessOpen(true); }} className="btn-ghost">
                🛡 Generate System Access
              </button>
            )}
            <button onClick={openCreate} className="btn-primary">+ Add Employee</button>
          </>
        }
      />

      {/* Branch filter chips */}
      <div className="mb-4 flex flex-wrap gap-2">
        <Chip active={branchFilter === 'ALL'} onClick={() => setBranchFilter('ALL')}>All Branches</Chip>
        {branches.map((b) => (
          <Chip key={b.branchId} active={branchFilter === String(b.branchId)} onClick={() => setBranchFilter(String(b.branchId))}>
            {b.branchName}
          </Chip>
        ))}
      </div>

      <DataTable
        columns={columns}
        rows={filtered.map((e) => ({ ...e, __key: e.empId }))}
        searchKeys={['firstName', 'lastName', 'branchName']}
        searchPlaceholder="Search employee name, department..."
        pageSize={10}
      />

      {/* Add / Edit Employee */}
      <Modal
        open={formOpen}
        onClose={() => setFormOpen(false)}
        title={active ? 'Edit Employee' : 'Add New Employee'}
        subtitle="Create a new official staff record"
        footer={
          <>
            <button className="btn-ghost" onClick={() => setFormOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={saveEmployee} disabled={saving}>Save Employee</button>
          </>
        }
      >
        <form onSubmit={saveEmployee} className="grid grid-cols-2 gap-4">
          <div><label className="label">First Name</label><input className="input" value={form.firstName} onChange={(e) => setForm((f) => ({ ...f, firstName: e.target.value }))} required /></div>
          <div><label className="label">Last Name</label><input className="input" value={form.lastName} onChange={(e) => setForm((f) => ({ ...f, lastName: e.target.value }))} required /></div>
          <div><label className="label">Birth Day</label><input type="date" className="input" value={form.birthDay} onChange={(e) => setForm((f) => ({ ...f, birthDay: e.target.value }))} /></div>
          <div><label className="label">Sex</label>
            <select className="input" value={form.sex} onChange={(e) => setForm((f) => ({ ...f, sex: e.target.value }))}>
              <option value="M">Male</option><option value="F">Female</option>
            </select>
          </div>
          <div><label className="label">Salary</label><input type="number" className="input" value={form.salary} onChange={(e) => setForm((f) => ({ ...f, salary: e.target.value }))} placeholder="85000" /></div>
          <div><label className="label">Branch ID</label>
            <select className="input" value={form.branchId} onChange={(e) => setForm((f) => ({ ...f, branchId: e.target.value }))} disabled={!isAdmin}>
              <option value="">Select branch…</option>
              {branches.map((b) => <option key={b.branchId} value={b.branchId}>BR-{String(b.branchId).padStart(2, '0')} · {b.branchName}</option>)}
            </select>
          </div>
          <div className="col-span-2"><label className="label">Supervisor ID (Optional)</label>
            <select className="input" value={form.superId} onChange={(e) => setForm((f) => ({ ...f, superId: e.target.value }))}>
              <option value="">Select supervisor employee…</option>
              {employees.map((emp) => <option key={emp.empId} value={emp.empId}>EMP-{String(emp.empId).padStart(4, '0')} · {emp.firstName} {emp.lastName}</option>)}
            </select>
          </div>
        </form>
      </Modal>

      {/* Generate System Access (ADMIN only) */}
      <Modal
        open={accessOpen}
        onClose={() => setAccessOpen(false)}
        title="Generate System Access"
        subtitle="Create login credentials for an existing employee"
        footer={
          <>
            <button className="btn-ghost" onClick={() => setAccessOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={grantAccess} disabled={saving}>Generate Access</button>
          </>
        }
      >
        <form onSubmit={grantAccess} className="space-y-4">
          <div>
            <label className="label">Employee ID</label>
            <select className="input" value={access.empId} onChange={(e) => setAccess((a) => ({ ...a, empId: e.target.value }))} required>
              <option value="">Select employee…</option>
              {employees.map((emp) => <option key={emp.empId} value={emp.empId}>#{emp.empId} — {emp.firstName} {emp.lastName}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Set Password</label>
            <div className="flex gap-2">
              <input className="input" type="text" value={access.password} onChange={(e) => setAccess((a) => ({ ...a, password: e.target.value }))} placeholder="••••••••••" required />
              <button type="button" onClick={generateRandomPw} className="btn-ghost whitespace-nowrap">Generate Random</button>
            </div>
          </div>
          <div>
            <label className="label">Role Assignment</label>
            <select className="input" value={access.role} onChange={(e) => setAccess((a) => ({ ...a, role: e.target.value }))}>
              <option value="ADMIN">ADMIN</option>
              <option value="MANAGER">MANAGER</option>
              <option value="EMPLOYEE">EMPLOYEE</option>
            </select>
          </div>
          <div className="rounded-lg bg-blue-50 px-4 py-3 text-sm text-blue-700">
            ℹ The employee will use their Employee ID and this password to sign in.
          </div>
        </form>
      </Modal>
    </>
  );
}

function Chip({ active, children, onClick }) {
  return (
    <button
      onClick={onClick}
      className={`rounded-full px-4 py-1.5 text-sm font-medium transition ${active ? 'bg-brand text-white' : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-50'}`}
    >
      {children}
    </button>
  );
}

function IconBtn({ icon, onClick, title, tone }) {
  return (
    <button title={title} onClick={onClick} className={`rounded-md p-1.5 hover:bg-slate-100 ${tone === 'red' ? 'text-red-500' : 'text-slate-500'}`}>
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">{icon}</svg>
    </button>
  );
}
