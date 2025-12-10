import axios from 'axios';

const API_BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
};

// Projects API
export const projectsAPI = {
  getAll: () => api.get('/projects'),
  getById: (id) => api.get(`/projects/${id}`),
  getByStatus: (status) => api.get(`/projects/status/${status}`),
  create: (data) => api.post('/projects', data),
  update: (id, data) => api.put(`/projects/${id}`, data),
  delete: (id) => api.delete(`/projects/${id}`),
};

// Tasks API
export const tasksAPI = {
  getByProject: (projectId) => api.get(`/tasks/project/${projectId}`),
  getRootTasks: (projectId) => api.get(`/tasks/project/${projectId}/root`),
  getById: (id) => api.get(`/tasks/${id}`),
  create: (data) => api.post('/tasks', data),
  update: (id, data) => api.put(`/tasks/${id}`, data),
  updateProgress: (id, progressRate) =>
    api.patch(`/tasks/${id}/progress`, null, { params: { progressRate } }),
  delete: (id) => api.delete(`/tasks/${id}`),
};

// Daily Reports API
export const dailyReportsAPI = {
  getByProject: (projectId) => api.get(`/daily-reports/project/${projectId}`),
  getByDateRange: (projectId, startDate, endDate) =>
    api.get(`/daily-reports/project/${projectId}/range`, {
      params: { startDate, endDate }
    }),
  getById: (id) => api.get(`/daily-reports/${id}`),
  create: (data) => api.post('/daily-reports', data),
  update: (id, data) => api.put(`/daily-reports/${id}`, data),
  approve: (id) => api.post(`/daily-reports/${id}/approve`),
  delete: (id) => api.delete(`/daily-reports/${id}`),
};

export default api;
