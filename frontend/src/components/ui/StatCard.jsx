export default function StatCard({ label, value, sub, subTone = 'muted', icon }) {
  const toneMap = {
    muted: 'text-slate-400',
    up: 'text-emerald-600',
    warn: 'text-amber-500',
    brand: 'text-brand',
  };
  return (
    <div className="card p-5">
      <div className="flex items-start justify-between">
        <p className="text-sm font-medium text-slate-500">{label}</p>
        {icon && <span className="text-slate-300">{icon}</span>}
      </div>
      <p className="mt-3 text-3xl font-bold tracking-tight text-slate-900">
        {value}
      </p>
      {sub && (
        <p className={`mt-1 text-xs font-semibold ${toneMap[subTone]}`}>{sub}</p>
      )}
    </div>
  );
}
