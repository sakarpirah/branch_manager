import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../services/endpoints';
import { setToken, getToken } from '../services/api';

/**
 * Global auth state. We persist the LoginResponse (minus a duplicated token)
 * so a page refresh keeps the user signed in. Role, branchId and empId are
 * read straight from the backend's LoginResponse — never invented client-side.
 */
const AuthContext = createContext(null);

const USER_KEY = 'bm_user';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  });
  const [loading, setLoading] = useState(false);

  // If a token exists but user got cleared, treat as logged out.
  useEffect(() => {
    if (!getToken()) setUser(null);
  }, []);

  async function login(empId, password) {
    setLoading(true);
    try {
      // LoginResponse { token, tokenType, empId, fullName, role, branchId }
      const res = await authApi.login(Number(empId), password);
      setToken(res.token);
      const profile = {
        empId: res.empId,
        fullName: res.fullName,
        role: res.role,
        branchId: res.branchId,
      };
      localStorage.setItem(USER_KEY, JSON.stringify(profile));
      setUser(profile);
      return profile;
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    setToken(null);
    localStorage.removeItem(USER_KEY);
    setUser(null);
  }

  const value = useMemo(
    () => ({
      user,
      loading,
      isAuthenticated: !!user,
      role: user?.role ?? null,
      login,
      logout,
    }),
    [user, loading]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}
