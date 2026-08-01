import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

// Role-based navigation matching the Figma sidebars.
const NAV = {
  ADMIN: [
    { to: '/admin/dashboard', label: 'Dashboard', icon: 'grid' },
    { to: '/admin/branches', label: 'Branches', icon: 'building' },
    { to: '/admin/employees', label: 'Employees', icon: 'users' },
    { to: '/admin/clients', label: 'Clients', icon: 'briefcase' },
    { to: '/admin/suppliers', label: 'Suppliers', icon: 'truck' },
    { to: '/admin/reports', label: 'Reports', icon: 'chart' },
  ],
  MANAGER: [
    { to: '/manager/dashboard', label: 'Dashboard', icon: 'grid' },
    { to: '/manager/employees', label: 'Employees', icon: 'users' },
    { to: '/manager/clients', label: 'Clients', icon: 'briefcase' },
    { to: '/manager/suppliers', label: 'Suppliers', icon: 'truck' },
    { to: '/manager/reports', label: 'Reports', icon: 'chart' },
  ],
  EMPLOYEE: [
    { to: '/employee/dashboard', label: 'Dashboard', icon: 'grid' },
    { to: '/employee/clients', label: 'My Clients', icon: 'briefcase' },
    { to: '/employee/log-sale', label: 'Log Sale', icon: 'plus' },
  ],
};

function Icon({ name }) {
  const paths = {
    grid: <><rect x="3" y="3" width="7" height="7" rx="1" /><rect x="14" y="3" width="7" height="7" rx="1" /><rect x="3" y="14" width="7" height="7" rx="1" /><rect x="14" y="14" width="7" height="7" rx="1" /></>,
    building: <><rect x="4" y="3" width="16" height="18" rx="1" /><path d="M9 8h.01M15 8h.01M9 12h.01M15 12h.01M9 16h6" /></>,
    users: <><circle cx="9" cy="8" r="3" /><path d="M2 21a7 7 0 0 1 14 0M17 11a3 3 0 1 0-1-5.8M22 21a6 6 0 0 0-4-5.6" /></>,
    briefcase: <><rect x="3" y="7" width="18" height="13" rx="2" /><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" /></>,
    truck: <><rect x="1" y="6" width="13" height="10" rx="1" /><path d="M14 9h4l3 3v4h-7" /><circle cx="6" cy="18" r="2" /><circle cx="18" cy="18" r="2" /></>,
    chart: <><path d="M4 20V10M10 20V4M16 20v-7M22 20H2" /></>,
    plus: <><circle cx="12" cy="12" r="9" /><path d="M12 8v8M8 12h8" /></>,
  };
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      {paths[name]}
    </svg>
  );
}

export default function Sidebar() {
  const { role } = useAuth();
  const items = NAV[role] || [];

  return (
    <aside className="fixed inset-y-0 left-0 z-30 flex w-56 flex-col bg-sidebar text-slate-300">
      <div className="flex items-center gap-3 px-6 py-5">
        <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-brand text-white">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2 4 5v6c0 5 3.4 9.7 8 11 4.6-1.3 8-6 8-11V5l-8-3Z" /></svg>
        </div>
        <div className="leading-tight">
          <p className="text-sm font-bold text-white">BRANCH</p>
          <p className="text-[10px] font-semibold tracking-widest text-brand-light">MANAGER</p>
        </div>
      </div>

      <nav className="mt-2 flex-1 space-y-1 px-3">
        {items.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                isActive
                  ? 'bg-brand text-white shadow'
                  : 'text-slate-400 hover:bg-sidebarHover hover:text-white'
              }`
            }
          >
            <Icon name={item.icon} />
            {item.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
