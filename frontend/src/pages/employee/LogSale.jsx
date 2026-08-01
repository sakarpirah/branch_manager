import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import PageHeader from '../../components/layout/PageHeader';
import Modal from '../../components/ui/Modal';
import { clientApi, salesApi } from '../../services/endpoints';

/**
 * Employee "Log Sale" screen. Renders the dimmed dashboard behind an always-open
 * modal (matching the Figma). On submit we POST /api/sales — empId is inferred
 * server-side for employees, so we only send clientId + amount.
 */
export default function LogSale() {
  const navigate = useNavigate();
  const [clients, setClients] = useState([]);
  const [form, setForm] = useState({
    clientId: '',
    amount: '',
    saleDate: new Date().toISOString().slice(0, 10),
  });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    clientApi.list().then(setClients).catch(() => setClients([]));
  }, []);

  function close() {
    navigate('/employee/dashboard');
  }

  async function submit(e) {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      // Note: saleDate is captured for UX but the backend SaleRequest only
      // accepts { empId?, clientId, amount } — so we send those three.
      await salesApi.logSale({
        clientId: Number(form.clientId),
        amount: Number(form.amount),
      });
      close();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <PageHeader title="My Dashboard" subtitle="Track and log your branch client sales performance" />

      <Modal
        open
        onClose={close}
        title="Log New Sale"
        subtitle="Log a verified business transaction to your profile"
        footer={
          <>
            <button className="btn-ghost" onClick={close}>Cancel</button>
            <button className="btn-primary" onClick={submit} disabled={saving}>Submit Sale</button>
          </>
        }
      >
        {error && (
          <div className="rounded-lg bg-red-50 px-4 py-2.5 text-sm font-medium text-red-600">{error}</div>
        )}
        <form onSubmit={submit} className="space-y-4">
          <div>
            <label className="label">Select Client</label>
            <select className="input" value={form.clientId} onChange={(e) => setForm((f) => ({ ...f, clientId: e.target.value }))} required>
              <option value="">Select client…</option>
              {clients.map((c) => (
                <option key={c.clientId} value={c.clientId}>{c.clientName}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="label">Sale Amount</label>
            <div className="relative">
              <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400">$</span>
              <input type="number" min="1" className="input pl-7" value={form.amount} onChange={(e) => setForm((f) => ({ ...f, amount: e.target.value }))} placeholder="45000" required />
            </div>
          </div>
          <div>
            <label className="label">Sale Date</label>
            <input type="date" className="input" value={form.saleDate} onChange={(e) => setForm((f) => ({ ...f, saleDate: e.target.value }))} />
          </div>
        </form>
      </Modal>
    </>
  );
}
