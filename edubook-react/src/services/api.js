import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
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
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  login: (email, password) => 
    api.post('/auth/login', { email, password }),
  
  register: (userData) => 
    api.post('/auth/register', userData),
  
  verifyToken: (token) => 
    api.get('/auth/verify', {
      headers: { Authorization: `Bearer ${token}` }
    }),
  
  logout: () => 
    api.post('/auth/logout'),
};

// Courses API
export const coursesAPI = {
  getAll: (params) => 
    api.get('/courses', { params }),
  
  getById: (id) => 
    api.get(`/courses/${id}`),
  
  getByCategory: (category) => 
    api.get(`/courses/category/${category}`),
  
  enroll: (courseId) => 
    api.post(`/courses/${courseId}/enroll`),
};

// Test Series API
export const testSeriesAPI = {
  getAll: (params) => 
    api.get('/test-series', { params }),
  
  getById: (id) => 
    api.get(`/test-series/${id}`),
  
  getByCategory: (category) => 
    api.get(`/test-series/category/${category}`),
  
  startTest: (testId) => 
    api.post(`/test-series/${testId}/start`),
  
  submitTest: (testId, answers) => 
    api.post(`/test-series/${testId}/submit`, { answers }),
};

// User API
export const userAPI = {
  getProfile: () => 
    api.get('/user/profile'),
  
  updateProfile: (data) => 
    api.put('/user/profile', data),
  
  getEnrollments: () => 
    api.get('/user/enrollments'),
  
  getTestHistory: () => 
    api.get('/user/test-history'),
};

// Stats API
export const statsAPI = {
  getStats: () => 
    api.get('/stats'),
};

export default api;