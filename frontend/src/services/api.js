import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add response interceptor to handle errors
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('authToken');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  login: (email, password) =>
    apiClient.post('/auth/login', { email, password }),
  register: (name, email, password) =>
    apiClient.post('/auth/register', { name, email, password }),
  verifyEmail: (token) =>
    apiClient.post(`/auth/verify?token=${token}`),
  forgotPassword: (email) =>
    apiClient.post('/users/forgot-password', null, { params: { email } }),
  resetPassword: (token, newPassword) =>
    apiClient.post('/users/reset-password', null, { params: { token, newPassword } }),
};

// User API
export const userAPI = {
  getProfile: (id) => apiClient.get(`/users/${id}/profile`),
  updateProfile: (id, userData) => apiClient.put(`/users/${id}`, userData),
  changePassword: (id, passwordData) => apiClient.post(`/users/${id}/change-password`, passwordData),
  getAllUsers: () => apiClient.get('/users'),
  getUsersByRole: (role) => apiClient.get(`/users/role/${role}`),
  searchUsers: (keyword) => apiClient.get('/users/search', { params: { keyword } }),
  getUserStatistics: () => apiClient.get('/users/statistics/counts'),
  updateUserRole: (id, role) => apiClient.put(`/users/${id}/role`, null, { params: { role } }),
  enableUser: (id) => apiClient.put(`/users/${id}/enable`),
  disableUser: (id) => apiClient.put(`/users/${id}/disable`),
};

// Course API
export const courseAPI = {
  getAllCourses: () => apiClient.get('/courses'),
  getCourseById: (id) => apiClient.get(`/courses/${id}`),
  getCoursesByCategory: (categoryId) => apiClient.get(`/courses/category/${categoryId}`),
  searchCourses: (keyword) => apiClient.get('/courses/search', { params: { keyword } }),
  createCourse: (courseData) => apiClient.post('/courses', courseData),
  updateCourse: (id, courseData) => apiClient.put(`/courses/${id}`, courseData),
  deleteCourse: (id) => apiClient.delete(`/courses/${id}`),
  enrollInCourse: (courseId, userId) => 
    apiClient.post('/enrollments', { courseId, userId }),
  getEnrollmentsByUser: (userId) => apiClient.get(`/enrollments/user/${userId}`),
  getEnrollmentsByCourse: (courseId) => apiClient.get(`/enrollments/course/${courseId}`),
};

// Category API
export const categoryAPI = {
  getAllCategories: () => apiClient.get('/categories'),
  getCategoryById: (id) => apiClient.get(`/categories/${id}`),
  createCategory: (categoryData) => apiClient.post('/categories', categoryData),
  updateCategory: (id, categoryData) => apiClient.put(`/categories/${id}`, categoryData),
  deleteCategory: (id) => apiClient.delete(`/categories/${id}`),
  getCategoryStatistics: () => apiClient.get('/categories/statistics'),
};

// Test API
export const testAPI = {
  getAllTests: () => apiClient.get('/tests'),
  getPublishedTests: () => apiClient.get('/tests/published'),
  getTestById: (id) => apiClient.get(`/tests/${id}`),
  getTestsByCategory: (categoryId) => apiClient.get(`/tests/category/${categoryId}/published`),
  searchTests: (keyword) => apiClient.get('/tests/search/published', { params: { keyword } }),
  createTest: (testData) => apiClient.post('/tests', testData),
  updateTest: (id, testData) => apiClient.put(`/tests/${id}`, testData),
  deleteTest: (id) => apiClient.delete(`/tests/${id}`),
  publishTest: (id) => apiClient.put(`/tests/${id}/publish`),
  getMostPopularTests: () => apiClient.get('/tests/popular'),
  getRecentTests: () => apiClient.get('/tests/recent'),
};

// Question API
export const questionAPI = {
  getAllQuestions: () => apiClient.get('/questions'),
  getQuestionById: (id) => apiClient.get(`/questions/${id}`),
  getQuestionsByCategory: (categoryId) => apiClient.get(`/questions/category/${categoryId}`),
  getQuestionsByDifficulty: (difficulty) => apiClient.get(`/questions/difficulty/${difficulty}`),
  searchQuestions: (keyword) => apiClient.get('/questions/search', { params: { keyword } }),
  createQuestion: (questionData) => apiClient.post('/questions', questionData),
  updateQuestion: (id, questionData) => apiClient.put(`/questions/${id}`, questionData),
  deleteQuestion: (id) => apiClient.delete(`/questions/${id}`),
  getRandomQuestions: (categoryId, limit) => 
    apiClient.get(`/questions/random/category/${categoryId}`, { params: { limit } }),
};

// Test Result API
export const testResultAPI = {
  startTest: (testId, userId) => 
    apiClient.post('/test-results/start', null, { params: { testId, userId } }),
  submitAnswer: (testResultId, questionId, selectedOption) =>
    apiClient.post(`/test-results/${testResultId}/submit-answer`, null, {
      params: { questionId, selectedOption }
    }),
  finishTest: (testResultId) => apiClient.post(`/test-results/${testResultId}/finish`),
  getTestResultsByUser: (userId) => apiClient.get(`/test-results/user/${userId}`),
  getTestResultById: (id) => apiClient.get(`/test-results/${id}`),
  getTestResultAnswers: (testResultId) => apiClient.get(`/test-results/${testResultId}/answers`),
  getUserResultsOrderByScore: (userId) => 
    apiClient.get(`/test-results/user/${userId}/ordered-by-score`),
  getRecentTestResults: (userId) => apiClient.get(`/test-results/user/${userId}/recent`),
};

export default apiClient;