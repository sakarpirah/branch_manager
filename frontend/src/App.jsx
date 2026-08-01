import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import ProtectedRoute, { defaultRouteForRole } from './components/ProtectedRoute';
import AppLayout from './components/layout/AppLayout';

import Login from './pages/Login';
import AdminDashboard from './pages/admin/AdminDashboard';
import Branches from './pages/admin/Branches';
import Employees from './pages/admin/Employees';
import Clients from './pages/admin/Clients';
import Suppliers from './pages/admin/Suppliers';
import ManagerDashboard from './pages/manager/ManagerDashboard';
import Reports from './pages/manager/Reports';
import EmployeeDashboard from './pages/employee/EmployeeDashboard';
import MyClients from './pages/employee/MyClients';
import LogSale from './pages/employee/LogSale';

export default function App() {
  const { isAuthenticated, role } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={
          isAuthenticated ? <Navigate to={defaultRouteForRole(role)} replace /> : <Login />
        }
      />

      {/* ---- ADMIN ---- */}
      <Route
        element={
          <ProtectedRoute allow={['ADMIN']}>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/admin/dashboard" element={<AdminDashboard />} />
        <Route path="/admin/branches" element={<Branches />} />
        <Route path="/admin/employees" element={<Employees />} />
        <Route path="/admin/clients" element={<Clients />} />
        <Route path="/admin/suppliers" element={<Suppliers />} />
        <Route path="/admin/reports" element={<Reports readOnly />} />
      </Route>

      {/* ---- MANAGER ---- */}
      <Route
        element={
          <ProtectedRoute allow={['MANAGER']}>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/manager/dashboard" element={<ManagerDashboard />} />
        <Route path="/manager/employees" element={<Employees />} />
        <Route path="/manager/clients" element={<Clients />} />
        <Route path="/manager/suppliers" element={<Suppliers />} />
        <Route path="/manager/reports" element={<Reports />} />
      </Route>

      {/* ---- EMPLOYEE ---- */}
      <Route
        element={
          <ProtectedRoute allow={['EMPLOYEE']}>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/employee/dashboard" element={<EmployeeDashboard />} />
        <Route path="/employee/clients" element={<MyClients />} />
        <Route path="/employee/log-sale" element={<LogSale />} />
      </Route>

      <Route
        path="*"
        element={
          <Navigate to={isAuthenticated ? defaultRouteForRole(role) : '/login'} replace />
        }
      />
    </Routes>
  );
}
