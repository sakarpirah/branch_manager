import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Route guard. Requires authentication and (optionally) a matching role.
 * If an EMPLOYEE tries to open an admin route, they get bounced to their
 * own default landing page.
 */
export default function ProtectedRoute({ allow, children }) {
  const { isAuthenticated, role } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  if (allow && !allow.includes(role)) {
    return <Navigate to={defaultRouteForRole(role)} replace />;
  }

  return children;
}

export function defaultRouteForRole(role) {
  switch (role) {
    case 'ADMIN':
      return '/admin/dashboard';
    case 'MANAGER':
      return '/manager/dashboard';
    case 'EMPLOYEE':
      return '/employee/dashboard';
    default:
      return '/login';
  }
}
