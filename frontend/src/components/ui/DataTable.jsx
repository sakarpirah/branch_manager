import { useMemo, useState } from 'react';

/**
 * Reusable data table with client-side search, sorting and pagination — the
 * backend returns flat lists, so we do these on the client per the design.
 *
 * columns: [{ key, header, render?(row), sortable?, className?, align? }]
 */
export default function DataTable({
  columns,
  rows,
  searchKeys = [],
  searchPlaceholder = 'Search...',
  pageSize = 8,
  toolbar,
  emptyMessage = 'No records found.',
}) {
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState({ key: null, dir: 'asc' });
  const [page, setPage] = useState(1);

  const filtered = useMemo(() => {
    let data = [...(rows || [])];
    if (query && searchKeys.length) {
      const q = query.toLowerCase();
      data = data.filter((r) =>
        searchKeys.some((k) => String(r[k] ?? '').toLowerCase().includes(q))
      );
    }
    if (sort.key) {
      data.sort((a, b) => {
        const av = a[sort.key], bv = b[sort.key];
        if (av == null) return 1;
        if (bv == null) return -1;
        const cmp =
          typeof av === 'number' && typeof bv === 'number'
            ? av - bv
            : String(av).localeCompare(String(bv));
        return sort.dir === 'asc' ? cmp : -cmp;
      });
    }
    return data;
  }, [rows, query, searchKeys, sort]);

  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const current = Math.min(page, totalPages);
  const pageRows = filtered.slice((current - 1) * pageSize, current * pageSize);

  function toggleSort(key) {
    setSort((s) =>
      s.key === key
        ? { key, dir: s.dir === 'asc' ? 'desc' : 'asc' }
        : { key, dir: 'asc' }
    );
  }

  return (
    <div className="card">
      {(searchKeys.length > 0 || toolbar) && (
        <div className="flex flex-wrap items-center gap-3 p-4">
          {searchKeys.length > 0 && (
            <div className="relative flex-1 min-w-[220px]">
              <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="11" cy="11" r="7" /><path d="m21 21-4.3-4.3" /></svg>
              </span>
              <input
                value={query}
                onChange={(e) => { setQuery(e.target.value); setPage(1); }}
                placeholder={searchPlaceholder}
                className="input pl-9"
              />
            </div>
          )}
          {toolbar}
        </div>
      )}

      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-y border-slate-100 bg-slate-50/60 text-left text-xs uppercase tracking-wide text-slate-500">
              {columns.map((col) => (
                <th
                  key={col.key}
                  className={`px-5 py-3 font-semibold ${col.align === 'right' ? 'text-right' : ''} ${col.sortable ? 'cursor-pointer select-none' : ''}`}
                  onClick={() => col.sortable && toggleSort(col.key)}
                >
                  <span className="inline-flex items-center gap-1">
                    {col.header}
                    {col.sortable && sort.key === col.key && (
                      <span>{sort.dir === 'asc' ? '▲' : '▼'}</span>
                    )}
                  </span>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {pageRows.length === 0 && (
              <tr>
                <td colSpan={columns.length} className="px-5 py-10 text-center text-slate-400">
                  {emptyMessage}
                </td>
              </tr>
            )}
            {pageRows.map((row, i) => (
              <tr key={row.__key ?? i} className="border-b border-slate-50 hover:bg-slate-50/70">
                {columns.map((col) => (
                  <td
                    key={col.key}
                    className={`px-5 py-3.5 text-slate-700 ${col.align === 'right' ? 'text-right' : ''} ${col.className || ''}`}
                  >
                    {col.render ? col.render(row) : row[col.key]}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="flex items-center justify-between px-5 py-4 text-sm text-slate-500">
        <span>
          {filtered.length === 0
            ? 'No results'
            : `Showing ${(current - 1) * pageSize + 1}-${Math.min(current * pageSize, filtered.length)} of ${filtered.length}`}
        </span>
        <div className="flex gap-2">
          <button className="btn-ghost px-3 py-1.5" disabled={current <= 1} onClick={() => setPage(current - 1)}>
            Previous
          </button>
          <button className="btn-primary px-3 py-1.5" disabled={current >= totalPages} onClick={() => setPage(current + 1)}>
            Next
          </button>
        </div>
      </div>
    </div>
  );
}
