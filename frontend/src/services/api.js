import axios from 'axios';

/**
 * Centralised Axios instance. All API calls go through here.
 *
 * - Base URL is empty in dev (Vite proxies /api to :8080). In prod it comes
 *   from VITE_API_BASE_URL.
 * - A request interceptor attaches the JWT as `Authorization: Bearer <token>`.
 * - A response interceptor maps the backend's ApiError shape and handles 401
 *   by clearing the session and bouncing to /login.
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  headers: { 'Content-Type': 'application/json' },
});

const TOKEN_KEY = 'bm_token';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}
export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

// Attach the bearer token to every outgoing request.
api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Normalise errors + handle expired/invalid sessions.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const { response } = error;
    if (response?.status === 401) {
      // Session expired or bad token — clear and redirect.
      setToken(null);
      localStorage.removeItem('bm_user');
      if (!window.location.pathname.startsWith('/login')) {
        window.location.assign('/login');
      }
    }
    // Surface the backend's ApiError.message when present.
    const apiError = response?.data;
    const message =
      apiError?.message || error.message || 'Something went wrong';
    return Promise.reject({ ...error, message, apiError });
  }
);

export default api;
