import api from './api';

// ---- Auth ----------------------------------------------------------------
export const authApi = {
  // POST /api/auth/login  { empId:Integer, password:String }
  login: (empId, password) =>
    api.post('/api/auth/login', { empId, password }).then((r) => r.data),
  // POST /api/auth/register  { empId, password, role }  (ADMIN only)
  register: (payload) =>
    api.post('/api/auth/register', payload).then((r) => r.data),
};

// ---- Dashboards ----------------------------------------------------------
export const dashboardApi = {
  admin: () => api.get('/api/dashboard/admin').then((r) => r.data),
  manager: () => api.get('/api/dashboard/manager').then((r) => r.data),
  employee: () => api.get('/api/dashboard/employee').then((r) => r.data),
};

// ---- Branches (ADMIN) ----------------------------------------------------
export const branchApi = {
  list: () => api.get('/api/branches').then((r) => r.data),
  get: (id) => api.get(`/api/branches/${id}`).then((r) => r.data),
  create: (payload) => api.post('/api/branches', payload).then((r) => r.data),
  update: (id, payload) =>
    api.put(`/api/branches/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/api/branches/${id}`),
  assignManager: (id, payload) =>
    api.post(`/api/branches/${id}/assign-manager`, payload).then((r) => r.data),
};

// ---- Employees (ADMIN / MANAGER) -----------------------------------------
export const employeeApi = {
  list: () => api.get('/api/employees').then((r) => r.data),
  get: (id) => api.get(`/api/employees/${id}`).then((r) => r.data),
  create: (payload) => api.post('/api/employees', payload).then((r) => r.data),
  update: (id, payload) =>
    api.put(`/api/employees/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/api/employees/${id}`),
};

// ---- Clients -------------------------------------------------------------
export const clientApi = {
  list: () => api.get('/api/clients').then((r) => r.data),
  get: (id) => api.get(`/api/clients/${id}`).then((r) => r.data),
  create: (payload) => api.post('/api/clients', payload).then((r) => r.data),
  update: (id, payload) =>
    api.put(`/api/clients/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/api/clients/${id}`),
};

// ---- Suppliers (ADMIN / MANAGER) -----------------------------------------
export const supplierApi = {
  list: () => api.get('/api/suppliers').then((r) => r.data),
  create: (payload) => api.post('/api/suppliers', payload).then((r) => r.data),
  remove: (branchId, supplierName) =>
    api.delete(`/api/suppliers/${branchId}/${encodeURIComponent(supplierName)}`),
};

// ---- Sales ---------------------------------------------------------------
export const salesApi = {
  list: () => api.get('/api/sales').then((r) => r.data),
  // POST /api/sales  { empId?, clientId, amount }
  logSale: (payload) => api.post('/api/sales', payload).then((r) => r.data),
};

// ---- Reports (MANAGER) ---------------------------------------------------
export const reportApi = {
  salesByEmployee: () =>
    api.get('/api/reports/sales-by-employee').then((r) => r.data),
  salesByClient: () =>
    api.get('/api/reports/sales-by-client').then((r) => r.data),
};
