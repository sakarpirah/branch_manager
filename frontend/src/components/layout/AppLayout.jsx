import { Outlet, useLocation } from 'react-router-dom';
import Sidebar from './Sidebar';
import TopHeader from './TopHeader';

export default function AppLayout() {
  const { pathname } = useLocation();
  const crumb = pathname.split('/').filter(Boolean);
  const breadcrumb = 'Home' + (crumb[1] ? ` > ${cap(crumb[1])}` : '');

  return (
    <div className="min-h-screen bg-slate-50">
      <Sidebar />
      <div className="pl-56">
        <TopHeader breadcrumb={breadcrumb} />
        <main className="p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

function cap(s) {
  return s.charAt(0).toUpperCase() + s.slice(1).replace('-', ' ');
}
